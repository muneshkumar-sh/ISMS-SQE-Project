
package com.isms.backend.security;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SessionRegistry sessionRegistry,
            CookieCsrfTokenRepository csrfTokenRepository)
            throws Exception {

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository)
            )
            .authorizeHttpRequests(auth -> auth

                // Authentication
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf")
                    .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login")
                    .permitAll()
                .requestMatchers("/api/auth/me", "/api/auth/logout")
                    .authenticated()

                // User management
                .requestMatchers("/api/users", "/api/users/**")
                    .hasRole("OWNER")

                // Stock management
                .requestMatchers("/api/products/*/stock/**")
                    .hasAnyRole("OWNER", "MANAGER")

                // Product management
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**")
                    .hasAnyRole("OWNER", "MANAGER", "STAFF")
                .requestMatchers("/api/products", "/api/products/**")
                    .hasAnyRole("OWNER", "MANAGER")

                // Sales management
                .requestMatchers(HttpMethod.POST, "/api/sales")
                    .hasAnyRole("OWNER", "MANAGER", "STAFF")

                .requestMatchers(HttpMethod.GET, "/api/sales/my")
                    .hasAnyRole("OWNER", "MANAGER", "STAFF")

                .requestMatchers(HttpMethod.GET, "/api/sales", "/api/sales/**")
                    .hasAnyRole("OWNER", "MANAGER")

                // Dashboard
                .requestMatchers(HttpMethod.GET, "/api/dashboard/low-stock")
                    .hasAnyRole("OWNER", "MANAGER", "STAFF")

                .requestMatchers(HttpMethod.GET, "/api/dashboard", "/api/dashboard/**")
                    .hasAnyRole("OWNER", "MANAGER")

                // Reports
                .requestMatchers("/api/reports", "/api/reports/**")
                    .hasAnyRole("OWNER", "MANAGER")

                // Deny unspecified endpoints
                .anyRequest().denyAll()
                )
                .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                    .maximumSessions(-1)
                    .sessionRegistry(sessionRegistry)
                    .expiredSessionStrategy(event -> {
                        HttpServletResponse response = event.getResponse();

                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");

                        response.getWriter().write(
                            "{\"message\":\"Session expired. Please login again.\"}"
                        );
                    })
                )
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
