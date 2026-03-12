package ua.cherkasy.gym.service;

import ua.cherkasy.gym.entity.User;

import java.security.SecureRandom;

/**
 * Utility class responsible for generating user credentials in the Gym CRM system
 */
public interface CredentialGenerator {
    /**
     * Generates a unique username for the given user.
     * If user already exists in DB adding count to username
     *
     * @param user          the user for whom the username is generated
     * @param existingCount number of existing users
     * @return generated unique username
     * @throws IllegalArgumentException if user is null or first name / last name is missing
     */
    String generateUsername(User user, long existingCount);

    /**
     * Generates a secure random password.
     * A {@link SecureRandom} generator is used.
     * Length of password is 10 according to requirements
     *
     * @return randomly generated password
     */
    String generatePassword();
}
