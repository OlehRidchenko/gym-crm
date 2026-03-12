package ua.cherkasy.gym.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.dto.request.AddTrainingRequestDto;
import ua.cherkasy.gym.mapper.TrainingMapper;
import ua.cherkasy.gym.service.TrainingService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainingMapper trainingMapper;

    @InjectMocks
    private TrainingController trainingController;

    private TrainingDto trainingDto;
    private TrainingTypeDto trainingTypeDto;

    @BeforeEach
    void setUp() {
        trainingDto = new TrainingDto();
        trainingTypeDto = new TrainingTypeDto();
    }

    @Test
    void addTrainingShouldReturnOkWhenRequestIsValid() {
        AddTrainingRequestDto request = new AddTrainingRequestDto();

        when(trainingMapper.fromAddRequest(request)).thenReturn(trainingDto);

        ResponseEntity<Void> response = trainingController.addTraining(request);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertNull(response.getBody())
        );

        verify(trainingMapper).fromAddRequest(request);
        verify(trainingService).create(trainingDto);
    }

    @Test
    void addTrainingShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        AddTrainingRequestDto request = new AddTrainingRequestDto();
        when(trainingMapper.fromAddRequest(request)).thenReturn(trainingDto);
        doThrow(new IllegalArgumentException()).when(trainingService).create(trainingDto);

        assertThrows(IllegalArgumentException.class, () -> trainingController.addTraining(request));
    }

    @Test
    void getTraineeTrainingsShouldReturnListWhenFiltersApplied() {
        List<TrainingDto> trainings = List.of(trainingDto);
        LocalDate from = LocalDate.now().minusDays(7);
        LocalDate to = LocalDate.now();

        when(trainingService.getTraineeTrainings("john", from, to, "trainer1", 1L))
                .thenReturn(trainings);
        ResponseEntity<List<TrainingDto>> response =
                trainingController.getTraineeTrainings("john", from, to, "trainer1", 1L);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(trainings, response.getBody())
        );

        verify(trainingService).getTraineeTrainings("john", from, to, "trainer1", 1L);
    }

    @Test
    void getTraineeTrainingsShouldReturnEmptyListWhenNoTrainings() {
        when(trainingService.getTraineeTrainings("john", null, null, null, null))
                .thenReturn(List.of());
        ResponseEntity<List<TrainingDto>> response =
                trainingController.getTraineeTrainings("john", null, null, null, null);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertTrue(response.getBody().isEmpty())
        );
    }

    @Test
    void getTrainerTrainingsShouldReturnListWhenFiltersApplied() {
        List<TrainingDto> trainings = List.of(trainingDto);
        LocalDate from = LocalDate.now().minusDays(7);
        LocalDate to = LocalDate.now();

        when(trainingService.getTrainerTrainings("alice", from, to, "trainee1"))
                .thenReturn(trainings);
        ResponseEntity<List<TrainingDto>> response =
                trainingController.getTrainerTrainings("alice", from, to, "trainee1");

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(trainings, response.getBody())
        );

        verify(trainingService).getTrainerTrainings("alice", from, to, "trainee1");
    }

    @Test
    void getTrainerTrainingsShouldReturnEmptyListWhenNoTrainings() {
        when(trainingService.getTrainerTrainings("alice", null, null, null))
                .thenReturn(List.of());
        ResponseEntity<List<TrainingDto>> response =
                trainingController.getTrainerTrainings("alice", null, null, null);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertTrue(response.getBody().isEmpty())
        );
    }

    @Test
    void getAllTrainingTypesShouldReturnListWhenTypesExist() {
        List<TrainingTypeDto> types = List.of(trainingTypeDto);

        when(trainingService.getAllTrainingType()).thenReturn(types);
        ResponseEntity<List<TrainingTypeDto>> response = trainingController.getAllTrainingTypes();

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(types, response.getBody())
        );

        verify(trainingService).getAllTrainingType();
    }

    @Test
    void getAllTrainingTypesShouldReturnEmptyListWhenNoTypes() {
        when(trainingService.getAllTrainingType()).thenReturn(List.of());
        ResponseEntity<List<TrainingTypeDto>> response = trainingController.getAllTrainingTypes();

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertTrue(response.getBody().isEmpty())
        );

        verify(trainingService).getAllTrainingType();
    }

    @Test
    void getAllTrainingTypesShouldThrowExceptionWhenServiceFails() {
        when(trainingService.getAllTrainingType()).thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class,
                () -> trainingController.getAllTrainingTypes());

        verify(trainingService).getAllTrainingType();
    }
}
