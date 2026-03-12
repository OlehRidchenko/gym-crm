package ua.cherkasy.gym.dao.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.config.TestConfig;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.entity.Specialization;
import ua.cherkasy.gym.entity.Trainer;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
class TrainerDaoImplIT {

    @Autowired
    private TrainerDao trainerDao;

    @Test
    void saveShouldPersistTrainerAndReturnId() {
        Trainer trainer = new Trainer();
        trainer.setFirstName("Michael");
        trainer.setLastName("Hall");
        trainer.setUsername("michael.hall");
        trainer.setPassword("pass1010");
        trainer.setActive(true);
        trainer.setSpecialization(Specialization.BODYBUILDING);

        Long id = trainerDao.save(trainer);

        assertAll(
                () -> assertThat(id).isNotNull(),
                () -> assertThat(trainer.getId()).isEqualTo(id)
        );
    }

    @Test
    void findByIdShouldReturnTrainerWhenExists() {
        Trainer trainer = new Trainer();
        trainer.setFirstName("Alice");
        trainer.setLastName("Cooper");
        trainer.setUsername("alice.cooper");
        trainer.setPassword("pass123");
        trainer.setActive(true);
        trainer.setSpecialization(Specialization.FITNESS);

        Long id = trainerDao.save(trainer);
        Optional<Trainer> found = trainerDao.findById(id);

        assertAll(
                () -> assertThat(found).isPresent(),
                () -> assertThat(found.get().getId()).isEqualTo(id),
                () -> assertThat(found.get().getFirstName()).isEqualTo("Alice"),
                () -> assertThat(found.get().getLastName()).isEqualTo("Cooper")
        );
    }

    @Test
    void findByUsernameShouldReturnTrainerWhenExists() {
        Trainer trainer = new Trainer();
        trainer.setFirstName("Bob");
        trainer.setLastName("Marley");
        trainer.setUsername("bob.marley");
        trainer.setPassword("secret");
        trainer.setActive(true);
        trainer.setSpecialization(Specialization.FITNESS);

        trainerDao.save(trainer);

        Optional<Trainer> found = trainerDao.findByUsername("bob.marley");

        assertAll(
                () -> assertThat(found).isPresent(),
                () -> assertThat(found.get().getUsername()).isEqualTo("bob.marley"),
                () -> assertThat(found.get().getFirstName()).isEqualTo("Bob")
        );
    }

    @Test
    void findAllShouldReturnAllTrainers() {
        Trainer t1 = new Trainer();
        t1.setFirstName("First");
        t1.setLastName("Trainer");
        t1.setUsername("first.trainer");
        t1.setPassword("pass1");
        t1.setActive(true);
        t1.setSpecialization(Specialization.FITNESS);

        Trainer t2 = new Trainer();
        t2.setFirstName("Second");
        t2.setLastName("Trainer");
        t2.setUsername("second.trainer");
        t2.setPassword("pass2");
        t2.setActive(true);
        t2.setSpecialization(Specialization.BODYBUILDING);

        trainerDao.save(t1);
        trainerDao.save(t2);

        Page<Trainer> page = trainerDao.findAll(Pageable.ofSize(Integer.MAX_VALUE).withPage(0));
        List<Trainer> all = page.getContent();

        assertThat(all).hasSizeGreaterThanOrEqualTo(2)
                .contains(t1, t2);
    }

    @Test
    void findAllShouldReturnEmptyPageWhenNoTrainersExist() {
        Page<Trainer> page = trainerDao.findAll(Pageable.ofSize(10).withPage(0));
        assertAll(
                () -> assertThat(page.getContent()).isEmpty(),
                () -> assertThat(page.getTotalElements()).isZero()
        );
    }

    @Test
    void findAllShouldSkipJoinFetchWhenPageIsEmpty() {
        Trainer trainer = new Trainer();
        trainer.setFirstName("Test");
        trainer.setLastName("User");
        trainer.setUsername("test.user");
        trainer.setPassword("pass");
        trainer.setActive(true);
        trainer.setSpecialization(Specialization.FITNESS);

        trainerDao.save(trainer);

        Page<Trainer> page = trainerDao.findAll(PageRequest.of(10, 10));
        assertAll(
                () -> assertThat(page.getContent()).isEmpty(),
                () -> assertThat(page.getTotalElements()).isGreaterThan(0)
        );
    }

    @Test
    void updateShouldMergeDetachedTrainer() {
        Trainer trainer = new Trainer();
        trainer.setFirstName("Original");
        trainer.setLastName("Name");
        trainer.setUsername("original.trainer");
        trainer.setPassword("pass123");
        trainer.setActive(true);
        trainer.setSpecialization(Specialization.FITNESS);

        Long id = trainerDao.save(trainer);

        Trainer detached = new Trainer();
        detached.setId(id);
        detached.setFirstName("Updated");
        detached.setLastName("Name");
        detached.setUsername("original.trainer");
        detached.setPassword("pass123");
        detached.setActive(true);
        detached.setSpecialization(Specialization.FITNESS);

        Trainer updated = trainerDao.update(detached);

        assertAll(
                () -> assertThat(updated.getFirstName()).isEqualTo("Updated"),
                () -> assertThat(updated.getId()).isEqualTo(id)
        );
    }

    @Test
    void countByUsernameStartingWithShouldReturnCorrectCount() {
        Trainer t1 = new Trainer();
        t1.setFirstName("Ann");
        t1.setLastName("Lee");
        t1.setUsername("ann.lee");
        t1.setPassword("pass1");
        t1.setActive(true);
        t1.setSpecialization(Specialization.FITNESS);

        Trainer t2 = new Trainer();
        t2.setFirstName("Ann");
        t2.setLastName("Brown");
        t2.setUsername("ann.brown");
        t2.setPassword("pass2");
        t2.setActive(true);
        t2.setSpecialization(Specialization.FITNESS);

        trainerDao.save(t1);
        trainerDao.save(t2);

        long count = trainerDao.countByUsernameStartingWith("ann");

        assertThat(count).isGreaterThanOrEqualTo(2);
    }

    @Test
    void countByUsernameStartingWithShouldReturnZeroWhenNoMatch() {
        long count = trainerDao.countByUsernameStartingWith("zzz");

        assertThat(count).isZero();
    }

    @Test
    void findByUsernameShouldReturnEmptyWhenNotExists() {
        Optional<Trainer> found = trainerDao.findByUsername("non.existing.user");

        assertThat(found).isEmpty();
    }

    @Test
    void findAllByIdShouldReturnEmptyListWhenIdsIsNull() {
        List<Trainer> result = trainerDao.findAllById(null);
        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result).isEmpty()
        );
    }

    @Test
    void findAllByIdShouldReturnEmptyListWhenIdsIsEmpty() {
        List<Trainer> result = trainerDao.findAllById(Collections.emptySet());

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result).isEmpty()
        );
    }

    @Test
    void findAllByIdShouldReturnMatchingTrainers() {
        Trainer trainer1 = new Trainer();
        trainer1.setFirstName("John");
        trainer1.setLastName("Doe");
        trainer1.setUsername("john.doe");
        trainer1.setPassword("pass1");
        trainer1.setActive(true);
        trainer1.setSpecialization(Specialization.BODYBUILDING);

        Trainer trainer2 = new Trainer();
        trainer2.setFirstName("Jane");
        trainer2.setLastName("Smith");
        trainer2.setUsername("jane.smith");
        trainer2.setPassword("pass2");
        trainer2.setActive(true);
        trainer2.setSpecialization(Specialization.CROSSFIT);

        Long id1 = trainerDao.save(trainer1);
        Long id2 = trainerDao.save(trainer2);

        Set<Long> ids = Set.of(id1, id2);

        List<Trainer> result = trainerDao.findAllById(ids);

        assertThat(result)
                .hasSize(2)
                .extracting(Trainer::getId)
                .containsExactlyInAnyOrder(id1, id2);
    }
}
