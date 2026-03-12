package ua.cherkasy.gym.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.entity.TrainingType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class TrainingTypeMapperTest {
    private final TrainingTypeMapper trainingTypeMapper = Mappers.getMapper(TrainingTypeMapper.class);

    private TrainingType trainingType;
    private TrainingTypeDto trainingTypeDto;

    @BeforeEach
    void setUp() {
        trainingType = new TrainingType();
        trainingType.setId(1L);
        trainingType.setTypeName("Strength");

        trainingTypeDto = new TrainingTypeDto();
        trainingTypeDto.setTypeName("Cardio");
    }

    @Test
    void toDtoShouldMapAllFields() {
        TrainingTypeDto dto = trainingTypeMapper.toDto(trainingType);

        assertAll(
                () -> assertThat(dto).isNotNull(),
                () -> assertThat(dto.getTypeName()).isEqualTo("Strength")
        );
    }

    @Test
    void toModelShouldMapAllFields() {
        TrainingType model = trainingTypeMapper.toModel(trainingTypeDto);

        assertAll(
                () -> assertThat(model).isNotNull(),
                () -> assertThat(model.getTypeName()).isEqualTo("Cardio")
        );
    }

    @Test
    void toDtoShouldReturnNullWhenInputIsNull() {
        assertAll(
                () -> assertThat(trainingTypeMapper.toDto(null)).isNull(),
                () -> assertThat(trainingTypeMapper.toDto(new TrainingType())).isNotNull()
        );
    }

    @Test
    void toModelShouldReturnNullWhenInputIsNull() {
        assertAll(
                () -> assertThat(trainingTypeMapper.toModel(null)).isNull(),
                () -> assertThat(trainingTypeMapper.toModel(new TrainingTypeDto())).isNotNull()
        );
    }
}
