package ua.cherkasy.gym.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivationRequestDto {
    @NotNull
    private boolean isActive;
}
