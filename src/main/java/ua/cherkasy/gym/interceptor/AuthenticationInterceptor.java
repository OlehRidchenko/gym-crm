package ua.cherkasy.gym.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import ua.cherkasy.gym.exception.AuthenticationException;
import ua.cherkasy.gym.service.AuthenticationService;

@Component
@RequiredArgsConstructor
public class AuthenticationInterceptor implements HandlerInterceptor {
    private static final String USERNAME_HEADER = "X-Username";
    private static final String PASSWORD_HEADER = "X-Password";

    private final AuthenticationService authenticationService;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String username = request.getHeader(USERNAME_HEADER);
        String password = request.getHeader(PASSWORD_HEADER);

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new AuthenticationException("Authentication headers are required");
        }

        if (!authenticationService.authenticate(username, password)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        return true;
    }
}
