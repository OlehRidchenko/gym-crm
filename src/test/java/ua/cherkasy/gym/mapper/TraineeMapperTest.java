package ua.cherkasy.gym.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.request.TraineeRegistrationRequestDto;
import ua.cherkasy.gym.dto.request.UpdateTraineeRequestDto;
import ua.cherkasy.gym.dto.response.RegistrationResponseDto;
import ua.cherkasy.gym.entity.Trainee;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class TraineeMapperTest {
    private final TraineeMapper mapper = Mappers.getMapper(TraineeMapper.class);

    @Test
    void toDtoShouldReturnNullWhenInputIsNull() {
        TraineeDto result = mapper.toDto(null);
        assertThat(result).isNull();
    }

    @Test
    void toDtoShouldMapAllFieldsWhenPresent() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        trainee.setFirstName("John");
        trainee.setLastName("Doe");
        trainee.setUsername("john.doe");
        trainee.setPassword("pass");
        trainee.setActive(true);
        trainee.setDateOfBirth(LocalDate.of(1990, 1, 1));
        trainee.setAddress("Street 1");

        TraineeDto dto = mapper.toDto(trainee);

        assertAll(
                () -> assertThat(dto.getId()).isEqualTo(1L),
                () -> assertThat(dto.getFirstName()).isEqualTo("John"),
                () -> assertThat(dto.getLastName()).isEqualTo("Doe"),
                () -> assertThat(dto.getUsername()).isEqualTo("john.doe"),
                () -> assertThat(dto.getPassword()).isEqualTo("pass"),
                () -> assertThat(dto.isActive()).isTrue(),
                () -> assertThat(dto.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1)),
                () -> assertThat(dto.getAddress()).isEqualTo("Street 1")
        );
    }

    @Test
    void toDtoShouldHandleNullFields() {
        Trainee trainee = new Trainee();
        trainee.setActive(false);

        TraineeDto dto = mapper.toDto(trainee);

        assertAll(
                () -> assertThat(dto.getId()).isNull(),
                () -> assertThat(dto.getFirstName()).isNull(),
                () -> assertThat(dto.getLastName()).isNull(),
                () -> assertThat(dto.getUsername()).isNull(),
                () -> assertThat(dto.getPassword()).isNull(),
                () -> assertThat(dto.isActive()).isFalse(),
                () -> assertThat(dto.getDateOfBirth()).isNull(),
                () -> assertThat(dto.getAddress()).isNull()
        );
    }

    @Test
    void toModelShouldMapAllFields() {
        TraineeDto dto = new TraineeDto();
        dto.setId(2L);
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setUsername("jane.smith");
        dto.setPassword("pass2");
        dto.setActive(true);
        dto.setDateOfBirth(LocalDate.of(1995, 5, 5));
        dto.setAddress("Street 2");

        Trainee trainee = mapper.toModel(dto);

        assertAll(
                () -> assertThat(trainee.getId()).isEqualTo(2L),
                () -> assertThat(trainee.getFirstName()).isEqualTo("Jane"),
                () -> assertThat(trainee.getLastName()).isEqualTo("Smith"),
                () -> assertThat(trainee.getUsername()).isEqualTo("jane.smith"),
                () -> assertThat(trainee.getPassword()).isEqualTo("pass2"),
                () -> assertThat(trainee.isActive()).isTrue(),
                () -> assertThat(trainee.getDateOfBirth()).isEqualTo(LocalDate.of(1995, 5, 5)),
                () -> assertThat(trainee.getAddress()).isEqualTo("Street 2"),
                () -> assertThat(trainee.getTrainers()).isEmpty(),
                () -> assertThat(trainee.getTrainings()).isEmpty()
        );
    }

    @Test
    void toModelShouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toModel(null)).isNull();
    }

    @Test
    void toModelShouldHandleNullFieldsIndividually() {
        TraineeDto dto = new TraineeDto();
        dto.setId(null);
        dto.setFirstName(null);
        dto.setLastName("Smith");
        dto.setUsername(null);
        dto.setPassword("pass");
        dto.setActive(false);
        dto.setDateOfBirth(null);
        dto.setAddress("Street");

        Trainee trainee = mapper.toModel(dto);

        assertAll(
                () -> assertThat(trainee.getId()).isNull(),
                () -> assertThat(trainee.getFirstName()).isNull(),
                () -> assertThat(trainee.getLastName()).isEqualTo("Smith"),
                () -> assertThat(trainee.getUsername()).isNull(),
                () -> assertThat(trainee.getPassword()).isEqualTo("pass"),
                () -> assertThat(trainee.isActive()).isFalse(),
                () -> assertThat(trainee.getDateOfBirth()).isNull(),
                () -> assertThat(trainee.getAddress()).isEqualTo("Street")
        );
    }

    @Test
    void toModelShouldHandlePartialNullFields() {
        TraineeDto dto = new TraineeDto();
        dto.setId(null);
        dto.setFirstName("Alice");
        dto.setLastName(null);
        dto.setUsername("alice123");
        dto.setPassword(null);
        dto.setActive(true);
        dto.setDateOfBirth(LocalDate.of(2000, 1, 1));
        dto.setAddress(null);

        Trainee trainee = mapper.toModel(dto);

        assertAll(
                () -> assertThat(trainee.getId()).isNull(),
                () -> assertThat(trainee.getFirstName()).isEqualTo("Alice"),
                () -> assertThat(trainee.getLastName()).isNull(),
                () -> assertThat(trainee.getUsername()).isEqualTo("alice123"),
                () -> assertThat(trainee.getPassword()).isNull(),
                () -> assertThat(trainee.isActive()).isTrue(),
                () -> assertThat(trainee.getDateOfBirth()).isEqualTo(LocalDate.of(2000, 1, 1)),
                () -> assertThat(trainee.getAddress()).isNull()
        );
    }

    @Test
    void fromRegistrationRequestShouldReturnNullWhenRequestIsNull() {
        assertThat(mapper.fromRegistrationRequest(null)).isNull();
    }

    @Test
    void fromRegistrationRequestShouldMapAllFields() {
        TraineeRegistrationRequestDto request = new TraineeRegistrationRequestDto();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setDateOfBirth(LocalDate.of(1990, 1, 1));
        request.setAddress("Street 1");

        TraineeDto result = mapper.fromRegistrationRequest(request);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getFirstName()).isEqualTo("John"),
                () -> assertThat(result.getLastName()).isEqualTo("Doe"),
                () -> assertThat(result.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1)),
                () -> assertThat(result.getAddress()).isEqualTo("Street 1")
        );
    }

    @Test
    void fromRegistrationRequestShouldHandleNullOptionalFields() {
        TraineeRegistrationRequestDto request = new TraineeRegistrationRequestDto();
        request.setFirstName(null);
        request.setLastName(null);
        request.setDateOfBirth(null);
        request.setAddress(null);

        TraineeDto result = mapper.fromRegistrationRequest(request);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getFirstName()).isNull(),
                () -> assertThat(result.getLastName()).isNull(),
                () -> assertThat(result.getDateOfBirth()).isNull(),
                () -> assertThat(result.getAddress()).isNull()
        );
    }

    @Test
    void toRegistrationResponseShouldReturnNullWhenDtoIsNull() {
        assertThat(mapper.toRegistrationResponse(null)).isNull();
    }

    @Test
    void toRegistrationResponseShouldMapAllFields() {
        TraineeDto dto = new TraineeDto();
        dto.setUsername("john.doe");
        dto.setPassword("pass");

        RegistrationResponseDto result = mapper.toRegistrationResponse(dto);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getUsername()).isEqualTo("john.doe"),
                () -> assertThat(result.getPassword()).isEqualTo("pass")
        );
    }

    @Test
    void toRegistrationResponseShouldHandleNullFields() {
        TraineeDto dto = new TraineeDto();
        dto.setUsername(null);
        dto.setPassword(null);

        RegistrationResponseDto result = mapper.toRegistrationResponse(dto);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getUsername()).isNull(),
                () -> assertThat(result.getPassword()).isNull()
        );
    }

    @Test
    void fromUpdateRequestShouldDoNothingWhenDtoIsNull() {
        TraineeDto trainee = new TraineeDto();
        trainee.setUsername("existing");
        mapper.fromUpdateRequest(null, trainee);

        assertThat(trainee.getUsername()).isEqualTo("existing");
    }

    @Test
    void fromUpdateRequestShouldMapAllFields() {
        UpdateTraineeRequestDto dto = new UpdateTraineeRequestDto();
        dto.setUsername("john.doe");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setDateOfBirth(LocalDate.of(1995, 5, 5));
        dto.setAddress("Street 5");
        dto.setIsActive(true);

        TraineeDto trainee = new TraineeDto();

        mapper.fromUpdateRequest(dto, trainee);

        assertAll(
                () -> assertThat(trainee.getUsername()).isEqualTo("john.doe"),
                () -> assertThat(trainee.getFirstName()).isEqualTo("John"),
                () -> assertThat(trainee.getLastName()).isEqualTo("Doe"),
                () -> assertThat(trainee.getDateOfBirth()).isEqualTo(LocalDate.of(1995, 5, 5)),
                () -> assertThat(trainee.getAddress()).isEqualTo("Street 5")
        );
    }

    @Test
    void fromUpdateRequest_shouldIgnoreNullFields() {
        UpdateTraineeRequestDto dto = new UpdateTraineeRequestDto();
        dto.setUsername(null);
        dto.setFirstName(null);
        dto.setLastName(null);
        dto.setDateOfBirth(null);
        dto.setAddress(null);
        dto.setIsActive(true);

        TraineeDto trainee = new TraineeDto();
        trainee.setUsername("existing.username");
        trainee.setFirstName("Existing");
        trainee.setLastName("User");
        trainee.setDateOfBirth(LocalDate.of(1990, 1, 1));
        trainee.setAddress("Existing address");

        mapper.fromUpdateRequest(dto, trainee);

        assertAll(
                () -> assertThat(trainee.getUsername()).isEqualTo("existing.username"),
                () -> assertThat(trainee.getFirstName()).isEqualTo("Existing"),
                () -> assertThat(trainee.getLastName()).isEqualTo("User"),
                () -> assertThat(trainee.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1)),
                () -> assertThat(trainee.getAddress()).isEqualTo("Existing address")
        );
    }
}
