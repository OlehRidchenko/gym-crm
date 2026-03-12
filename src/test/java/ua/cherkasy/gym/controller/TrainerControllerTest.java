package ua.cherkasy.gym.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.UpdateTrainerRequestDto;
import ua.cherkasy.gym.mapper.TrainerMapper;
import ua.cherkasy.gym.service.TrainerService;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainerMapper trainerMapper;

    @InjectMocks
    private TrainerController trainerController;

    private TrainerDto trainerDto;

    @BeforeEach
    void setUp() {
        trainerDto = new TrainerDto();
    }

    @Test
    void getProfileShouldReturnTrainerWhenUsernameIsValid() {
        when(trainerService.getByUsername("john"))
                .thenReturn(trainerDto);

        ResponseEntity<TrainerDto> response =
                trainerController.getProfile("john");

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(trainerDto, response.getBody())
        );

        verify(trainerService).getByUsername("john");
    }

    @Test
    void getProfileShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        when(trainerService.getByUsername("john"))
                .thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class,
                () -> trainerController.getProfile("john"));

        verify(trainerService).getByUsername("john");
    }

    @Test
    void updateProfileShouldReturnUpdatedTrainerWhenRequestIsValid() {
        UpdateTrainerRequestDto request = new UpdateTrainerRequestDto();

        when(trainerService.getByUsername("username"))
                .thenReturn(trainerDto);
        when(trainerService.update(trainerDto))
                .thenReturn(trainerDto);

        ResponseEntity<TrainerDto> response =
                trainerController.updateProfile("username", request);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertEquals(trainerDto, response.getBody())
        );

        verify(trainerService).getByUsername("username");
        verify(trainerMapper).fromUpdateRequest(request, trainerDto);
        verify(trainerService).update(trainerDto);
    }

    @Test
    void updateProfileShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        UpdateTrainerRequestDto request = new UpdateTrainerRequestDto();

        when(trainerService.getByUsername("username"))
                .thenReturn(trainerDto);
        when(trainerService.update(trainerDto))
                .thenThrow(new IllegalArgumentException());

        assertThrows(
                IllegalArgumentException.class,
                () -> trainerController.updateProfile("username", request)
        );

        verify(trainerService).getByUsername("username");
        verify(trainerMapper).fromUpdateRequest(request, trainerDto);
        verify(trainerService).update(trainerDto);
    }

    @Test
    void changeActivationShouldReturnOkWhenUsernameIsValid() {
        ResponseEntity<Void> response =
                trainerController.changeActivation("john");

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value()),
                () -> assertNull(response.getBody())
        );

        verify(trainerService).changeActivationStatus("john");
    }

    @Test
    void changeActivationShouldThrowIllegalArgumentExceptionWhenServiceFails() {
        doThrow(new IllegalArgumentException())
                .when(trainerService)
                .changeActivationStatus("john");

        assertThrows(IllegalArgumentException.class,
                () -> trainerController.changeActivation("john"));

        verify(trainerService).changeActivationStatus("john");
    }
}
