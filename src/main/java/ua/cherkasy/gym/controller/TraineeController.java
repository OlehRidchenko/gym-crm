package ua.cherkasy.gym.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.UpdateTraineeRequestDto;
import ua.cherkasy.gym.dto.request.UpdateTrainersListRequestDto;
import ua.cherkasy.gym.mapper.TraineeMapper;
import ua.cherkasy.gym.service.TraineeService;
import ua.cherkasy.gym.service.TrainerService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trainees")
public class TraineeController {
    private static final String USERNAME_PARAM = "username";

    private final TraineeService traineeService;
    private final TraineeMapper traineeMapper;
    private final TrainerService trainerService;

    @GetMapping("/{username}")
    @Operation(summary = "Get trainee profile")
    @ApiResponse(responseCode = "200", description = "Profile retrieved successfully")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<TraineeDto> getProfile(@PathVariable(USERNAME_PARAM) String username) {
        TraineeDto dto = traineeService.getByUsername(username);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainee profile")
    @ApiResponse(responseCode = "200", description = "Profile updated successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<TraineeDto> updateProfile(
            @PathVariable(USERNAME_PARAM) String username,
            @Valid @RequestBody UpdateTraineeRequestDto request) {
        TraineeDto existing = traineeService.getByUsername(username);
        traineeMapper.fromUpdateRequest(request, existing);
        TraineeDto updated = traineeService.update(existing);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete trainee profile")
    @ApiResponse(responseCode = "200", description = "Trainee deleted successfully")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<Void> deleteProfile(@PathVariable(USERNAME_PARAM) String username) {
        traineeService.deleteByUsername(username);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{username}/activation")
    @Operation(summary = "Activate or deactivate trainee")
    @ApiResponse(responseCode = "200", description = "Activation status updated")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<Void> changeActivation(@PathVariable(USERNAME_PARAM) String username) {
        traineeService.changeActivationStatus(username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainers/not-assigned")
    @Operation(summary = "Get active trainers not assigned to trainee")
    @ApiResponse(responseCode = "200", description = "Trainers retrieved")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<List<TrainerDto>> getNotAssignedActiveTrainers(
            @PathVariable(USERNAME_PARAM) String username) {
        List<TrainerDto> trainers =
                trainerService.getNotAssignedTrainers(username);

        return ResponseEntity.ok(trainers);
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update trainee trainer list")
    @ApiResponse(responseCode = "200", description = "Trainer list updated")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
    public ResponseEntity<TraineeDto> updateTrainerList(
            @PathVariable(USERNAME_PARAM) String username,
            @Valid @RequestBody UpdateTrainersListRequestDto request) {
        TraineeDto updated =
                traineeService.updateTrainers(username, request.getTrainerIds());

        return ResponseEntity.ok(updated);
    }
}
