package ua.cherkasy.gym.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Generic repository interface for user-related entities in the Gym CRM system.
 *
 * @param <T> type of the user
 */
public interface UserRepository<T> {
    /**
     * Persists a new user entity in the data store.
     *
     * @param entity user entity to save
     * @return id unique id of the user
     */
    Long save(T entity);

    /**
     * Retrieves a user entity by its unique identifier.
     *
     * @param id unique id of the user
     * @return {@link Optional} containing the user if found, or empty if not
     */
    Optional<T> findById(Long id);

    /**
     * Retrieves all user entities of the given type.
     *
     * @return page of user entities
     */
    Page<T> findAll(Pageable pageable);

    /**
     * Updates an existing user entity in the data store.
     *
     * @param entity user entity with updated data
     * @return updated user entity
     */
    T update(T entity);

    /**
     * Retrieves a user entity by its unique username.
     *
     * @param username unique username of the user
     * @return {@link Optional} containing the user if found, or empty if no user exists
     * with the given username
     */
    Optional<T> findByUsername(String username);

    /**
     * Counts the number of user entities whose usernames start with the given prefix.
     *
     * @param usernamePrefix prefix of the username to match
     * @return the number of users whose usernames start with the specified prefix
     */
    long countByUsernameStartingWith(String usernamePrefix);
}
