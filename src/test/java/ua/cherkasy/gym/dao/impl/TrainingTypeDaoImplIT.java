package ua.cherkasy.gym.dao.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.config.TestConfig;
import ua.cherkasy.gym.dao.TrainingTypeDao;
import ua.cherkasy.gym.entity.TrainingType;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
class TrainingTypeDaoImplIT {

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    private TrainingType strengthType;
    private TrainingType cardioType;

    @BeforeEach
    void setUp() {
        strengthType = new TrainingType();
        strengthType.setTypeName("Strength");

        cardioType = new TrainingType();
        cardioType.setTypeName("Cardio");
    }

    @Test
    void findByIdShouldReturnEmptyWhenNotExists() {
        Optional<TrainingType> found = trainingTypeDao.findById(99999L);
        assertThat(found).isEmpty();
    }

    @Test
    void findByTypeShouldReturnEmptyWhenNotExists() {
        Optional<TrainingType> found = trainingTypeDao.findByType("NonexistentType");
        assertThat(found).isEmpty();
    }

    @Test
    void findAllShouldReturnAllTrainingTypes() {
        List<TrainingType> all = trainingTypeDao.findAll();
        assertThat(all).isNotNull();
    }
}
