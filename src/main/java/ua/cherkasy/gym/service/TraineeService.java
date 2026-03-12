package ua.cherkasy.gym.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.entity.Trainee;

import java.util.Set;

/**
 * Service contract for Trainee operations.
 * Defines business logic for managing trainee profiles in the Gym CRM system.
 */
public interface TraineeService {
    /**
     * Retrieves a trainee by its unique identifier.
     *
     * @param id unique identifier of the trainee
     * @return {@link TraineeDto} with unique id
     * @throws IllegalArgumentException if id is null or no {@link Trainee} with provided id
     */
    TraineeDto getById(Long id);

    /**
     * Retrieves a trainee by its unique username.
     *
     * @param username unique username of the trainee
     * @return {@link TraineeDto} with unique username
     * @throws IllegalArgumentException if username is null or no {@link Trainee} with provided username
     */
    TraineeDto getByUsername(String username);

    /**
     * Retrieves all trainees registered in the system.
     *
     * @param pageable instance for pagination information
     * @return page with TraineeDto
     */
    Page<TraineeDto> getAll(Pageable pageable);

    /**
     * Creates a new trainee profile.
     *
     * @param traineeDto trainee to create
     * @return created trainee with assigned identifier and generated credentials
     * @throws IllegalArgumentException if trainee is null
     */
    TraineeDto create(TraineeDto traineeDto);

    /**
     * Updates an existing trainee profile.
     * Only an already persisted trainee can be updated.
     *
     * @param traineeDto trainee with updated data
     * @return updated trainee
     * @throws IllegalArgumentException if trainee is null
     */
    TraineeDto update(TraineeDto traineeDto);

    /**
     * Deletes a trainee by its unique identifier.
     *
     * @param id unique identifier of the trainee to delete
     * @throws IllegalArgumentException if id is null
     */
    void deleteById(Long id);

    /**
     * Changes the password of a trainee.
     *
     * @param traineeDto  entity dto which password is changing
     * @param newPassword new password to be set
     * @throws IllegalArgumentException if any argument is null or invalid
     */
    void changePassword(TraineeDto traineeDto, String newPassword);

    /**
     * Changes the active status of a trainee to opposite.
     * Used to activate or deactivate trainee accounts.
     *
     * @param username unique username of the trainee
     * @throws IllegalArgumentException if username is null or blank
     */
    void changeActivationStatus(String username);

    /**
     * Deletes a trainee by its unique username.
     *
     * @param username unique username of the trainee to delete
     * @throws IllegalArgumentException if username is null or blank
     */
    void deleteByUsername(String username);

    /**
     * Updates the list of trainers assigned to a trainee.
     * Replaces existing trainer associations with the provided set.
     *
     * @param traineeUsername unique username of the trainee
     * @param trainerIds      set of trainer id
     * @return updated trainee with modified trainer assignments
     */
    TraineeDto updateTrainers(String traineeUsername, Set<Long> trainerIds);
}
