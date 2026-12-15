package se.yrgo.userservice.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.UserRepository;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.dto.user.UserDto;
import se.yrgo.userservice.security.CurrentUser;
import se.yrgo.userservice.security.LoginRequest;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository, SecurityContextRepository securityContextRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.securityContextRepository = securityContextRepository;
    }

    public UserDto login(LoginRequest loginRequest, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String email = loginRequest.email().toLowerCase();
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, loginRequest.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ogiltigt användarnamn eller lösenord.");
        }

        User user = userRepository.findByEmail(email).orElseThrow();

        HttpSession session = getCleanHttpSession(httpRequest);
        session.setAttribute(CurrentUser.NAME_ATTRIBUTE, user.getFullName()); //For other services convenience, TODO: remove if not used
        session.setAttribute(CurrentUser.ID_ATTRIBUTE, user.getId()); //For other services convenience, TODO: remove if not used

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return DtoMapper.toDto(user);
    }

    /**
     * Guard against 'session fixation'.
     * @param httpRequest
     * @return
     */
    private static HttpSession getCleanHttpSession(HttpServletRequest httpRequest) {
        HttpSession old = httpRequest.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = httpRequest.getSession(true);
        return session;
    }

    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }
}
