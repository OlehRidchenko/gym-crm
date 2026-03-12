package ua.cherkasy.gym.mapper;

import org.mapstruct.Mapper;
import ua.cherkasy.gym.config.MapperConfig;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.entity.TrainingType;

/**
 * MapStruct mapper interface for converting between {@link TrainingType} entities and {@link TrainingTypeDto} objects.
 */
@Mapper(config = MapperConfig.class)
public interface TrainingTypeMapper {
    /**
     * Converts a {@link TrainingType} entity to a {@link TrainingTypeDto}.
     *
     * @param trainingType the {@link TrainingType} entity to convert
     * @return {@link TrainingTypeDto} object
     */
    TrainingTypeDto toDto(TrainingType trainingType);

    /**
     * Converts a {@link TrainingTypeDto} to a {@link TrainingType} entity.
     *
     * @param dto the {@link TrainingTypeDto} to convert
     * @return {@link TrainingType} entity
     */
    TrainingType toModel(TrainingTypeDto dto);
}
