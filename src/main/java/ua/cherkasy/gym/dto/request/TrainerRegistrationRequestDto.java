package ua.cherkasy.gym.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import ua.cherkasy.gym.entity.Specialization;

@Getter
@Setter
public class TrainerRegistrationRequestDto {
    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull
    private Specialization specialization;
}
