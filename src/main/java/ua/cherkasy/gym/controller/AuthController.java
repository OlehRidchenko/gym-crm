package ua.cherkasy.gym.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.ChangePasswordRequestDto;
import ua.cherkasy.gym.dto.request.TraineeRegistrationRequestDto;
import ua.cherkasy.gym.dto.request.TrainerRegistrationRequestDto;
import ua.cherkasy.gym.dto.response.RegistrationResponseDto;
import ua.cherkasy.gym.exception.AuthenticationException;
import ua.cherkasy.gym.mapper.TraineeMapper;
import ua.cherkasy.gym.mapper.TrainerMapper;
import ua.cherkasy.gym.service.AuthenticationService;
import ua.cherkasy.gym.service.TraineeService;
import ua.cherkasy.gym.service.TrainerService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for authentication and registration")
public class AuthController {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final AuthenticationService authenticationService;

    @PostMapping("/register/trainee")
    @Operation(
            summary = "Register new trainee profile"
    )
    @ApiResponse(responseCode = "201", description = "Trainee successfully registered")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "409", description = "User already exists")
    public ResponseEntity<RegistrationResponseDto> registerTrainee(
            @Valid @RequestBody TraineeRegistrationRequestDto request) {

        TraineeDto traineeDto = traineeMapper.fromRegistrationRequest(request);
        TraineeDto created = traineeService.create(traineeDto);

        RegistrationResponseDto response =
                traineeMapper.toRegistrationResponse(created);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/register/trainer")
    @Operation(
            summary = "Register new trainer profile."
    )
    @ApiResponse(responseCode = "201", description = "Trainer successfully registered")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "404", description = "Training type not found")
    @ApiResponse(responseCode = "409", description = "User already exists")
    public ResponseEntity<RegistrationResponseDto> registerTrainer(
            @Valid @RequestBody TrainerRegistrationRequestDto request) {

        TrainerDto dto = trainerMapper.fromRegistrationRequest(request);
        TrainerDto created = trainerService.create(dto);

        RegistrationResponseDto response =
                trainerMapper.toRegistrationResponse(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/login")
    @Operation(
            summary = "Login user with username and password."
    )
    @ApiResponse(responseCode = "200", description = "Authentication successful")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public ResponseEntity<Void> login(
            @RequestParam("username") String username,
            @RequestParam("password") String password) {

        boolean isAuth = authenticationService.authenticate(username, password);

        if (!isAuth) {
            throw new AuthenticationException("Invalid credentials");
        }

        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    @Operation(
            summary = "Changes user password after validating old password."
    )
    @ApiResponse(responseCode = "200", description = "Password changed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "401", description = "Invalid old password")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequestDto request) {

        authenticationService.changePassword(request.getUsername(), request.getOldPassword(), request.getNewPassword());

        return ResponseEntity.ok().build();
    }
}
