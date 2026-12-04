package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.auth.GoogleLoginRequest;
import com.restaurant.system.dto.request.auth.GoogleRegisterRequest;
import com.restaurant.system.dto.response.auth.LoginResponse;
import com.restaurant.system.entity.RolesEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.repository.RoleRepository;
import com.restaurant.system.repository.UserRepository;
import com.restaurant.system.security.CustomUserDetailService;
import com.restaurant.system.security.GoogleTokenVerifier;
import com.restaurant.system.security.GoogleTokenVerifier.GoogleUserInfo;
import com.restaurant.system.security.JwtService;
import com.restaurant.system.service.GoogleAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoogleAuthServiceImplement implements GoogleAuthService {
    private final GoogleTokenVerifier verifier;
    private final CustomUserDetailService customUserDetailService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final SecureRandom  secureRandom = new SecureRandom();

    @Override
    public LoginResponse loginWithGoogle(GoogleLoginRequest request) {
       GoogleUserInfo info = verifier.verify(request.getIdToken());
        String email = info.email().trim().toLowerCase();
        UserEntity user = userRepository.findByEmail(email).orElseThrow(
                () -> new BadRequestException("No account found for this Google email. Please register first.")
        );
        if (user.getProviderId() != null && !user.getProviderId().equals(info.googleId())) {
            throw new BadRequestException("User provider id not matching provider id.");
        }
        if (user.getProviderId() == null){
            user.setProviderId(info.googleId());
            userRepository.save(user);
        }
        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse registerWithGoogle(GoogleRegisterRequest request) {
        GoogleUserInfo info = verifier.verify(request.getIdToken());

        String email = info.email().trim().toLowerCase();

        if (userRepository.existsByemail(email)) {
            throw new BadRequestException("User email already exists.");
        }
        RoleUser rolesName = request.getRole() == null? RoleUser.PUBLIC_USER:
                request.getRole();
        if (rolesName.equals(RoleUser.ADMIN)) {
            throw new BadRequestException("You are not allowed to register this account.");
        }

        RolesEntity roles = roleRepository.findByName(rolesName).orElseGet(
                ()-> roleRepository.save(new RolesEntity(rolesName)));
        UserEntity user = new UserEntity();
        user.setUsername(generateUniqueUsername(email));
        user.setEmail(email);
        user.setProviderId(info.googleId());
        user.setPassword(passwordEncoder.encode(UUID.randomUUID() + "Aa1!" + UUID.randomUUID()));
        user.setRoles(new HashSet<>(Set.of(roles)));

        userRepository.save(user);
        return buildLoginResponse(user);
    }

    private LoginResponse buildLoginResponse(UserEntity user) {
        UserDetails userDetails = customUserDetailService.loadUserByUsername(user.getUsername());
        String token = jwtService.generateToken(userDetails);

        Set<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return new LoginResponse(userDetails.getUsername(), token, roles);
    }

    private String generateUniqueUsername(String email) {
        String base = email.substring(0, email.indexOf('@')).replaceAll("[^a-zA-Z0-9_]", "");
        if (base.isBlank()) {
            base = "user";
        }
        String username = base;
        while (userRepository.existsByUsername(username)) {
            username = base + (1000 + secureRandom.nextInt(9000));
        }
        return username;
    }
}
