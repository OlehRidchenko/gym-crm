package ua.cherkasy.gym.service;

/**
 * Service contract for Authentication operations.
 * Defines business logic for authenticating users in the Gym CRM system.
 */
public interface AuthenticationService {
    /**
     * Authenticates a user by their username and password.
     *
     * @param username unique username of the user
     * @param password password of the user
     * @return {@code true} if authentication succeeds, {@code false} otherwise
     * @throws IllegalArgumentException if username or password is null or blank
     */
    boolean authenticate(String username, String password);

    /**
     * Change user password with new via user's username and old password.
     *
     * @param username unique username of the user
     * @param oldPass old password of the user
     * @param newPass new password of the user
     */
    void changePassword(String username, String oldPass, String newPass);
}
