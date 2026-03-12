package ua.cherkasy.gym.annotation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ua.cherkasy.gym.dto.request.ChangePasswordRequestDto;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ChangePasswordRequestDtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validateShouldReturnNoViolationsIfAllFieldsValid() {
        ChangePasswordRequestDto dto = buildDto("validUser", "OldPassword1!", "NewPassword2!");

        Set<ConstraintViolation<ChangePasswordRequestDto>> violations =
                validator.validate(dto);

        assertThat(violations).isEmpty();
    }

    @Test
    void validateShouldReturnViolationIfUsernameInvalid() {
        ChangePasswordRequestDto dto = buildDto("inv@", "OldPassword1!", "NewPassword2!");

        var violations = validator.validate(dto);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("username"));
    }

    @Test
    void validateShouldReturnViolationIfOldPasswordTooWeak() {
        ChangePasswordRequestDto dto = buildDto("validUser", "weakpass", "NewPassword2!");

        var violations = validator.validate(dto);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("oldPassword"));
    }

    @Test
    void validateShouldReturnViolationIfNewPasswordTooWeak() {
        ChangePasswordRequestDto dto = buildDto("validUser", "OldPassword1!", "weakpass");

        var violations = validator.validate(dto);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("newPassword"));
    }

    @Test
    void validateShouldReturnViolationIfPasswordsAreSame() {
        ChangePasswordRequestDto dto = buildDto("validUser", "SamePassword1!", "SamePassword1!");

        var violations = validator.validate(dto);

        assertThat(violations)
                .anyMatch(v ->
                        v.getMessage().equals("New password must be different from old password")
                );
    }

    @Test
    void validateShouldReturnNoViolationIfPasswordsDifferent() {
        ChangePasswordRequestDto dto = buildDto("validUser", "OldPassword1!", "NewPassword2!");

        var violations = validator.validate(dto);

        assertThat(violations)
                .noneMatch(v ->
                        v.getMessage().equals("New password must be different from old password")
                );
    }

    private ChangePasswordRequestDto buildDto(
            String username,
            String oldPassword,
            String newPassword
    ) {
        ChangePasswordRequestDto dto = new ChangePasswordRequestDto();
        dto.setUsername(username);
        dto.setOldPassword(oldPassword);
        dto.setNewPassword(newPassword);
        return dto;
    }
}