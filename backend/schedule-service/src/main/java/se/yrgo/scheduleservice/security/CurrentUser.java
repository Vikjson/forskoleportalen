package se.yrgo.scheduleservice.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Hjälpmetoder för att läsa inloggad användare ur den delade sessionen. */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long id() {
        return Long.valueOf(auth().getName()); // principal = användarens id (satt av user-service)
    }

    public static boolean hasRole(String role) {
        return auth().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    /** Namnet som user-service sparade i sessionen, t.ex. "Lisa Lind". */
    public static String name() {
        HttpSession session = request().getSession(false);
        return session == null ? null : (String) session.getAttribute("userName");
    }

    /** Cookie-headern, så att vi kan skicka med sessionen när vi anropar user-service. */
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
