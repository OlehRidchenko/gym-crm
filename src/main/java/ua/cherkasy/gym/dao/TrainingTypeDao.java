package ua.cherkasy.gym.dao;

import ua.cherkasy.gym.entity.TrainingType;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) interface for {@link TrainingType} entities.
 */
public interface TrainingTypeDao {
    /**
     * Retrieves a training type by its unique identifier.
     *
     * @param id unique id of the training type
     * @return {@link Optional} containing the training type if found,
     * or empty if no training type exists with id
     */
    Optional<TrainingType> findById(Long id);

    /**
     * Retrieves a training type by its unique name.
     *
     * @param typeName name of the training type
     * @return {@link Optional} containing the training type if found
     */
    Optional<TrainingType> findByType(String typeName);

    /**
     * Retrieves all available training types.
     *
     * @return list of all training types or empty list if none exist
     */
    List<TrainingType> findAll();
}
