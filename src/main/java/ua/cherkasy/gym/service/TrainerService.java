package ua.cherkasy.gym.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.entity.Trainer;

import java.util.List;

/**
 * Service contract for Trainer operations.
 * Defines business logic for managing trainer profiles in the Gym CRM system.
 */
public interface TrainerService {
    /**
     * Retrieves a trainer by its unique identifier.
     *
     * @param id unique identifier of the trainer
     * @return {@link TrainerDto} with unique id
     * @throws IllegalArgumentException if id is null or no {@link Trainer} with provided id
     */
    TrainerDto getById(Long id);

    /**
     * Retrieves a trainer by its unique username.
     *
     * @param username unique username of the trainer
     * @return {@link TrainerDto} with unique username
     * @throws IllegalArgumentException if username is null or no {@link Trainer} with provided username
     */
    TrainerDto getByUsername(String username);

    /**
     * Retrieves all trainers registered in the system.
     *
     * @param pageable instance for pagination information
     * @return page with TrainerDto
     */
    Page<TrainerDto> getAll(Pageable pageable);

    /**
     * Creates a new trainer profile.
     *
     * @param trainer trainer to create
     * @return created trainer with assigned identifier and generated credentials
     * @throws IllegalArgumentException if trainer is null
     */
    TrainerDto create(TrainerDto trainer);

    /**
     * Updates an existing trainer profile.
     *
     * @param trainer trainer with updated data
     * @return updated trainer
     * @throws IllegalArgumentException if trainer is null
     */
    TrainerDto update(TrainerDto trainer);

    /**
     * Changes the password of a trainer.
     *
     * @param trainerDto  entity dto which password is changing
     * @param newPassword new password to be set
     * @throws IllegalArgumentException if any argument is null or invalid
     */
    void changePassword(TrainerDto trainerDto, String newPassword);

    /**
     * Changes the active status of a trainer.
     *
     * @param username unique username of the trainer
     * @throws IllegalArgumentException if username is null or blank
     */
    void changeActivationStatus(String username);

    /**
     * Retrieves trainers that are not assigned to the specified trainee.
     * Typically used when assigning new trainers to a trainee.
     *
     * @param traineeUsername unique username of the trainee
     * @return list of trainers not currently assigned to the trainee or empty list
     * @throws IllegalArgumentException if traineeUsername is null or blank
     */
    List<TrainerDto> getNotAssignedTrainers(String traineeUsername);
}
