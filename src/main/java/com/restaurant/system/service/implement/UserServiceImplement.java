package com.restaurant.system.service.implement;

import com.restaurant.system.config.CloudService;
import com.restaurant.system.dto.request.auth.LoginRequest;
import com.restaurant.system.dto.request.auth.RegisterRequest;
import com.restaurant.system.dto.request.auth.UserRequest;
import com.restaurant.system.dto.response.auth.LoginResponse;
import com.restaurant.system.dto.response.auth.MessageResponse;
import com.restaurant.system.dto.response.auth.UserResponse;
import com.restaurant.system.entity.RolesEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.exception.ResourceNotFoundException;
import com.restaurant.system.mapper.UserMapper;
import com.restaurant.system.repository.RoleRepository;
import com.restaurant.system.repository.UserRepository;
import com.restaurant.system.security.CustomUserDetailService;
import com.restaurant.system.security.JwtService;
import com.restaurant.system.security.TokenBlacklistService;
import com.restaurant.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImplement implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudService cloudService;
    private final CustomUserDetailService customUserDetailService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RoleRepository roleRepository;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest userRequest) {
        if (userRequest.getPassword() == null || userRequest.getPassword().length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters");
        }
        String username = normalizeUsername(userRequest.getUsername());
        checkUsernameAvailable(username);

        String email = normalizeEmail(userRequest.getEmail());
        checkEmailAvailable(email);

        RoleUser role = resolveRole(userRequest.getRole());
        UserEntity user = UserMapper.toEntity(userRequest);
        user.setUsername(username);
        user.setEmail(email);
        if (user.getDisplayName() == null || user.getDisplayName().isBlank()) {
            user.setDisplayName(username);
        }
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.getRoles().add(findOrCreateRole(role));

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    public LoginResponse login(LoginRequest login) {
        String identifier = resolveLoginUsername(login);
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            identifier,
                            login.getPassword()
                    ));
        } catch (DisabledException | LockedException error) {
            throw error;
        } catch (AuthenticationException error) {
            throw new BadCredentialsException("Invalid username or password", error);
        }
        UserDetails userDetails = customUserDetailService.loadUserByUsername(identifier);
        String token = jwtService.generateToken(userDetails, login.isRememberMe());
        Set<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return new LoginResponse(userDetails.getUsername(), token, roles);
    }

    @Override
    @Transactional
    public MessageResponse register(RegisterRequest register) {
        if (register.getPassword() == null || register.getPassword().length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters");
        }
        String username = normalizeUsername(register.getUsername());
        checkUsernameAvailable(username);

        String email = normalizeEmail(register.getEmail());
        checkEmailAvailable(email);

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setDisplayName(username);
        user.setPassword(passwordEncoder.encode(register.getPassword()));
        user.getRoles().add(findOrCreateRole(RoleUser.PUBLIC_USER));
        userRepository.save(user);

        return new MessageResponse("User registered successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        UserEntity user = findUser(id);
        changeUsername(user, userRequest.getUsername());
        changeEmailIfPresent(user, userRequest.getEmail());
        updateDisplayNameIfPresent(user, userRequest.getDisplayName());

        String password = userRequest.getPassword();
        if (password != null && !password.isBlank()) {
            if (password.length() < 8) {
                throw new BadRequestException("Password must be at least 8 characters");
            }
            user.setPassword(passwordEncoder.encode(password));
        }
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return UserMapper.toResponse(findUser(id));
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long id, RoleUser role) {
        if (role == null) {
            throw new BadRequestException("Role cannot be null");
        }
        UserEntity user = findUser(id);
        user.getRoles().clear();
        user.getRoles().add(findOrCreateRole(role));

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse setUserEnabled(Long id, boolean enabled) {
        UserEntity user = findUser(id);
        user.setEnabled(enabled);

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse unlockUser(Long id) {
        UserEntity user = findUser(id);
        user.setLockTime(null);

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long id, UserRequest userRequest) {
        UserEntity user = findUser(id);
        changeUsername(user, userRequest.getUsername());
        changeEmailIfPresent(user, userRequest.getEmail());
        updateDisplayNameIfPresent(user, userRequest.getDisplayName());

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse updateProfilePicture(Long id, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File cannot be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg")
                        || contentType.equalsIgnoreCase("image/png"))) {
            throw new BadRequestException("Only JPEG and PNG images are supported");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new BadRequestException("File is too large (maximum 5 MB)");
        }

        UserEntity user = findUser(id);
        Map<?, ?> upload = cloudService.uploadFile(file, "restaurant-system/users");
        String imageUrl = uploadValue(upload, "secure_url");
        String publicId = uploadValue(upload, "public_id");

        if (imageUrl == null || imageUrl.isBlank() || publicId == null || publicId.isBlank()) {
            throw new BadRequestException("Image upload failed");
        }

        String previousPublicId = user.getProfilePicturePublicId();
        user.setProfilePictureUrl(imageUrl);
        user.setProfilePicturePublicId(publicId);
        UserResponse userResponse = UserMapper.toResponse(userRepository.save(user));

        if (previousPublicId != null && !previousPublicId.isBlank()) {
            try {
                cloudService.delete(previousPublicId);
            } catch (RuntimeException error) {
                log.warn("Could not delete the old profile picture", error);
            }
        }
        return userResponse;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        UserEntity user = findUser(id);
        String publicId = user.getProfilePicturePublicId();
        userRepository.delete(user);
        if (publicId != null && !publicId.isBlank()) {
            try {
                cloudService.delete(publicId);
            } catch (RuntimeException error) {
                log.warn("Could not delete profile picture for deleted user {}", id, error);
            }
        }
    }

    @Override
    public void logoutUser(String authentication) {
        if (authentication == null || !authentication.startsWith("Bearer ")) {
            throw new BadRequestException("Invalid token");
        }
        String token = authentication.substring(7).trim();
        if (token.isEmpty()) {
            throw new BadRequestException("Invalid token");
        }
        tokenBlacklistService.blacklist(token, jwtService.extractExpiration(token));
        SecurityContextHolder.clearContext();
    }

    //----- Helpers -------//
    private UserEntity findUser(Long id) {
        return userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User not found"));
    }

    private RolesEntity findOrCreateRole(RoleUser name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new RolesEntity(name)));
    }

    private RoleUser resolveRole(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return RoleUser.PUBLIC_USER;
        }
        try {
            return RoleUser.valueOf(roleName.trim().toUpperCase());
        } catch (IllegalArgumentException error) {
            throw new BadRequestException("Invalid role: " + roleName);
        }
    }

    private String normalizeUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new BadRequestException("Username cannot be empty");
        }
        return username.trim();
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email cannot be empty");
        }
        return email.trim().toLowerCase();
    }

    private void checkUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username already exists: " + username);
        }
    }

    private void checkEmailAvailable(String email) {
        if (userRepository.existsByemail(email)) {
            throw new BadRequestException("Email already exists: " + email);
        }
    }

    private String resolveLoginUsername(LoginRequest login) {
        if (login.getUsername() != null && !login.getUsername().isBlank()) {
            return login.getUsername().trim();
        }
        String email = normalizeEmail(login.getEmail());
        return userRepository.findByEmail(email)
                .map(UserEntity::getUsername)
                .orElse(email);
    }

    private void changeUsername(UserEntity user, String newUsername) {
        String normalized = normalizeUsername(newUsername);
        if (!user.getUsername().equalsIgnoreCase(normalized)) {
            checkUsernameAvailable(normalized);
        }
        user.setUsername(normalized);
    }

    private void changeEmailIfPresent(UserEntity user, String newEmail) {
        if (newEmail == null || newEmail.isBlank()) {
            return;
        }
        String normalized = newEmail.trim().toLowerCase();
        if (user.getEmail() == null || !user.getEmail().equalsIgnoreCase(normalized)) {
            checkEmailAvailable(normalized);
        }
        user.setEmail(normalized);
    }

    private void updateDisplayNameIfPresent(UserEntity user, String displayName) {
        if (displayName != null && !displayName.isBlank()) {
            user.setDisplayName(displayName.trim());
        }
    }

    private String uploadValue(Map<?, ?> upload, String key) {
        Object value = upload.get(key);
        return value instanceof String text ? text : null;
    }
}