package se.yrgo.userservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import se.yrgo.userservice.domain.Role;

/**
 * Utility class for easy, readable access to authorization related functions of the current user.
 */
public final class CurrentUser {
    public static final String NAME_ATTRIBUTE = "userFullName";
    public static final String ID_ATTRIBUTE = "userId";

    private CurrentUser() {
    }

    public static String email() {
        return auth().getName();
    }

    public static boolean hasRole(String role) {
        return auth().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    public static Role getRole() {
        var role = auth().getAuthorities().stream()
                .map(a -> {
                    String r = a.getAuthority().substring(a.getAuthority().indexOf("_") + 1);
                    return Role.fromString(r);
                }).findAny();
        return role.orElse(null);
    }

    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }

    private static Authentication auth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
