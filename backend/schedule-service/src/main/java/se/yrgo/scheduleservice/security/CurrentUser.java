package se.yrgo.scheduleservice.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Helper methods for retrieving the logged-in user from the shared session.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long id() {
        HttpSession session = request().getSession(false);
        return session == null ? null : (Long) session.getAttribute("userId");
    }

    public static boolean hasRole(String role) {
        return auth().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    /**
     * The name saved in the session by user-service, e.g. "Lisa Lind".
     */
    public static String name() {
        HttpSession session = request().getSession(false);
        return session == null ? null : (String) session.getAttribute("userFullName");
    }

    /**
     * The cookie header, used to forward the session when calling user-service.
     */
    public static String cookieHeader() {
        return request().getHeader(HttpHeaders.COOKIE);
    }

    private static HttpServletRequest request() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }

    private static Authentication auth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}