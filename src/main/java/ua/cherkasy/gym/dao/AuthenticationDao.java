package ua.cherkasy.gym.dao;

public interface AuthenticationDao {
    /**
     * Authenticates a user by validating the provided credentials.
     *
     * @param username username of the user
     * @param password password provided for authentication
     * @return {@code true} if the credentials are valid and authentication succeeds,
     * {@code false} otherwise
     */
    boolean authenticate(String username, String password);
}
