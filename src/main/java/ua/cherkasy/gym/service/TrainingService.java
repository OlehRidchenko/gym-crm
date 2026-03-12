package ua.cherkasy.gym.service;

import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.TrainingTypeDto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service contract for Training operations.
 * Defines business logic for managing training sessions in the Gym CRM system.
 */
public interface TrainingService {
    /**
     * Retrieves a training session by its unique identifier.
     *
     * @param id unique identifier of the training
     * @return {@link Optional} containing the training if found, or empty if no training exists with id
     * @throws IllegalArgumentException if id is null
     */
    TrainingDto getTrainingById(Long id);

    /**
     * Retrieves all training sessions stored in the system.
     *
     * @return list of all training sessions or empty list if no trainings are found
     */
    List<TrainingDto> getAllTraining();

    /**
     * Creates a new training session.
     *
     * @param training training session to create
     * @return created training with assigned identifier
     * @throws IllegalArgumentException if training is null or contains invalid data
     */
    TrainingDto create(TrainingDto training);

    /**
     * Retrieves training sessions for a specific trainee with optional filtering.
     * Filtering can be applied by date range, trainer username, and training type.
     *
     * @param traineeUsername unique username of the trainee
     * @param fromDate        start date of the training period, may be null
     * @param toDate          end date of the training period, may be null
     * @param trainerUsername username of the trainer, may be null
     * @param trainingTypeId  identifier of the training type, may be null
     * @return list of matching training sessions or empty list if none are found
     * @throws IllegalArgumentException if traineeUsername is null or blank
     */
    List<TrainingDto> getTraineeTrainings(
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerUsername,
            Long trainingTypeId
    );

    /**
     * Retrieves training sessions conducted by a specific trainer with optional filtering.
     * Filtering can be applied by date range and trainee username.
     *
     * @param trainerUsername unique username of the trainer
     * @param fromDate        start date of the training period, may be null
     * @param toDate          end date of the training period, may be null
     * @param traineeUsername username of the trainee, may be null
     * @return list of matching training sessions or empty list if none are found
     * @throws IllegalArgumentException if trainerUsername is null or blank
     */
    List<TrainingDto> getTrainerTrainings(
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeUsername
    );

    /**
     * Retrieves a training type by its unique identifier.
     *
     * @param id unique identifier of the training type
     * @return {@link TrainingTypeDto} with unique id
     * @throws IllegalArgumentException if id is null
     */
    TrainingTypeDto getTrainingTypeById(Long id);

    /**
     * Retrieves a training type by its unique name.
     *
     * @param typeName unique name of the training type
     * @return {@link TrainingTypeDto} with unique name of type
     * @throws IllegalArgumentException if typeName is null or blank
     */
    TrainingTypeDto getByType(String typeName);

    /**
     * Retrieves all training types available in the system.
     *
     * @return list of all training types or empty list if no types are found
     */
    List<TrainingTypeDto> getAllTrainingType();
}
