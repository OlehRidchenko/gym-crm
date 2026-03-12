package ua.cherkasy.gym.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan(basePackages = "ua.cherkasy.gym.dao")
@Import({HibernateConfig.class})
public class TestConfig {
}
