package com.farming.security;

import com.farming.entity.Role;
import com.farming.entity.UserAccount;
import com.farming.service.UserService;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Helper service for querying the authenticated user, programmatic Vaadin login, and logout.
 */
@Component
public class SecurityService {

    private final AuthenticationContext authenticationContext;
    private final UserService userService;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityService(AuthenticationContext authenticationContext,
                           UserService userService,
                           UserDetailsService userDetailsService,
                           PasswordEncoder passwordEncoder) {
        this.authenticationContext = authenticationContext;
        this.userService = userService;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<UserDetails> getAuthenticatedUser() {
        return authenticationContext.getAuthenticatedUser(UserDetails.class);
    }

    public Optional<UserAccount> getCurrentAccount() {
        return getAuthenticatedUser()
                .flatMap(user -> userService.findByEmail(user.getUsername()));
    }

    public boolean isLoggedIn() {
        return getAuthenticatedUser().isPresent();
    }

    public boolean isAdmin() {
        return getCurrentAccount()
                .map(account -> account.getRole() == Role.ADMIN)
                .orElse(false);
    }

    /**
     * Authenticates a user directly from the custom Vaadin LoginView and stores the security context in session.
     */
    public UserAccount authenticate(String email, String rawPassword, HttpServletRequest request) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(email.trim());
        if (!passwordEncoder.matches(rawPassword, userDetails.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        if (request != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        }

        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user missing from database."));
    }

    public void logout() {
        authenticationContext.logout();
    }
}
