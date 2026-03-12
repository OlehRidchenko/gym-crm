package ua.cherkasy.gym.service.impl;

import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.cherkasy.gym.dao.TrainingDao;
import ua.cherkasy.gym.dao.TrainingTypeDao;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.entity.Training;
import ua.cherkasy.gym.entity.TrainingType;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.mapper.TrainingMapper;
import ua.cherkasy.gym.mapper.TrainingTypeMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingDao trainingDao;

    @Mock
    private TrainingMapper trainingMapper;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    private Training training;
    private TrainingDto trainingDto;
    private TrainingDto mappedDto;

    @Mock
    private TrainingTypeDao trainingTypeDao;
    @Mock
    private TrainingTypeMapper trainingTypeMapper;

    private TrainingType trainingType;
    private TrainingTypeDto trainingTypeDto;

    @BeforeEach
    void setUp() {
        training = new Training();
        training.setId(10L);

        trainingDto = new TrainingDto();
        trainingDto.setTrainee(new TraineeDto());
        trainingDto.setTrainer(new TrainerDto());
        trainingDto.setTrainingType(new TrainingTypeDto());

        mappedDto = new TrainingDto();

        trainingType = new TrainingType();
        trainingType.setId(1L);
        trainingType.setTypeName("FITNESS");

        trainingTypeDto = new TrainingTypeDto();
    }

    @Test
    void getTrainingByIdShouldReturnTrainingDtoWhenByIdExists() {
        when(trainingDao.findById(10L)).thenReturn(java.util.Optional.of(training));
        when(trainingMapper.toDto(training)).thenReturn(mappedDto);

        TrainingDto result = trainingService.getTrainingById(10L);

        assertThat(result).isSameAs(mappedDto);

        verify(trainingDao).findById(10L);
        verify(trainingMapper).toDto(training);
    }

    @Test
    void getTrainingByIdShouldThrowEntityNotFoundExceptionWhenByIdDoesNotExist() {
        when(trainingDao.findById(10L)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> trainingService.getTrainingById(10L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Training not found with ID: 10");
    }

    @Test
    void getAllTrainingTrainingShouldReturnAllTrainingDtoWhenExists() {
        when(trainingDao.findAll()).thenReturn(List.of(training));
        when(trainingMapper.toDto(training)).thenReturn(mappedDto);

        List<TrainingDto> result = trainingService.getAllTraining();

        assertAll(
                () -> assertThat(result).hasSize(1),
                () -> assertThat(result.get(0)).isSameAs(mappedDto)
        );

        verify(trainingDao).findAll();
        verify(trainingMapper).toDto(training);
    }

    @Test
    void getAllTrainingShouldReturnEmptyListWhenNoTrainingsExist() {
        when(trainingDao.findAll()).thenReturn(List.of());

        List<TrainingDto> result = trainingService.getAllTraining();

        assertThat(result).isEmpty();

        verify(trainingDao).findAll();
        verifyNoInteractions(trainingMapper);
    }

    @Test
    void createShouldReturnTrainingDtoWhenTrainingIsValid() {
        when(trainingMapper.toModel(trainingDto)).thenReturn(training);
        when(trainingDao.save(training)).thenReturn(77L);
        when(trainingMapper.toDto(training)).thenReturn(mappedDto);

        TrainingDto result = trainingService.create(trainingDto);

        assertAll(
                () -> assertThat(training.getId()).isEqualTo(77L),
                () -> assertThat(result).isSameAs(mappedDto)
        );

        verify(trainingDao).save(training);
        verify(trainingMapper).toModel(trainingDto);
        verify(trainingMapper).toDto(training);
    }

    @Test
    void createShouldThrowIllegalArgumentExceptionWhenTrainingDtoIsNull() {
        assertThatThrownBy(() -> trainingService.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Training must not be null");
    }

    @Test
    void createShouldThrowIllegalArgumentExceptionWhenTraineeIsNull() {
        trainingDto.setTrainee(null);

        assertThatThrownBy(() -> trainingService.create(trainingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee must not be null");
    }

    @Test
    void createShouldThrowIllegalArgumentExceptionWhenTrainerIsNull() {
        trainingDto.setTrainer(null);

        assertThatThrownBy(() -> trainingService.create(trainingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer must not be null");
    }

    @Test
    void createShouldThrowIllegalArgumentExceptionWhenTrainingTypeIsNull() {
        trainingDto.setTrainingType(null);

        assertThatThrownBy(() -> trainingService.create(trainingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Training type must not be null");
    }

    @Test
    void getTraineeTrainingsShouldReturnTrainingDtoWhenCriteriaIsValid() {
        when(trainingDao.findTrainingByTraineeUsernameAndCriteria(
                eq("john"),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(List.of(training));

        when(trainingMapper.toDto(training)).thenReturn(mappedDto);

        List<TrainingDto> result =
                trainingService.getTraineeTrainings(
                        "john",
                        LocalDate.now().minusDays(1),
                        LocalDate.now(),
                        "alex",
                        5L
                );

        assertAll(
                () -> assertThat(result).hasSize(1),
                () -> assertThat(result.get(0)).isSameAs(mappedDto)
        );
    }

    @Test
    void getTraineeTrainingsShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        assertThatThrownBy(() ->
                trainingService.getTraineeTrainings(null, null, null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee username is required");
    }

    @Test
    void getTraineeTrainingsShouldThrowIllegalArgumentExceptionWhenUsernameIsBlank() {
        assertThatThrownBy(() ->
                trainingService.getTraineeTrainings("   ", null, null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee username is required");
    }

    @Test
    void getTrainerTrainingsShouldReturnTrainingDtosWhenCriteriaIsValid() {
        when(trainingDao.findTrainingByTrainerUsernameAndCriteria(
                eq("alex"),
                any(),
                any(),
                any()
        )).thenReturn(List.of(training));

        when(trainingMapper.toDto(training)).thenReturn(mappedDto);

        List<TrainingDto> result =
                trainingService.getTrainerTrainings(
                        "alex",
                        LocalDate.now().minusDays(1),
                        LocalDate.now(),
                        "john"
                );

        assertAll(
                () -> assertThat(result).hasSize(1),
                () -> assertThat(result.get(0)).isSameAs(mappedDto)
        );
    }

    @Test
    void getTrainerTrainingsShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        assertThatThrownBy(() ->
                trainingService.getTrainerTrainings(null, null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer username is required");
    }

    @Test
    void getTrainerTrainingsShouldThrowIllegalArgumentExceptionWhenUsernameIsBlank() {
        assertThatThrownBy(() ->
                trainingService.getTrainerTrainings("   ", null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer username is required");
    }

    @Test
    void getTrainingTypeByIdShouldReturnDtoWhenExists() {
        when(trainingTypeDao.findById(1L)).thenReturn(Optional.of(trainingType));
        when(trainingTypeMapper.toDto(trainingType)).thenReturn(trainingTypeDto);

        TrainingTypeDto result = trainingService.getTrainingTypeById(1L);

        assertThat(result).isEqualTo(trainingTypeDto);
        verify(trainingTypeDao).findById(1L);
        verify(trainingTypeMapper).toDto(trainingType);
    }

    @Test
    void getTrainingTypeByIdShouldThrowIllegalArgumentExceptionWhenIdIsNull() {
        assertThatThrownBy(() -> trainingService.getTrainingTypeById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ID must not be null");

        verifyNoInteractions(trainingTypeDao, trainingTypeMapper);
    }

    @Test
    void getTrainingTypeByIdShouldThrowEntityNotFoundExceptionWhenNotFound() {
        when(trainingTypeDao.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.getTrainingTypeById(2L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Not found TrainingType with ID: 2");

        verify(trainingTypeDao).findById(2L);
        verifyNoInteractions(trainingTypeMapper);
    }

    @Test
    void getByTypeShouldReturnDtoWhenExists() {
        when(trainingTypeDao.findByType("Cardio")).thenReturn(Optional.of(trainingType));
        when(trainingTypeMapper.toDto(trainingType)).thenReturn(trainingTypeDto);

        TrainingTypeDto result = trainingService.getByType("Cardio");

        assertThat(result).isEqualTo(trainingTypeDto);
        verify(trainingTypeDao).findByType("Cardio");
        verify(trainingTypeMapper).toDto(trainingType);
    }

    @Test
    void getByTypeShouldThrowIllegalArgumentExceptionWhenTypeNameIsNull() {
        assertThatThrownBy(() -> trainingService.getByType(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Type name must not be null");

        verifyNoInteractions(trainingTypeDao, trainingTypeMapper);
    }

    @Test
    void getByTypeShouldThrowEntityNotFoundExceptionWhenNotFound() {
        when(trainingTypeDao.findByType("Strength")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.getByType("Strength"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Not found TrainingType with type: Strength");

        verify(trainingTypeDao).findByType("Strength");
        verifyNoInteractions(trainingTypeMapper);
    }

    @Test
    void getAllTrainingTypeShouldReturnAllTrainingTypeDtoWhenExists() {
        when(trainingTypeDao.findAll()).thenReturn(List.of(trainingType));
        when(trainingTypeMapper.toDto(trainingType)).thenReturn(trainingTypeDto);

        List<TrainingTypeDto> result = trainingService.getAllTrainingType();

        assertAll(
                () -> assertThat(result).hasSize(1),
                () -> assertThat(result.get(0)).isSameAs(trainingTypeDto)
        );

        MatcherAssert.assertThat(result, hasSize(1));

        verify(trainingTypeDao).findAll();
        verify(trainingTypeMapper).toDto(trainingType);
    }

    @Test
    void getAllTrainingTypeShouldReturnEmptyListWhenNoTrainingTypesExist() {
        when(trainingTypeDao.findAll()).thenReturn(List.of());

        List<TrainingTypeDto> result = trainingService.getAllTrainingType();

        assertThat(result).isEmpty();

        verify(trainingTypeDao).findAll();
        verifyNoInteractions(trainingTypeMapper);
    }
}
