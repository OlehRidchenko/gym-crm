package ua.cherkasy.gym.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.dto.request.UpdateTrainerRequestDto;
import ua.cherkasy.gym.mapper.TrainerMapper;
import ua.cherkasy.gym.service.TrainerService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trainers")
@Tag(name = "Trainer", description = "Endpoints for trainer profile management")
public class TrainerController {
    private static final String USERNAME_PARAM = "username";

    private final TrainerService trainerService;
    private final TrainerMapper trainerMapper;

    @GetMapping("/{username}")
    @Operation(summary = "Get trainer profile")
    @ApiResponse(responseCode = "200", description = "Profile retrieved successfully")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public ResponseEntity<TrainerDto> getProfile(@PathVariable(USERNAME_PARAM) String username) {
        TrainerDto dto = trainerService.getByUsername(username);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainer profile")
    @ApiResponse(responseCode = "200", description = "Profile updated successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public ResponseEntity<TrainerDto> updateProfile(
            @PathVariable(USERNAME_PARAM) String username,
            @Valid @RequestBody UpdateTrainerRequestDto request) {
        TrainerDto existing = trainerService.getByUsername(username);
        trainerMapper.fromUpdateRequest(request, existing);
        TrainerDto updated = trainerService.update(existing);

        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{username}/activation")
    @Operation(summary = "Activate or deactivate trainer")
    @ApiResponse(responseCode = "200", description = "Activation status updated")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public ResponseEntity<Void> changeActivation(
            @PathVariable(USERNAME_PARAM) String username) {

        trainerService.changeActivationStatus(username);
        return ResponseEntity.ok().build();
    }
}
