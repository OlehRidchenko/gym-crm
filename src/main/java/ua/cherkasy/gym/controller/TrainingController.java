package ua.cherkasy.gym.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.dto.request.AddTrainingRequestDto;
import ua.cherkasy.gym.mapper.TrainingMapper;
import ua.cherkasy.gym.service.TrainingService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trainings")
@Tag(name = "Training", description = "Endpoints for training management")
public class TrainingController {
    private static final String USERNAME_PARAM = "username";

    private final TrainingService trainingService;
    private final TrainingMapper trainingMapper;

    @PostMapping
    @Operation(summary = "Add new training")
    @ApiResponse(responseCode = "200", description = "Training added successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainer or trainee not found")
    public ResponseEntity<Void> addTraining(
            @Valid @RequestBody AddTrainingRequestDto request) {
        TrainingDto dto = trainingMapper.fromAddRequest(request);

        trainingService.create(dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/trainee/{username}")
    @Operation(summary = "Get trainee trainings list")
    @ApiResponse(responseCode = "200", description = "Trainings retrieved")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public ResponseEntity<List<TrainingDto>> getTraineeTrainings(
            @PathVariable(USERNAME_PARAM) String username,
            @RequestParam(name = "periodFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(name = "periodTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(name = "trainerName", required = false) String trainerName,
            @RequestParam(name = "trainingTypeId", required = false) Long trainingTypeId) {
        List<TrainingDto> trainings =
                trainingService.getTraineeTrainings(username, periodFrom, periodTo, trainerName, trainingTypeId);

        return ResponseEntity.ok(trainings);
    }

    @GetMapping("/trainer/{username}")
    @Operation(summary = "Get trainer trainings list")
    @ApiResponse(responseCode = "200", description = "Trainings retrieved")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public ResponseEntity<List<TrainingDto>> getTrainerTrainings(
            @PathVariable(USERNAME_PARAM) String username,
            @RequestParam(name = "periodFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(name = "periodTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(name = "traineeName", required = false) String traineeName) {

        List<TrainingDto> trainings =
                trainingService.getTrainerTrainings(username, periodFrom, periodTo, traineeName);

        return ResponseEntity.ok(trainings);
    }

    @GetMapping
    @Operation(summary = "Get all training types")
    @ApiResponse(responseCode = "200", description = "Training types retrieved")
    public ResponseEntity<List<TrainingTypeDto>> getAllTrainingTypes() {

        List<TrainingTypeDto> types = trainingService.getAllTrainingType();
        return ResponseEntity.ok(types);
    }
}
