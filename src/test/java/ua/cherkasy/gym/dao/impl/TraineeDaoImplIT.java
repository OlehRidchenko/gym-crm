package ua.cherkasy.gym.dao.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.config.TestConfig;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.entity.Trainee;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
class TraineeDaoImplIT {

    @Autowired
    private TraineeDao traineeDao;

    private Trainee trainee1;
    private Trainee trainee2;

    @BeforeEach
    void setUp() {
        trainee1 = new Trainee();
        trainee1.setFirstName("John");
        trainee1.setLastName("Doe");
        trainee1.setUsername("john.doe");
        trainee1.setPassword("password123");
        trainee1.setActive(true);
        trainee1.setDateOfBirth(LocalDate.of(1990, 1, 1));
        trainee1.setAddress("123 Street");
        traineeDao.save(trainee1);

        trainee2 = new Trainee();
        trainee2.setFirstName("Jane");
        trainee2.setLastName("Smith");
        trainee2.setUsername("jane.smith");
        trainee2.setPassword("pass456");
        trainee2.setActive(true);
        trainee2.setDateOfBirth(LocalDate.of(1995, 5, 5));
        trainee2.setAddress("456 Avenue");
        traineeDao.save(trainee2);
    }

    @Test
    void saveShouldPersistTraineeAndReturnId() {
        Trainee trainee = new Trainee();
        trainee.setFirstName("Alice");
        trainee.setLastName("Brown");
        trainee.setUsername("alice.brown");
        trainee.setPassword("alicepass");
        trainee.setActive(true);
        Long id = traineeDao.save(trainee);

        assertAll(
                () -> assertThat(id).isNotNull(),
                () -> assertThat(trainee.getId()).isEqualTo(id)
        );
    }

    @Test
    void findByIdShouldReturnTraineeWhenExists() {
        Optional<Trainee> found = traineeDao.findById(trainee1.getId());

        assertAll(
                () -> assertThat(found).isPresent(),
                () -> assertThat(found.get().getUsername()).isEqualTo("john.doe")
        );
    }

    @Test
    void findByIdShouldReturnEmptyWhenNotExists() {
        Optional<Trainee> found = traineeDao.findById(99999L);
        assertThat(found).isEmpty();
    }

    @Test
    void findByUsernameShouldReturnTraineeWhenExists() {
        Optional<Trainee> found = traineeDao.findByUsername("jane.smith");

        assertAll(
                () -> assertThat(found).isPresent(),
                () -> assertThat(found.get().getFirstName()).isEqualTo("Jane")
        );
    }

    @Test
    void findByUsernameShouldReturnEmptyWhenNotExists() {
        Optional<Trainee> found = traineeDao.findByUsername("nonexistent.user");
        assertThat(found).isEmpty();
    }

    @Test
    void countByUsernameStartingWithShouldReturnCorrectCount() {
        long count = traineeDao.countByUsernameStartingWith("j");
        assertThat(count).isGreaterThanOrEqualTo(2);
    }

    @Test
    void countByUsernameStartingWithShouldReturnZeroWhenNoMatch() {
        long count = traineeDao.countByUsernameStartingWith("zzz");
        assertThat(count).isZero();
    }

    @Test
    void findAllShouldReturnPageOfTrainees() {
        Page<Trainee> page = traineeDao.findAll(PageRequest.of(0, 10));
        List<Trainee> trainees = page.getContent();

        assertThat(trainees)
                .hasSizeGreaterThanOrEqualTo(2)
                .contains(trainee1, trainee2);
    }

    @Test
    void findAllShouldReturnEmptyPageWhenNoTrainees() {
        traineeDao.deleteById(trainee1.getId());
        traineeDao.deleteById(trainee2.getId());

        Page<Trainee> page = traineeDao.findAll(PageRequest.of(0, 10));
        assertAll(
                () -> assertThat(page.getContent()).isEmpty(),
                () -> assertThat(page.getTotalElements()).isZero()
        );
    }

    @Test
    void findAllShouldSkipJoinFetchWhenTraineesEmpty() {
        Page<Trainee> page = traineeDao.findAll(PageRequest.of(10, 10));
        assertThat(page.getContent()).isEmpty();
    }

    @Test
    void updateShouldMergeDetachedEntity() {
        Trainee detached = new Trainee();
        detached.setId(trainee1.getId());
        detached.setFirstName("JohnUpdated");
        detached.setLastName("DoeUpdated");
        detached.setUsername("john.doe");
        detached.setActive(true);

        Trainee updated = traineeDao.update(detached);

        assertAll(
                () -> assertThat(updated.getFirstName()).isEqualTo("JohnUpdated"),
                () -> assertThat(updated.getLastName()).isEqualTo("DoeUpdated")
        );
    }

    @Test
    void deleteByIdShouldRemoveTrainee() {
        traineeDao.deleteById(trainee1.getId());
        Optional<Trainee> found = traineeDao.findById(trainee1.getId());
        assertThat(found).isEmpty();
    }

    @Test
    void deleteByUsernameShouldRemoveTrainee() {
        traineeDao.deleteByUsername("jane.smith");
        Optional<Trainee> found = traineeDao.findByUsername("jane.smith");
        assertThat(found).isEmpty();
    }

    @Test
    void deleteByUsernameShouldDoNothingWhenTraineeNotExists() {
        traineeDao.deleteByUsername("nonexistent.user");
        assertAll(
                () -> assertThat(traineeDao.findById(trainee1.getId())).isPresent(),
                () -> assertThat(traineeDao.findById(trainee2.getId())).isPresent()
        );
    }
}
