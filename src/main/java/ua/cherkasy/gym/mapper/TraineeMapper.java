package ua.cherkasy.gym.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ua.cherkasy.gym.config.MapperConfig;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.request.TraineeRegistrationRequestDto;
import ua.cherkasy.gym.dto.request.UpdateTraineeRequestDto;
import ua.cherkasy.gym.dto.response.RegistrationResponseDto;
import ua.cherkasy.gym.entity.Trainee;

/**
 * MapStruct mapper interface for converting between {@link Trainee} entities and {@link TraineeDto} objects.
 */
@Mapper(config = MapperConfig.class)
public interface TraineeMapper {
    /**
     * Converts a {@link Trainee} entity to a {@link TraineeDto}.
     *
     * @param trainee the {@link Trainee} entity to convert
     * @return @link TraineeDto} object
     */
    TraineeDto toDto(Trainee trainee);

    /**
     * Converts a {@link TraineeDto} to a {@link Trainee} entity.
     * The {@code trainers} and {@code trainings} fields are ignored during this mapping.
     *
     * @param dto the {@link TraineeDto} to convert
     * @return {@link Trainee} entity
     */
    @Mapping(target = "trainers", ignore = true)
    @Mapping(target = "trainings", ignore = true)
    Trainee toModel(TraineeDto dto);

    /**
     * Converts a {@link TraineeRegistrationRequestDto} into a {@link TraineeDto}.
     *
     * @param requestDto the registration request data transfer object
     * @return the corresponding {@link TraineeDto} object
     */
    TraineeDto fromRegistrationRequest(TraineeRegistrationRequestDto requestDto);

    /**
     * Converts a {@link TraineeDto} into a {@link RegistrationResponseDto}.
     *
     * @param dto the {@link TraineeDto} to convert
     * @return the registration response data transfer object
     */
    RegistrationResponseDto toRegistrationResponse(TraineeDto dto);

    /**
     * Updates an existing {@link UpdateTraineeRequestDto} into a {@link TraineeDto}.
     *
     * @param dto the update request data transfer object
     * @return the corresponding {@link TraineeDto} with updated fields
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void fromUpdateRequest(UpdateTraineeRequestDto dto,
                           @MappingTarget TraineeDto traineeDto);
}

