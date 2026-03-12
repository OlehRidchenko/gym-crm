package ua.cherkasy.gym.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.security.SecureRandom;

@Configuration
@PropertySource("classpath:application.properties")
@SuppressWarnings("java:S1118")
public class AppConfig {
    @Bean
    public SecureRandom secureRandom() {
        return new SecureRandom();
    }
}
