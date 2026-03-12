package ua.cherkasy.gym.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.User;
import ua.cherkasy.gym.service.CredentialGenerator;

import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CredentialGeneratorImplTest {
    private CredentialGenerator credentialGenerator;

    @BeforeEach
    void setUp() {
        credentialGenerator = new CredentialGeneratorImpl(
                "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789",
                10,
                new SecureRandom()
        );
    }

    @Test
    void generateUsernameShouldReturnBaseUsernameWhenExistingCountIsZero() {
        User user = buildUser("John", "Doe");
        String result = credentialGenerator.generateUsername(user, 0L);

        assertThat(result).isEqualTo("John.Doe");
    }

    @Test
    void generateUsernameShouldReturnUsernameWithCountWhenExistingCountIsGreaterThanZero() {
        User user = buildUser("John", "Doe");
        String result = credentialGenerator.generateUsername(user, 3L);

        assertThat(result).isEqualTo("John.Doe3");
    }


    @Test
    void generateUsernameShouldThrowExceptionWhenUserIsNull() {

        assertThrows(NullPointerException.class,
                () -> credentialGenerator.generateUsername(null, 0L));
    }

    @Test
    void generateUsernameShouldThrowExceptionWhenFirstNameIsNull() {
        User user = buildUser(null, "Doe");

        assertThrows(IllegalArgumentException.class,
                () -> credentialGenerator.generateUsername(user, 0L));
    }

    @Test
    void generateUsernameShouldThrowExceptionWhenLastNameIsNull() {
        User user = buildUser("John", null);

        assertThrows(IllegalArgumentException.class,
                () -> credentialGenerator.generateUsername(user, 0L));
    }

    @Test
    void generatePasswordShouldReturnPasswordOfCorrectLength() {
        String password = credentialGenerator.generatePassword();

        assertThat(password)
                .isNotNull()
                .hasSize(10);
    }

    @Test
    void generatePasswordShouldReturnDifferentPasswordsOnMultipleCalls() {
        String pwd1 = credentialGenerator.generatePassword();
        String pwd2 = credentialGenerator.generatePassword();

        assertThat(pwd1).isNotEqualTo(pwd2);
    }

    private User buildUser(String firstName, String lastName) {
        Trainee user = new Trainee();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }
}
