package ua.cherkasy.gym.dao;

import ua.cherkasy.gym.entity.Trainee;

/**
 * Data Access Object (DAO) interface for {@link Trainee} entities.
 */
public interface TraineeDao extends UserRepository<Trainee> {
    /**
     * Deletes a trainee entity by its unique identifier.
     *
     * @param id unique id of the training
     */
    void deleteById(Long id);

    /**
     * Deletes a trainee entity by its unique username.
     *
     * @param username unique username of the trainee
     */
    void deleteByUsername(String username);
}
