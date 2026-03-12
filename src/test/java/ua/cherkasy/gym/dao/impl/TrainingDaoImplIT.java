package ua.cherkasy.gym.dao.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.config.TestConfig;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.dao.TrainingDao;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;
import ua.cherkasy.gym.entity.Training;
import ua.cherkasy.gym.entity.TrainingType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
class TrainingDaoImplIT {

    @Autowired
    private TrainingDao trainingDao;

    @Autowired
    private TraineeDao traineeDao;

    @Autowired
    private TrainerDao trainerDao;

    private Trainee trainee;
    private Trainer trainer;
    private TrainingType trainingType;

    @BeforeEach
    void setUp() {
        trainee = new Trainee();
        trainee.setFirstName("John");
        trainee.setLastName("Doe");
        trainee.setUsername("john.doe");
        trainee.setPassword("password1");
        trainee.setActive(true);
        traineeDao.save(trainee);

        trainer = new Trainer();
        trainer.setFirstName("Alice");
        trainer.setLastName("Smith");
        trainer.setUsername("alice.smith");
        trainer.setPassword("pass123");
        trainer.setActive(true);
        trainerDao.save(trainer);

        trainingType = new TrainingType();
        trainingType.setTypeName("Strength");
    }

    @Test
    void saveShouldPersistTrainingAndReturnId() {
        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType);
        training.setTrainingDate(LocalDate.of(2025, 1, 10));
        training.setDuration(60);
        training.setName("Morning Strength");

        Long id = trainingDao.save(training);

        assertAll(
                () -> assertThat(id).isNotNull(),
                () -> assertThat(training.getId()).isEqualTo(id)
        );
    }

    @Test
    void findByIdShouldReturnTrainingWhenExists() {
        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType);
        training.setTrainingDate(LocalDate.of(2025, 1, 10));
        training.setDuration(60);
        training.setName("Morning Strength");
        Long id = trainingDao.save(training);

        Optional<Training> found = trainingDao.findById(id);

        assertAll(
                () -> assertThat(found).isPresent(),
                () -> assertThat(found.get().getId()).isEqualTo(id),
                () -> assertThat(found.get().getName()).isEqualTo("Morning Strength")
        );
    }

    @Test
    void findByIdShouldReturnEmptyWhenNotExists() {
        Optional<Training> found = trainingDao.findById(99999L);
        assertThat(found).isEmpty();
    }

    @Test
    void findAllShouldReturnAllTrainings() {
        Training t1 = new Training();
        t1.setTrainee(trainee);
        t1.setTrainer(trainer);
        t1.setTrainingType(trainingType);
        t1.setTrainingDate(LocalDate.of(2025, 1, 10));
        t1.setDuration(60);
        t1.setName("Session 1");

        Training t2 = new Training();
        t2.setTrainee(trainee);
        t2.setTrainer(trainer);
        t2.setTrainingType(trainingType);
        t2.setTrainingDate(LocalDate.of(2025, 1, 11));
        t2.setDuration(45);
        t2.setName("Session 2");

        trainingDao.save(t1);
        trainingDao.save(t2);

        List<Training> all = trainingDao.findAll();

        assertThat(all)
                .hasSizeGreaterThanOrEqualTo(2)
                .contains(t1, t2);
    }

    @Test
    void findTrainingByTraineeUsernameAndCriteriaShouldFilterCorrectly() {
        Training t = new Training();
        t.setTrainee(trainee);
        t.setTrainer(trainer);
        t.setTrainingType(trainingType);
        t.setTrainingDate(LocalDate.of(2025, 1, 15));
        t.setDuration(60);
        t.setName("Special Session");

        trainingDao.save(t);

        List<Training> found = trainingDao.findTrainingByTraineeUsernameAndCriteria(
                "john.doe",
                LocalDate.of(2025, 1, 10),
                LocalDate.of(2025, 1, 20),
                "alice.smith",
                null
        );

        assertThat(found).hasSize(1)
                .contains(t);
    }

    @Test
    void findTrainingByTraineeUsernameAndCriteriaWithPartialParams() {
        Training t = new Training();
        t.setTrainee(trainee);
        t.setTrainer(trainer);
        t.setTrainingType(trainingType);
        t.setTrainingDate(LocalDate.of(2025, 3, 1));
        t.setDuration(50);
        t.setName("Partial Params Session");

        trainingDao.save(t);

        List<Training> found1 = trainingDao.findTrainingByTraineeUsernameAndCriteria(
                "john.doe",
                LocalDate.of(2025, 2, 28),
                null,
                null,
                null
        );

        List<Training> found2 = trainingDao.findTrainingByTraineeUsernameAndCriteria(
                "john.doe",
                null,
                LocalDate.of(2025, 3, 2),
                null,
                null
        );

        List<Training> found3 = trainingDao.findTrainingByTraineeUsernameAndCriteria(
                "john.doe",
                null,
                null,
                "",
                null
        );

        assertAll(
                () -> assertThat(found1).contains(t),
                () -> assertThat(found2).contains(t),
                () -> assertThat(found3).contains(t)
        );
    }

    @Test
    void findTrainingByTraineeUsernameAndCriteriaShouldReturnEmptyForNoMatch() {
        List<Training> found = trainingDao.findTrainingByTraineeUsernameAndCriteria(
                "nonexistent.user",
                null,
                null,
                null,
                null
        );
        assertThat(found).isEmpty();
    }

    @Test
    void findTrainingByTrainerUsernameAndCriteriaShouldFilterCorrectly() {
        Training t = new Training();
        t.setTrainee(trainee);
        t.setTrainer(trainer);
        t.setTrainingType(trainingType);
        t.setTrainingDate(LocalDate.of(2025, 2, 5));
        t.setDuration(90);
        t.setName("Evening Session");

        trainingDao.save(t);

        List<Training> found = trainingDao.findTrainingByTrainerUsernameAndCriteria(
                "alice.smith",
                LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 2, 10),
                "john.doe"
        );

        assertThat(found).hasSize(1)
                .contains(t);
    }

    @Test
    void findTrainingByTrainerUsernameAndCriteriaWithPartialParams() {
        Training t = new Training();
        t.setTrainee(trainee);
        t.setTrainer(trainer);
        t.setTrainingType(trainingType);
        t.setTrainingDate(LocalDate.of(2025, 4, 5));
        t.setDuration(70);
        t.setName("Trainer Partial Session");

        trainingDao.save(t);

        List<Training> found1 = trainingDao.findTrainingByTrainerUsernameAndCriteria(
                "alice.smith",
                LocalDate.of(2025, 4, 1),
                null,
                null
        );

        List<Training> found2 = trainingDao.findTrainingByTrainerUsernameAndCriteria(
                "alice.smith",
                null,
                LocalDate.of(2025, 4, 6),
                null
        );

        List<Training> found3 = trainingDao.findTrainingByTrainerUsernameAndCriteria(
                "alice.smith",
                null,
                null,
                ""
        );

        assertAll(
                () -> assertThat(found1).contains(t),
                () -> assertThat(found2).contains(t),
                () -> assertThat(found3).contains(t)
        );
    }

    @Test
    void findTrainingByTrainerUsernameAndCriteriaShouldReturnEmptyForNoMatch() {
        List<Training> found = trainingDao.findTrainingByTrainerUsernameAndCriteria(
                "nonexistent.trainer",
                null,
                null,
                null
        );
        assertThat(found).isEmpty();
    }
}
