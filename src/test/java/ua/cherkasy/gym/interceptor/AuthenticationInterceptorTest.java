package ua.cherkasy.gym.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.cherkasy.gym.exception.AuthenticationException;
import ua.cherkasy.gym.service.AuthenticationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthenticationInterceptorTest {
    private AuthenticationService authenticationService;
    private AuthenticationInterceptor interceptor;

    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        authenticationService = mock(AuthenticationService.class);
        interceptor = new AuthenticationInterceptor(authenticationService);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
    }

    @Test
    void preHandleShouldReturnTrueIfCredentialsValid() throws Exception {
        when(request.getHeader("X-Username")).thenReturn("user");
        when(request.getHeader("X-Password")).thenReturn("password");
        when(authenticationService.authenticate("user", "password"))
                .thenReturn(true);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertThat(result).isTrue();

        verify(authenticationService).authenticate("user", "password");
        verify(response, never()).setStatus(anyInt());
    }

    @Test
    void preHandleShouldReturnFalseIfAuthenticationFails() throws Exception {
        when(request.getHeader("X-Username")).thenReturn("user");
        when(request.getHeader("X-Password")).thenReturn("wrong");

        when(authenticationService.authenticate("user", "wrong"))
                .thenReturn(false);

        boolean result = interceptor.preHandle(request, response, new Object());

        assertThat(result).isFalse();
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void preHandleShouldThrowAuthenticationExceptionIfHeadersMissing() {
        when(request.getHeader("X-Username")).thenReturn(null);
        when(request.getHeader("X-Password")).thenReturn(null);

        assertThatThrownBy(
                () -> interceptor.preHandle(request, response, new Object())
        )
                .isInstanceOf(AuthenticationException.class)
                .hasMessage("Authentication headers are required");

        verify(authenticationService, never()).authenticate(any(), any());
    }

    @Test
    void preHandleShouldThrowAuthenticationExceptionIfHeadersBlank() {
        when(request.getHeader("X-Username")).thenReturn(" ");
        when(request.getHeader("X-Password")).thenReturn("");

        assertThatThrownBy(() ->
                interceptor.preHandle(request, response, new Object())
        )
                .isInstanceOf(AuthenticationException.class)
                .hasMessage("Authentication headers are required");

        verify(authenticationService, never()).authenticate(any(), any());
    }
}
