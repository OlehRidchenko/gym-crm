package ua.cherkasy.gym.dao.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.config.TestConfig;
import ua.cherkasy.gym.dao.AuthenticationDao;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
class AuthenticationDaoImplIT {

    @Autowired
    private AuthenticationDao authenticationDao;

    @Autowired
    private TrainerDao trainerDao;

    @Autowired
    private TraineeDao traineeDao;

    @Test
    void authenticateShouldReturnTrueForTrainerWithCorrectCredentials() {
        Trainer trainer = new Trainer();
        trainer.setUsername("trainer1");
        trainer.setPassword("pass123");
        trainer.setFirstName("Mike");
        trainer.setLastName("Hall");
        trainer.setActive(true);
        trainerDao.save(trainer);

        boolean result = authenticationDao.authenticate("trainer1", "pass123");
        assertThat(result).isTrue();
    }

    @Test
    void authenticateShouldReturnTrueForTraineeWithCorrectCredentials() {
        Trainee trainee = new Trainee();
        trainee.setUsername("trainee1");
        trainee.setPassword("pass456");
        trainee.setFirstName("Jane");
        trainee.setLastName("Doe");
        trainee.setActive(true);
        traineeDao.save(trainee);

        boolean result = authenticationDao.authenticate("trainee1", "pass456");
        assertThat(result).isTrue();
    }

    @Test
    void authenticateShouldReturnFalseForTraineeWithIncorrectPassword() {
        Trainee trainee = new Trainee();
        trainee.setFirstName("John");
        trainee.setLastName("Doe");
        trainee.setUsername("trainee2");
        trainee.setPassword("secret");
        trainee.setActive(true);
        traineeDao.save(trainee);

        boolean result = authenticationDao.authenticate("trainee2", "wrongpass");
        assertThat(result).isFalse();
    }

    @Test
    void authenticateShouldReturnFalseForNonexistentUser() {
        boolean result = authenticationDao.authenticate("unknown", "nopass");
        assertThat(result).isFalse();
    }
}
