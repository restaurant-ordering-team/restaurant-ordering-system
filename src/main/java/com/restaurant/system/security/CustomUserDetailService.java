package com.restaurant.system.security;

import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException("User not found with username: " + username)
        );
        Collection<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> "ROLE_" + role.getName().name())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
        boolean accountNonLocked = user.getLockTime() == null;
        return new AppUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                accountNonLocked,
                authorities
        );
    }

    public static class AppUser extends User {
        private final Long id;

        public AppUser(Long id, String username, String password,
                       boolean enabled, boolean accountNonLocked,
                       Collection<? extends GrantedAuthority> authorities) {
            super(username, password, enabled, true, true, accountNonLocked, authorities);
            this.id = id;
        }

        public Long getId() {
            return id;
        }
    }
}