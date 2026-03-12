package ua.cherkasy.gym.mapper;

import org.mapstruct.Mapper;
import ua.cherkasy.gym.config.MapperConfig;
import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.request.AddTrainingRequestDto;
import ua.cherkasy.gym.entity.Training;

/**
 * MapStruct mapper interface for converting between {@link Training} entities and {@link TrainingDto} objects.
 */
@Mapper(config = MapperConfig.class)
public interface TrainingMapper {
    /**
     * Converts a {@link Training} entity to a {@link TrainingDto}.
     *
     * @param training the {@link Training} entity to convert
     * @return {@link TrainingDto} object
     */
    TrainingDto toDto(Training training);

    /**
     * Converts a {@link TrainingDto} to a {@link Training} entity.
     *
     * @param dto the {@link TrainingDto} to convert
     * @return {@link Training} entity
     */
    Training toModel(TrainingDto dto);

    /**
     * Converts an {@link AddTrainingRequestDto} into a {@link TrainingDto}.
     *
     * @param request the add training request data transfer object
     * @return the corresponding {@link TrainingDto} object
     */
    TrainingDto fromAddRequest(AddTrainingRequestDto request);
}
