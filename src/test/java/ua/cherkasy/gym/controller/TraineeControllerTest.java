package ua.cherkasy.gym.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.UpdateTraineeRequestDto;
import ua.cherkasy.gym.dto.request.UpdateTrainersListRequestDto;
import ua.cherkasy.gym.mapper.TraineeMapper;
import ua.cherkasy.gym.service.TraineeService;
import ua.cherkasy.gym.service.TrainerService;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TraineeMapper traineeMapper;

    @Mock
    private TrainerService trainerService;

    @InjectMocks
    private TraineeController traineeController;

    private TraineeDto traineeDto;
    private TrainerDto trainerDto;

    @BeforeEach
    void setUp() {
        traineeDto = new TraineeDto();
        trainerDto = new TrainerDto();
    }

    @Test
    void getProfileShouldReturnTraineeWhenUsernameIsValid() {
        when(traineeService.getByUsername("john"))
                .thenReturn(traineeDto);

        ResponseEntity<TraineeDto> response =
                traineeController.getProfile("john");
        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(traineeDto, response.getBody())
        );
        verify(traineeService).getByUsername("john");
    }

    @Test
    void getProfileShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        when(traineeService.getByUsername("john"))
                .thenThrow(new IllegalArgumentException("Not found"));

        assertThrows(IllegalArgumentException.class,
                () -> traineeController.getProfile("john"));

        verify(traineeService).getByUsername("john");
    }

    @Test
    void updateProfileShouldReturnUpdatedTraineeWhenRequestIsValid() {
        UpdateTraineeRequestDto request = new UpdateTraineeRequestDto();

        when(traineeService.getByUsername("text"))
                .thenReturn(traineeDto);
        when(traineeService.update(traineeDto))
                .thenReturn(traineeDto);

        ResponseEntity<TraineeDto> response =
                traineeController.updateProfile("text", request);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(traineeDto, response.getBody())
        );

        verify(traineeService).getByUsername("text");
        verify(traineeMapper).fromUpdateRequest(request, traineeDto);
        verify(traineeService).update(traineeDto);
    }

    @Test
    void updateProfileShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        UpdateTraineeRequestDto request = new UpdateTraineeRequestDto();

        when(traineeService.getByUsername("text"))
                .thenReturn(traineeDto);
        when(traineeService.update(traineeDto))
                .thenThrow(new IllegalArgumentException());

        assertThrows(
                IllegalArgumentException.class,
                () -> traineeController.updateProfile("text", request)
        );

        verify(traineeService).getByUsername("text");
        verify(traineeMapper).fromUpdateRequest(request, traineeDto);
        verify(traineeService).update(traineeDto);
    }


    @Test
    void deleteProfileShouldReturnOkWhenUsernameIsValid() {
        ResponseEntity<Void> response =
                traineeController.deleteProfile("john");
        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertNull(response.getBody())
        );

        verify(traineeService).deleteByUsername("john");
    }

    @Test
    void deleteProfileShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        doThrow(new IllegalArgumentException())
                .when(traineeService).deleteByUsername("john");

        assertThrows(IllegalArgumentException.class,
                () -> traineeController.deleteProfile("john"));
    }


    @Test
    void changeActivationShouldReturnOkWhenUsernameIsValid() {
        ResponseEntity<Void> response =
                traineeController.changeActivation("john");
        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertNull(response.getBody())
        );

        verify(traineeService).changeActivationStatus("john");
    }

    @Test
    void changeActivationShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        doThrow(new IllegalArgumentException())
                .when(traineeService).changeActivationStatus("john");

        assertThrows(IllegalArgumentException.class,
                () -> traineeController.changeActivation("john"));
    }


    @Test
    void getNotAssignedActiveTrainersShouldReturnListWhenTrainersExist() {
        List<TrainerDto> trainers = List.of(trainerDto);

        when(trainerService.getNotAssignedTrainers("john"))
                .thenReturn(trainers);

        ResponseEntity<List<TrainerDto>> response =
                traineeController.getNotAssignedActiveTrainers("john");
        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(trainers, response.getBody())
        );

        verify(trainerService).getNotAssignedTrainers("john");
    }

    @Test
    void getNotAssignedActiveTrainersShouldReturnEmptyListWhenNoTrainers() {
        when(trainerService.getNotAssignedTrainers("john"))
                .thenReturn(List.of());

        ResponseEntity<List<TrainerDto>> response =
                traineeController.getNotAssignedActiveTrainers("john");

        assertTrue(response.getBody().isEmpty());
    }


    @Test
    void updateTrainerListShouldReturnUpdatedTraineeWhenRequestIsValid() {
        UpdateTrainersListRequestDto request =
                new UpdateTrainersListRequestDto();
        request.setTrainerIds(Set.of(1L, 2L));

        when(traineeService.updateTrainers("john", request.getTrainerIds()))
                .thenReturn(traineeDto);

        ResponseEntity<TraineeDto> response =
                traineeController.updateTrainerList("john", request);
        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(traineeDto, response.getBody())
        );

        verify(traineeService)
                .updateTrainers("john", request.getTrainerIds());
    }

    @Test
    void updateTrainerListShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        UpdateTrainersListRequestDto request =
                new UpdateTrainersListRequestDto();
        request.setTrainerIds(Set.of(1L));

        when(traineeService.updateTrainers("john", request.getTrainerIds()))
                .thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class,
                () -> traineeController.updateTrainerList("john", request));
    }
}
