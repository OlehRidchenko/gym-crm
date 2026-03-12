package ua.cherkasy.gym.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import ua.cherkasy.gym.dto.response.ErrorResponse;
import ua.cherkasy.gym.exception.AuthenticationException;
import ua.cherkasy.gym.exception.EntityNotFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleValidationExceptionsShouldReturnBadRequestWithErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        ObjectError error1 = new ObjectError("field1", "Field1 must not be blank");
        ObjectError error2 = new ObjectError("field2", "Field2 invalid");

        when(bindingResult.getAllErrors()).thenReturn(Arrays.asList(error1, error2));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleValidationExceptions(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                "Validation Exception Response",
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getStatusCode()).isEqualTo(400),
                () -> assertThat(body.getMessage()).isEqualTo("Validation failed"),
                () -> assertThat(body.getDetails())
                        .containsKey("validationErrors")
                        .extractingByKey("validationErrors")
                        .asList()
                        .containsExactly("Field1 must not be blank", "Field2 invalid")
        );
    }

    @Test
    void handleEntityNotFoundExceptionShouldReturnNotFound() {
        EntityNotFoundException ex = new EntityNotFoundException("User not found");

        ResponseEntity<ErrorResponse> response = handler.handleEntityNotFoundException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                "EntityNotFoundException Response",
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getStatusCode()).isEqualTo(404),
                () -> assertThat(body.getMessage()).isEqualTo("Entity not found"),
                () -> assertThat(body.getDetails())
                        .containsEntry("error", "User not found")
        );
    }

    @Test
    void handleAuthenticationExceptionShouldReturnUnauthorized() {
        AuthenticationException ex = new AuthenticationException("Invalid credentials") {};

        ResponseEntity<ErrorResponse> response = handler.handleAuthenticationException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                "AuthenticationException Response",
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getStatusCode()).isEqualTo(401),
                () -> assertThat(body.getMessage()).isEqualTo("Authentication failed"),
                () -> assertThat(body.getDetails())
                        .containsEntry("error", "Invalid credentials")
        );
    }

    @Test
    void handleGlobalExceptionShouldReturnInternalServerError() {
        Exception ex = new Exception("Something went wrong");

        ResponseEntity<ErrorResponse> response = handler.handleGlobalException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                "Global Exception Response",
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getStatusCode()).isEqualTo(500),
                () -> assertThat(body.getMessage()).isEqualTo("Internal server error"),
                () -> assertThat(body.getDetails())
                        .containsEntry("error", "Something went wrong"),
                () -> assertThat(body.getTimestamp()).isBeforeOrEqualTo(LocalDateTime.now())
        );
    }
}
