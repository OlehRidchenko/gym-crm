package ua.cherkasy.gym.dao;

import ua.cherkasy.gym.entity.User;

import java.util.Optional;

/**
 * Data Access Object (DAO) interface for {@link User}.
 * Search logic for {@link User} not for child entities.
 */
public interface UserDao {
    /**
     * Retrieves a user by its unique username.
     *
     * @param username unique username of the user
     * @return {@link Optional} containing the user if found, or empty if no user exists
     * with the given username
     */
    Optional<User> findByUsername(String username);

    /**
     * Updates an existing user in the data store.
     *
     * @param user entity with updated data
     * @return updated user entity
     */
    User update(User user);
}
