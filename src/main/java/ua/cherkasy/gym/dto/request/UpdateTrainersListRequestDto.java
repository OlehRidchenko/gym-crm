package ua.cherkasy.gym.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UpdateTrainersListRequestDto {
    @NotNull
    @NotEmpty
    private Set<Long> trainerIds;
}
