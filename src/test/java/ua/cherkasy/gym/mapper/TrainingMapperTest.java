package ua.cherkasy.gym.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.dto.request.AddTrainingRequestDto;
import ua.cherkasy.gym.entity.Specialization;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;
import ua.cherkasy.gym.entity.Training;
import ua.cherkasy.gym.entity.TrainingType;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class TrainingMapperTest {
    private final TrainingMapper trainingMapper = Mappers.getMapper(TrainingMapper.class);

    private Trainee trainee;
    private Trainer trainer;
    private TrainingType trainingType;

    private TraineeDto traineeDto;
    private TrainerDto trainerDto;
    private TrainingTypeDto trainingTypeDto;
    private AddTrainingRequestDto request;

    @BeforeEach
    void setUp() {
        trainee = new Trainee();
        trainee.setId(1L);
        trainee.setFirstName("John");
        trainee.setLastName("Doe");
        trainee.setUsername("john.doe");
        trainee.setPassword("pass123");
        trainee.setActive(true);
        trainee.setDateOfBirth(LocalDate.of(1990, 1, 1));
        trainee.setAddress("123 Street");

        trainer = new Trainer();
        trainer.setId(2L);
        trainer.setFirstName("Alex");
        trainer.setLastName("Smith");
        trainer.setUsername("alex.smith");
        trainer.setPassword("pass456");
        trainer.setActive(false);
        trainer.setSpecialization(Specialization.BODYBUILDING);

        trainingType = new TrainingType();
        trainingType.setTypeName("CARDIO");

        traineeDto = new TraineeDto();
        traineeDto.setId(1L);
        traineeDto.setFirstName("John");
        traineeDto.setLastName("Doe");
        traineeDto.setUsername("john.doe");
        traineeDto.setPassword("pass123");
        traineeDto.setActive(true);
        traineeDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        traineeDto.setAddress("123 Street");

        trainerDto = new TrainerDto();
        trainerDto.setId(2L);
        trainerDto.setFirstName("Alex");
        trainerDto.setLastName("Smith");
        trainerDto.setUsername("alex.smith");
        trainerDto.setPassword("pass456");
        trainerDto.setActive(false);
        trainerDto.setSpecialization(Specialization.BODYBUILDING);

        trainingTypeDto = new TrainingTypeDto();
        trainingTypeDto.setTypeName("CARDIO");

        request = new AddTrainingRequestDto();
        request.setTraineeUsername("trainee.username");
        request.setTrainerUsername("trainer.username");
        request.setTrainingName("Cardio");
        request.setTrainingDate(LocalDate.of(2025, 5, 10));
        request.setDuration(60);
    }

    @Test
    void toDtoShouldReturnNullWhenTrainingIsNull() {
        assertThat(trainingMapper.toDto(null)).isNull();
    }

    @Test
    void toModelShouldReturnNullWhenDtoIsNull() {
        assertThat(trainingMapper.toModel(null)).isNull();
    }

    @Test
    void fromAddRequestShouldReturnNullWhenRequestIsNull() {
        assertThat(trainingMapper.fromAddRequest(null)).isNull();
    }

    @Test
    void toDtoShouldMapAllFieldsIncludingNestedObjects() {
        Training training = new Training();
        training.setId(10L);
        training.setName("Morning Workout");
        training.setDuration(60);
        training.setTrainingDate(LocalDate.of(2025, 1, 1));
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType);

        TrainingDto dto = trainingMapper.toDto(training);

        assertAll(
                () -> assertThat(dto).isNotNull(),
                () -> assertThat(dto.getId()).isEqualTo(10L),
                () -> assertThat(dto.getName()).isEqualTo("Morning Workout"),
                () -> assertThat(dto.getDuration()).isEqualTo(60),
                () -> assertThat(dto.getTrainingDate()).isEqualTo(LocalDate.of(2025, 1, 1)),
                () -> assertThat(dto.getTrainee()).isNotNull(),
                () -> assertThat(dto.getTrainee().getId()).isEqualTo(1L),
                () -> assertThat(dto.getTrainer()).isNotNull(),
                () -> assertThat(dto.getTrainer().getId()).isEqualTo(2L),
                () -> assertThat(dto.getTrainingType()).isNotNull()
        );
    }

    @Test
    void toModelShouldMapAllFieldsIncludingNestedObjects() {
        TrainingDto dto = new TrainingDto();
        dto.setId(11L);
        dto.setName("Evening Workout");
        dto.setDuration(45);
        dto.setTrainingDate(LocalDate.of(2025, 2, 2));
        dto.setTrainee(traineeDto);
        dto.setTrainer(trainerDto);
        dto.setTrainingType(trainingTypeDto);

        Training training = trainingMapper.toModel(dto);

        assertAll(
                () -> assertThat(training).isNotNull(),
                () -> assertThat(training.getId()).isEqualTo(11L),
                () -> assertThat(training.getName()).isEqualTo("Evening Workout"),
                () -> assertThat(training.getDuration()).isEqualTo(45),
                () -> assertThat(training.getTrainingDate()).isEqualTo(LocalDate.of(2025, 2, 2)),
                () -> assertThat(training.getTrainee()).isNotNull(),
                () -> assertThat(training.getTrainee().getId()).isEqualTo(1L),
                () -> assertThat(training.getTrainer()).isNotNull(),
                () -> assertThat(training.getTrainer().getId()).isEqualTo(2L),
                () -> assertThat(training.getTrainingType()).isNotNull()
        );
    }

    @Test
    void toDtoShouldCoverAllNestedBranches() {
        Training training1 = new Training();
        training1.setId(1L);
        TrainingDto dto1 = trainingMapper.toDto(training1);
        assertAll(
                () -> assertThat(dto1.getTrainee()).isNull(),
                () -> assertThat(dto1.getTrainer()).isNull(),
                () -> assertThat(dto1.getTrainingType()).isNull()
        );

        Trainee t = new Trainee();
        t.setId(10L);

        Trainer tr = new Trainer();
        tr.setId(20L);

        TrainingType type = new TrainingType();

        Training training2 = new Training();
        training2.setTrainee(t);
        training2.setTrainer(tr);
        training2.setTrainingType(type);

        TrainingDto dto2 = trainingMapper.toDto(training2);
        assertAll(
                () -> assertThat(dto2.getTrainee().getId()).isEqualTo(10L),
                () -> assertThat(dto2.getTrainee().getFirstName()).isNull(),
                () -> assertThat(dto2.getTrainer().getId()).isEqualTo(20L),
                () -> assertThat(dto2.getTrainer().getSpecialization()).isNull(),
                () -> assertThat(dto2.getTrainingType().getTypeName()).isNull()
        );

        Trainee fullT = new Trainee();
        fullT.setId(11L);
        fullT.setUsername("john");
        fullT.setFirstName("John");
        fullT.setLastName("Doe");
        fullT.setActive(true);

        Trainer fullTr = new Trainer();
        fullTr.setId(21L);
        fullTr.setUsername("alex");
        fullTr.setFirstName("Alex");
        fullTr.setLastName("Smith");
        fullTr.setActive(false);
        fullTr.setSpecialization(Specialization.BODYBUILDING);

        TrainingType fullType = new TrainingType();
        fullType.setTypeName("CARDIO");

        Training training3 = new Training();
        training3.setTrainee(fullT);
        training3.setTrainer(fullTr);
        training3.setTrainingType(fullType);

        TrainingDto dto3 = trainingMapper.toDto(training3);
        assertAll(
                () -> assertThat(dto3.getTrainee().getFirstName()).isEqualTo("John"),
                () -> assertThat(dto3.getTrainer().getSpecialization()).isEqualTo(Specialization.BODYBUILDING),
                () -> assertThat(dto3.getTrainingType().getTypeName()).isEqualTo("CARDIO")
        );
    }

    @Test
    void toModelShouldCoverAllNestedBranches() {
        TrainingDto dto1 = new TrainingDto();
        dto1.setId(null);
        Training training1 = trainingMapper.toModel(dto1);

        assertAll(
                () -> assertThat(training1.getTrainee()).isNull(),
                () -> assertThat(training1.getTrainer()).isNull(),
                () -> assertThat(training1.getTrainingType()).isNull()
        );

        TraineeDto tDto = new TraineeDto();
        tDto.setId(null);

        TrainerDto trDto = new TrainerDto();
        trDto.setId(null);

        TrainingTypeDto typeDto = new TrainingTypeDto();

        TrainingDto dto2 = new TrainingDto();
        dto2.setTrainee(tDto);
        dto2.setTrainer(trDto);
        dto2.setTrainingType(typeDto);

        Training training2 = trainingMapper.toModel(dto2);
        assertAll(
                () -> assertThat(training2.getTrainee().getId()).isNull(),
                () -> assertThat(training2.getTrainee().getUsername()).isNull(),
                () -> assertThat(training2.getTrainer().getId()).isNull(),
                () -> assertThat(training2.getTrainer().getSpecialization()).isNull(),
                () -> assertThat(training2.getTrainingType().getTypeName()).isNull()
        );

        TraineeDto fullT = new TraineeDto();
        fullT.setId(11L);
        fullT.setUsername("john");
        fullT.setFirstName("John");
        fullT.setLastName("Doe");
        fullT.setActive(true);

        TrainerDto fullTr = new TrainerDto();
        fullTr.setId(21L);
        fullTr.setUsername("alex");
        fullTr.setFirstName("Alex");
        fullTr.setLastName("Smith");
        fullTr.setActive(false);
        fullTr.setSpecialization(Specialization.BODYBUILDING);

        TrainingTypeDto fullType = new TrainingTypeDto();
        fullType.setTypeName("CARDIO");

        TrainingDto dto3 = new TrainingDto();
        dto3.setTrainee(fullT);
        dto3.setTrainer(fullTr);
        dto3.setTrainingType(fullType);

        Training training3 = trainingMapper.toModel(dto3);
        assertAll(
                () -> assertThat(training3.getTrainee().getFirstName()).isEqualTo("John"),
                () -> assertThat(training3.getTrainer().getSpecialization()).isEqualTo(Specialization.BODYBUILDING),
                () -> assertThat(training3.getTrainingType().getTypeName()).isEqualTo("CARDIO")
        );
    }

    @Test
    void fromAddRequestShouldMapAllFieldsWhenTheyArePresent() {
        TrainingDto result = trainingMapper.fromAddRequest(request);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getTrainingDate())
                        .isEqualTo(LocalDate.of(2025, 5, 10)),
                () -> assertThat(result.getDuration()).isEqualTo(60)
        );
    }

    @Test
    void fromAddRequestShouldHandleNullFields() {
        request.setTrainingDate(null);
        request.setDuration(null);

        TrainingDto result = trainingMapper.fromAddRequest(request);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getName()).isNull(),
                () -> assertThat(result.getTrainingDate()).isNull(),
                () -> assertThat(result.getDuration()).isNull()
        );
    }

    @Test
    void allNestedMethodsShouldReturnNullWhenInputIsNull() throws Exception {
        Map<String, Class<?>> methods = Map.of(
                "traineeToTraineeDto", Trainee.class,
                "trainerToTrainerDto", Trainer.class,
                "trainingTypeToTrainingTypeDto", TrainingType.class,
                "traineeDtoToTrainee", TraineeDto.class,
                "trainerDtoToTrainer", TrainerDto.class,
                "trainingTypeDtoToTrainingType", TrainingTypeDto.class
        );

        for (Map.Entry<String, Class<?>> entry : methods.entrySet()) {
            String methodName = entry.getKey();
            Class<?> paramType = entry.getValue();

            Method method = TrainingMapperImpl.class.getDeclaredMethod(methodName, paramType);
            method.setAccessible(true);

            Object result = method.invoke(trainingMapper, (Object) null);
            assertThat(result)
                    .as("Method %s should return null when input is null", methodName)
                    .isNull();
        }
    }
}
