package com.ec.chat_backend.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configures stateless API security, JWT verification, password hashing, and
 * explicitly trusted cross-origin browser origins.
 *
 * <p>Native Android clients do not require browser CORS permission. Browser
 * origins must be supplied explicitly through application configuration.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    /** Validated JWT signing and verification settings shared by security components. */
    private final JwtProperties jwtProperties;

    /** Comma-separated browser origins allowed to make cross-origin requests. */
    private final String allowedOrigins;

    /**
     * Creates the security configuration with validated JWT settings and trusted origins.
     *
     * @param jwtProperties validated JWT secret and token lifetime settings
     * @param allowedOrigins comma-separated list of trusted browser origins; may be blank
     */
    public SecurityConfig(
            JwtProperties jwtProperties,
            @Value("${app.cors.allowed-origins:}") String allowedOrigins) {
        this.jwtProperties = jwtProperties;
        this.allowedOrigins = allowedOrigins;
    }

    /**
     * Creates the filter chain for explicitly public routes and static resources.
     *
     * @param http Spring Security HTTP configuration
     * @return the stateless filter chain for public routes
     * @throws Exception if the filter chain cannot be built
     */
    @Bean
    @Order(1)
    public SecurityFilterChain publicFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(
                    "/api/v1/auth/login",
                    "/api/v1/auth/register",
                    "/api/v1/auth/refresh",
                    "/api/v1/auth/google",
                    "/api/v1/auth/register-google",
                    "/api/v1/auth/verify-email",
                    "/api/v1/auth/resend-verification",
                    "/api/v1/auth/request-reactivation",
                    "/api/v1/auth/verify-reactivation",
                    "/api/v1/auth/status",
                    "/api/v1/auth/password-reset",
                    "/api/v1/auth/verify-reset-otp",
                    "/api/v1/auth/reset-password",
                    "/api/v1/auth/cancel-deletion-link",
                    "/api/v1/users/avatars/**",
                    "/api/v1/communication/conversations/wallpapers/**",
                    "/actuator/**",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                )
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }

    /**
     * Creates the authenticated filter chain for all routes not matched as public.
     *
     * @param http Spring Security HTTP configuration
     * @return the stateless JWT-authenticated API filter chain
     * @throws Exception if the filter chain cannot be built
     */
    @Bean
    @Order(2)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }

    /**
     * Builds the CORS policy from explicitly configured trusted browser origins.
     *
     * <p>An empty origin list denies cross-origin browser requests. Same-origin
     * requests and native mobile networking are not governed by browser CORS.
     *
     * @return the CORS configuration source used by both security filter chains
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Creates the decoder used to validate HS256 access tokens.
     *
     * @return a JWT decoder configured with the validated application secret
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(
                        new javax.crypto.spec.SecretKeySpec(
                                jwtProperties.secretKey().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                                "HmacSHA256"))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Creates the password encoder used for local account credentials.
     *
     * @return a BCrypt password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
