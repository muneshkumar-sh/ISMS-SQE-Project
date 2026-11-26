package com.isms.backend.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfLogoutHandler;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;

import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SessionRegistry sessionRegistry;
    private final CookieCsrfTokenRepository csrfTokenRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            SessionRegistry sessionRegistry,
            CookieCsrfTokenRepository csrfTokenRepository) {

        this.authenticationManager = authenticationManager;
        this.sessionRegistry = sessionRegistry;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    public record LoginRequest(
            String username,
            String password) {}

    // Retrieve CSRF token
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
                "headerName", token.getHeaderName(),
                "token", token.getToken()
        );
    }

    // Authenticate user and register session
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
                );

        HttpSession session = httpRequest.getSession(false);

        if (session == null) {

            session = httpRequest.getSession(true);

        } else {

            sessionRegistry.removeSessionInformation(
                    session.getId()
            );

            httpRequest.changeSessionId();
        }

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);

        
        session.setAttribute(
        HttpSessionSecurityContextRepository
                .SPRING_SECURITY_CONTEXT_KEY,
        context
);

    // Register authenticated session
    sessionRegistry.registerNewSession(
            session.getId(),
            authentication.getPrincipal()
    );

    // Clear previous CSRF token after authentication
    new CsrfAuthenticationStrategy(csrfTokenRepository)
            .onAuthentication(
                    authentication,
                    httpRequest,
                    httpResponse
            );

    return ResponseEntity.ok(Map.of(
            "username", authentication.getName(),
            "message", "Login successful"
    ));
    }

    // Retrieve currently authenticated user
    @GetMapping("/me")
    public Map<String, Object> currentUser(
            Authentication authentication) {

        return Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities()
                        .stream()
                        .map(a -> a.getAuthority())
                        .toList()
        );
    }

    // Logout and remove registered session
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {

        HttpSession session = request.getSession(false);

        String sessionId =
                session != null ? session.getId() : null;

        // Clear CSRF token during logout
        new CsrfLogoutHandler(csrfTokenRepository)
                .logout(request, response, authentication);

        // Invalidate authenticated session
        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        if (sessionId != null) {

            sessionRegistry.removeSessionInformation(
                    sessionId
            );
        }

        return ResponseEntity.noContent().build();
    }
}