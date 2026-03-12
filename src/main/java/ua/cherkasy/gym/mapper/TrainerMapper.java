package ua.cherkasy.gym.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ua.cherkasy.gym.config.MapperConfig;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.TrainerRegistrationRequestDto;
import ua.cherkasy.gym.dto.request.UpdateTrainerRequestDto;
import ua.cherkasy.gym.dto.response.RegistrationResponseDto;
import ua.cherkasy.gym.entity.Trainer;

/**
 * MapStruct mapper interface for converting between {@link Trainer} entities and {@link TrainerDto} objects.
 */
@Mapper(config = MapperConfig.class)
public interface TrainerMapper {
    /**
     * Converts a {@link Trainer} entity to a {@link TrainerDto}.
     *
     * @param trainer the {@link Trainer} entity to convert
     * @return {@link TrainerDto} object
     */
    TrainerDto toDto(Trainer trainer);

    /**
     * Converts a {@link TrainerDto} to a {@link Trainer} entity.
     * The {@code trainees} and {@code trainings} fields are ignored during this mapping.
     *
     * @param dto the {@link TrainerDto} to convert
     * @return {@link Trainer} entity
     */
    @Mapping(target = "trainees", ignore = true)
    @Mapping(target = "trainings", ignore = true)
    Trainer toModel(TrainerDto dto);

    /**
     * Converts a {@link TrainerRegistrationRequestDto} into a {@link TrainerDto}.
     *
     * @param requestDto the registration request data transfer object
     * @return the corresponding {@link TrainerDto} object
     */
    TrainerDto fromRegistrationRequest(TrainerRegistrationRequestDto requestDto);

    /**
     * Converts a {@link TrainerDto} into a {@link RegistrationResponseDto}.
     *
     * @param dto the {@link TrainerDto} to convert
     * @return the registration response data transfer object
     */
    RegistrationResponseDto toRegistrationResponse(TrainerDto dto);

    /**
     * Updates an existing {@link TrainerDto} with fields from {@link UpdateTrainerRequestDto}.
     *
     * @param request  the update request DTO
     * @param existing the existing TrainerDto to update
     */
    void fromUpdateRequest(UpdateTrainerRequestDto request, @MappingTarget TrainerDto existing);
}
