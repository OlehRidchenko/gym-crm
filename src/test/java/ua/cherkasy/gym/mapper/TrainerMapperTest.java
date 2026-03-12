package ua.cherkasy.gym.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.TrainerRegistrationRequestDto;
import ua.cherkasy.gym.dto.request.UpdateTrainerRequestDto;
import ua.cherkasy.gym.dto.response.RegistrationResponseDto;
import ua.cherkasy.gym.entity.Specialization;
import ua.cherkasy.gym.entity.Trainer;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class TrainerMapperTest {
    private final TrainerMapper mapper = Mappers.getMapper(TrainerMapper.class);

    @Test
    void toDtoShouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toDtoShouldMapAllFieldsWhenPresent() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        trainer.setFirstName("John");
        trainer.setLastName("Doe");
        trainer.setUsername("john.doe");
        trainer.setPassword("pass");
        trainer.setActive(true);
        trainer.setSpecialization(Specialization.BODYBUILDING);

        TrainerDto dto = mapper.toDto(trainer);

        assertAll(
                () -> assertThat(dto.getId()).isEqualTo(1L),
                () -> assertThat(dto.getFirstName()).isEqualTo("John"),
                () -> assertThat(dto.getLastName()).isEqualTo("Doe"),
                () -> assertThat(dto.getUsername()).isEqualTo("john.doe"),
                () -> assertThat(dto.getPassword()).isEqualTo("pass"),
                () -> assertThat(dto.isActive()).isTrue(),
                () -> assertThat(dto.getSpecialization()).isEqualTo(Specialization.BODYBUILDING)
        );
    }

    @Test
    void toDtoShouldHandleNullFields() {
        Trainer trainer = new Trainer();
        trainer.setId(null);
        trainer.setFirstName(null);
        trainer.setLastName(null);
        trainer.setUsername(null);
        trainer.setPassword(null);
        trainer.setActive(false);
        trainer.setSpecialization(null);

        TrainerDto dto = mapper.toDto(trainer);

        assertAll(
                () -> assertThat(dto.getId()).isNull(),
                () -> assertThat(dto.getFirstName()).isNull(),
                () -> assertThat(dto.getLastName()).isNull(),
                () -> assertThat(dto.getUsername()).isNull(),
                () -> assertThat(dto.getPassword()).isNull(),
                () -> assertThat(dto.isActive()).isFalse(),
                () -> assertThat(dto.getSpecialization()).isNull()
        );
    }

    @Test
    void toModelShouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toModel(null)).isNull();
    }

    @Test
    void toModelShouldMapAllFieldsWhenPresent() {
        TrainerDto dto = new TrainerDto();
        dto.setId(2L);
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setUsername("jane.smith");
        dto.setPassword("pass2");
        dto.setActive(true);
        dto.setSpecialization(Specialization.CROSSFIT);

        Trainer trainer = mapper.toModel(dto);

        assertAll(
                () -> assertThat(trainer.getId()).isEqualTo(2L),
                () -> assertThat(trainer.getFirstName()).isEqualTo("Jane"),
                () -> assertThat(trainer.getLastName()).isEqualTo("Smith"),
                () -> assertThat(trainer.getUsername()).isEqualTo("jane.smith"),
                () -> assertThat(trainer.getPassword()).isEqualTo("pass2"),
                () -> assertThat(trainer.isActive()).isTrue(),
                () -> assertThat(trainer.getSpecialization()).isEqualTo(Specialization.CROSSFIT)
        );
    }

    @Test
    void toModelShouldHandleNullFields() {
        TrainerDto dto = new TrainerDto();
        dto.setId(null);
        dto.setFirstName(null);
        dto.setLastName(null);
        dto.setUsername(null);
        dto.setPassword(null);
        dto.setActive(false);
        dto.setSpecialization(null);

        Trainer trainer = mapper.toModel(dto);

        assertAll(
                () -> assertThat(trainer.getId()).isNull(),
                () -> assertThat(trainer.getFirstName()).isNull(),
                () -> assertThat(trainer.getLastName()).isNull(),
                () -> assertThat(trainer.getUsername()).isNull(),
                () -> assertThat(trainer.getPassword()).isNull(),
                () -> assertThat(trainer.isActive()).isFalse(),
                () -> assertThat(trainer.getSpecialization()).isNull()
        );
    }

    @Test
    void fromRegistrationRequestReturnsNullWhenRequestIsNull() {
        assertThat(mapper.fromRegistrationRequest(null)).isNull();
    }

    @Test
    void fromRegistrationRequestMapsAllFieldsAndSkipsNulls() {
        TrainerRegistrationRequestDto dto =
                new TrainerRegistrationRequestDto();

        dto.setFirstName("John");
        dto.setLastName(null);
        dto.setSpecialization(Specialization.BOXING);

        TrainerDto result = mapper.fromRegistrationRequest(dto);
        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getFirstName()).isEqualTo("John"),
                () -> assertThat(result.getLastName()).isNull(),
                () -> assertThat(result.getSpecialization())
                        .isEqualTo(Specialization.BOXING)
        );
    }

    @Test
    void toRegistrationResponseReturnsNullWhenDtoIsNull() {
        assertThat(mapper.toRegistrationResponse(null)).isNull();
    }

    @Test
    void toRegistrationResponseMapsOnlyNonNullFields() {
        TrainerDto dto = new TrainerDto();
        dto.setUsername("trainer1");
        dto.setPassword(null);

        RegistrationResponseDto response =
                mapper.toRegistrationResponse(dto);

        assertAll(
                () -> assertThat(response).isNotNull(),
                () -> assertThat(response.getUsername()).isEqualTo("trainer1"),
                () -> assertThat(response.getPassword()).isNull()
        );
    }

    @Test
    void fromUpdateRequestShouldDoNothingWhenRequestIsNull() {
        TrainerDto existing = new TrainerDto();
        existing.setUsername("existing.username");

        mapper.fromUpdateRequest(null, existing);

        assertThat(existing.getUsername()).isEqualTo("existing.username");
    }

    @Test
    void fromUpdateRequestUpdatesFieldsCorrectly() {
        UpdateTrainerRequestDto request = new UpdateTrainerRequestDto();
        request.setFirstName("Alex");
        request.setUsername("alex.trainer");

        TrainerDto existing = new TrainerDto();
        existing.setFirstName("Old");
        existing.setUsername("old.username");

        mapper.fromUpdateRequest(request, existing);

        assertAll(
                () -> assertThat(existing.getFirstName()).isEqualTo("Alex"),
                () -> assertThat(existing.getUsername()).isEqualTo("alex.trainer")
        );
    }
}
