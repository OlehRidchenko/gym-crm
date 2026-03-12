package ua.cherkasy.gym.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.ChangePasswordRequestDto;
import ua.cherkasy.gym.dto.request.TraineeRegistrationRequestDto;
import ua.cherkasy.gym.dto.request.TrainerRegistrationRequestDto;
import ua.cherkasy.gym.dto.response.RegistrationResponseDto;
import ua.cherkasy.gym.mapper.TraineeMapper;
import ua.cherkasy.gym.mapper.TrainerMapper;
import ua.cherkasy.gym.service.AuthenticationService;
import ua.cherkasy.gym.service.TraineeService;
import ua.cherkasy.gym.service.TrainerService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    private TraineeService traineeService;
    private TrainerService trainerService;
    private TraineeMapper traineeMapper;
    private TrainerMapper trainerMapper;
    private AuthenticationService authenticationService;

    private ObjectMapper objectMapper;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        traineeService = Mockito.mock(TraineeService.class);
        trainerService = Mockito.mock(TrainerService.class);
        traineeMapper = Mockito.mock(TraineeMapper.class);
        trainerMapper = Mockito.mock(TrainerMapper.class);
        authenticationService = Mockito.mock(AuthenticationService.class);

         controller = new AuthController(
                traineeService,
                trainerService,
                traineeMapper,
                trainerMapper,
                authenticationService
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandlerTest())
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void registerTraineeShouldReturn201IfRequestIsValid() throws Exception {
        TraineeRegistrationRequestDto request = new TraineeRegistrationRequestDto();
        request.setFirstName("John");
        request.setLastName("Doe");

        TraineeDto mapped = new TraineeDto();
        TraineeDto created = new TraineeDto();
        created.setUsername("john_doe");
        created.setPassword("ValidPass123");

        RegistrationResponseDto response = new RegistrationResponseDto();
        response.setUsername("john_doe");
        response.setPassword("ValidPass123");

        when(traineeMapper.fromRegistrationRequest(any()))
                .thenReturn(mapped);

        when(traineeService.create(mapped))
                .thenReturn(created);

        when(traineeMapper.toRegistrationResponse(created))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }


    @Test
    void registerTrainerShouldReturn400IfRequestIsInvalid() throws Exception {
        TrainerRegistrationRequestDto request = new TrainerRegistrationRequestDto();

        mockMvc.perform(post("/api/v1/auth/register/trainer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void loginShouldReturn200IfAuthenticated() throws Exception {
        when(authenticationService.authenticate("valid_user", "ValidPass123"))
                .thenReturn(true);

        mockMvc.perform(get("/api/v1/auth/login")
                        .param("username", "valid_user")
                        .param("password", "ValidPass123"))
                .andExpect(status().isOk());
    }

    @Test
    void changePasswordShouldDoUpdatePasswordIfRequestIsValid() throws Exception {
        ChangePasswordRequestDto request = new ChangePasswordRequestDto();
        request.setUsername("valid_user");
        request.setOldPassword("OldPass1!X");
        request.setNewPassword("NewPass2!Y");

        mockMvc.perform(put("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authenticationService)
                .changePassword("valid_user", "OldPass1!X", "NewPass2!Y");
    }
}
