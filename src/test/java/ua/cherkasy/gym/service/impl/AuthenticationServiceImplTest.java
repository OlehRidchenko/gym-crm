package ua.cherkasy.gym.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.cherkasy.gym.dao.AuthenticationDao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {
    private static final String USERNAME = "john";
    private static final String PASSWORD = "pass";

    @Mock
    private AuthenticationDao authenticationDao;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    void authenticateShouldReturnTrueWhenCredentialsAreValid() {
        when(authenticationDao.authenticate(USERNAME, PASSWORD))
                .thenReturn(true);

        boolean result = authenticationService.authenticate(USERNAME, PASSWORD);

        assertThat(result).isTrue();

        verify(authenticationDao, times(1))
                .authenticate(USERNAME, PASSWORD);
    }

    @Test
    void authenticateShouldReturnFalseWhenCredentialsAreInvalid() {
        when(authenticationDao.authenticate(USERNAME, PASSWORD))
                .thenReturn(false);

        boolean result = authenticationService.authenticate(USERNAME, PASSWORD);

        assertThat(result).isFalse();

        verify(authenticationDao, times(1))
                .authenticate(USERNAME, PASSWORD);
    }

    @Test
    void authenticateShouldShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {

        assertThatThrownBy(() ->
                authenticationService.authenticate(null, PASSWORD)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username and password must not be null");

        verifyNoInteractions(authenticationDao);
    }

    @Test
    void authenticateShouldShouldThrowIllegalArgumentExceptionWhenPasswordIsNull() {

        assertThatThrownBy(() ->
                authenticationService.authenticate(USERNAME, null)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username and password must not be null");

        verifyNoInteractions(authenticationDao);
    }

    @Test
    void authenticateShouldShouldThrowIllegalArgumentExceptionWhenUsernameAndPasswordAreNull() {

        assertThatThrownBy(() ->
                authenticationService.authenticate(null, null)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username and password must not be null");

        verifyNoInteractions(authenticationDao);
    }
}
