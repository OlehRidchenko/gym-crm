package ua.cherkasy.gym.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import ua.cherkasy.gym.validation.PasswordsNotSame;
import ua.cherkasy.gym.validation.ValidPassword;
import ua.cherkasy.gym.validation.ValidUsername;

@Getter
@Setter
@PasswordsNotSame
public class ChangePasswordRequestDto {
    @ValidUsername
    @NotBlank
    private String username;

    @ValidPassword
    @NotBlank
    private String oldPassword;

    @ValidPassword
    @NotBlank
    private String newPassword;
}
