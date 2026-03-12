package ua.cherkasy.gym.dao;

import ua.cherkasy.gym.entity.Training;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) interface for {@link Training} entities.
 */
public interface TrainingDao {
    /**
     * Persists a new training entity in the data store.
     *
     * @param training training entity to persist
     * @return generated unique id
     */
    Long save(Training training);

    /**
     * Retrieves a training entity by its unique identifier.
     *
     * @param id unique id of the training
     * @return {@link Optional} containing the training if found, or empty if not found
     */
    Optional<Training> findById(Long id);

    /**
     * Retrieves all training entities available in the system.
     *
     * @return list of all trainings or empty list
     */
    List<Training> findAll();

    /**
     * Retrieves trainings for a specific trainee filtered by optional search criteria.
     * Allows filtering by date range, trainer username, and training type.
     *
     * @param traineeUsername username of the trainee
     * @param fromDate        start date of the training period
     * @param toDate          end date of the training period
     * @param trainerUsername username of the trainer
     * @param trainingTypeId  identifier of the training type
     * @return list of trainings matching the given criteria, or empty list
     */
    List<Training> findTrainingByTraineeUsernameAndCriteria(
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerUsername,
            Long trainingTypeId
    );

    /**
     * Retrieves trainings for a specific trainer filtered by optional search criteria.
     * Allows filtering by date range and trainee username.
     *
     * @param trainerUsername username of the trainer
     * @param fromDate        start date of the training period
     * @param toDate          end date of the training period
     * @param traineeUsername username of the trainee
     * @return list of trainings matching the given criteria, or empty list
     */
    List<Training> findTrainingByTrainerUsernameAndCriteria(
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeUsername
    );
}
