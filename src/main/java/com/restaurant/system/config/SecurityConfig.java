package com.restaurant.system.config;

import com.restaurant.system.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String[] ALL_ROLES =
            {"PUBLIC_USER", "WAITER", "KITCHEN_STAFF", "CASHIER", "ADMIN"};

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:3000", "http://127.0.0.1:3000",
                "http://localhost:4173", "http://127.0.0.1:4173",
                "http://localhost:5173", "http://127.0.0.1:5173",
                "http://localhost:5174", "http://127.0.0.1:5174",
                "http://localhost:5175", "http://127.0.0.1:5175",
                "http://localhost:5176", "http://127.0.0.1:5176",
                "http://localhost:5177", "http://127.0.0.1:5177",
                "http://localhost:5178", "http://127.0.0.1:5178",
                "http://localhost:5179", "http://127.0.0.1:5179",
                "https://restaurant-ordering-system-vue.onrender.com"));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private void writeJsonError(HttpServletResponse response, HttpStatus status, String message)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
                "{\"success\":false,\"status\":" + status.value()
                        + ",\"message\":\"" + message + "\""
                        + ",\"timestamp\":\"" + Instant.now() + "\"}");
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                writeJsonError(response, HttpStatus.UNAUTHORIZED,
                                        "Authentication required"))
                        .accessDeniedHandler((request, response, e) ->
                                writeJsonError(response, HttpStatus.FORBIDDEN, "Access denied")))
                .authorizeHttpRequests(auth -> auth

                        // ---- Preflight, Swagger, errors ----
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/uploads/menu-items/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml",
                                "/swagger-resources", "/swagger-resources/**",
                                "/webjars/**", "/error"
                        ).permitAll()

                        // ---- Auth, reset password, Google ----
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth",
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password",
                                "/api/auth/google/register",
                                "/api/auth/google/login"
                        ).permitAll()

                        // ---- Test endpoints ----
                        .requestMatchers(HttpMethod.GET, "/admin/dashboard").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/user/profile").hasAnyRole(ALL_ROLES)

                        // ---- Users ----
                        .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/users/{id}/unlock",
                                "/api/users/{id}/role",
                                "/api/users/{id}/enabled"
                        ).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/users/{id}").authenticated()
                        .requestMatchers(HttpMethod.PUT,
                                "/api/users/{id}",
                                "/api/users/{id}/profile-picture"
                        ).authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/users/{id}/profile").authenticated()

                        // ---- Categories (/manage must come before the public GETs) ----
                        .requestMatchers(HttpMethod.GET, "/api/categories/manage").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/api/categories",
                                "/api/categories/{id}"
                        ).permitAll()
                        .requestMatchers("/api/categories/**").hasRole("ADMIN")

                        // ---- Menu items ----
                        .requestMatchers(HttpMethod.GET,
                                "/api/menu-items",
                                "/api/menu-items/{id}"
                        ).permitAll()
                        .requestMatchers("/api/menu-items/**").hasRole("ADMIN")

                        // ---- Tables ----
                        .requestMatchers(HttpMethod.GET, "/api/tables/public").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/tables").hasAnyRole(ALL_ROLES)
                        .requestMatchers(HttpMethod.POST, "/api/tables").hasRole("ADMIN")

                        // ---- Addresses ----
                        .requestMatchers(HttpMethod.GET, "/api/address", "/api/address/{id}").hasAnyRole(ALL_ROLES)
                        .requestMatchers("/api/address/**").hasRole("ADMIN")

                        // ---- Contact messages ----
                        .requestMatchers(HttpMethod.POST, "/api/contact").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/contact").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/contact/{id}/status").hasRole("ADMIN")

                        // ---- Dining sessions ----
                        .requestMatchers(HttpMethod.GET,
                                "/api/dining-sessions",
                                "/api/dining-sessions/{id}"
                        ).hasAnyRole("WAITER", "KITCHEN_STAFF", "CASHIER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/dining-sessions")
                        .hasAnyRole("WAITER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/dining-sessions/{id}/close")
                        .hasAnyRole("CASHIER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/dining-sessions/{id}/bill")
                        .hasAnyRole("WAITER", "CASHIER", "ADMIN")

                        // ---- Orders ----
                        .requestMatchers(HttpMethod.POST, "/api/orders")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/orders/mine")
                        .hasAnyRole(ALL_ROLES)
                        .requestMatchers(HttpMethod.GET,
                                "/api/orders/{id}",
                                "/api/orders/session/{sessionId}"
                        ).hasAnyRole("WAITER", "KITCHEN_STAFF", "CASHIER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/orders/{id}/status",
                                "/api/orders/{orderId}/items/{itemId}/status"
                        ).hasAnyRole("WAITER", "KITCHEN_STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/orders/{orderId}/items/{itemId}/cancel"
                        ).hasAnyRole("WAITER", "ADMIN")

                        // ---- Payments ----
                        .requestMatchers(HttpMethod.POST, "/api/payments")
                        .hasAnyRole("CASHIER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/payments/session/{sessionId}")
                        .hasAnyRole("WAITER", "CASHIER", "ADMIN")

                        // ---- App settings ----
                        .requestMatchers(HttpMethod.GET,
                                "/api/settings",
                                "/api/settings/{key}"
                        ).hasAnyRole(ALL_ROLES)
                        .requestMatchers(HttpMethod.PUT, "/api/settings").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/settings/{key}").hasRole("ADMIN")

                        // ---- Audit logs ----
                        .requestMatchers(HttpMethod.GET, "/api/audit-logs").hasRole("ADMIN")

                        .anyRequest().authenticated())
                .authenticationProvider(daoAuthenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
