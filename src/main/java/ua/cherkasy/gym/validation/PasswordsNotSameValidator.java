package ua.cherkasy.gym.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.cherkasy.gym.dto.request.ChangePasswordRequestDto;

public class PasswordsNotSameValidator
        implements ConstraintValidator<PasswordsNotSame, ChangePasswordRequestDto> {

    @Override
    public boolean isValid(ChangePasswordRequestDto dto,
                           ConstraintValidatorContext context) {
        if (dto.getOldPassword() == null || dto.getNewPassword() == null) {
            return true;
        }

        return !dto.getOldPassword().equals(dto.getNewPassword());
    }
}