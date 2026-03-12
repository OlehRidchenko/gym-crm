package ua.cherkasy.gym.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ua.cherkasy.gym.entity.User;
import ua.cherkasy.gym.service.CredentialGenerator;

import java.security.SecureRandom;

@Service
public class CredentialGeneratorImpl implements CredentialGenerator {
    private final String chars;
    private final int passwordLength;
    private final SecureRandom random;

    public CredentialGeneratorImpl(
            @Value("${password.generator.chars}") String chars,
            @Value("${password.generator.length}") int passwordLength,
            SecureRandom random) {
        this.chars = chars;
        this.passwordLength = passwordLength;
        this.random = random;
    }

    @Override
    public String generateUsername(User user, long existingCount) {
        if (user.getFirstName() == null || user.getLastName() == null) {
            throw new IllegalArgumentException("User's firstname or lastname is null");
        }

        String base = user.getFirstName() + "." + user.getLastName();
        return existingCount == 0 ? base : base + existingCount;
    }

    @Override
    public String generatePassword() {
        StringBuilder sb = new StringBuilder(passwordLength);
        for (int i = 0; i < passwordLength; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }

        return sb.toString();
    }
}
