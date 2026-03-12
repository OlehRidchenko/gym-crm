package ua.cherkasy.gym.dao;

import ua.cherkasy.gym.entity.Trainer;

import java.util.List;
import java.util.Set;

/**
 * Data Access Object (DAO) interface for {@link Trainer} entities.
 */
public interface TrainerDao extends UserRepository<Trainer> {
    /**
     * Retrieves all {@link Trainer} entities by set of unique id.
     *
     * @param ids set of unique trainers id
     * @return list of all trainers
     */
    List<Trainer> findAllById(Set<Long> ids);
}
