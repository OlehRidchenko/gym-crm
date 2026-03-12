package ua.cherkasy.gym.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.mapper.TrainerMapper;
import ua.cherkasy.gym.service.CredentialGenerator;
import ua.cherkasy.gym.service.TrainerService;

import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TrainerServiceImpl implements TrainerService {
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TrainerMapper trainerMapper;
    private final CredentialGenerator credentialGenerator;

    @Transactional(readOnly = true)
    @Override
    public TrainerDto getById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        return trainerDao.findById(id)
                .map(trainerMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Not found Trainer with ID: " + id));
    }

    @Transactional(readOnly = true)
    @Override
    public TrainerDto getByUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username must not be null");
        }

        return trainerDao.findByUsername(username)
                .map(trainerMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Not found Trainer with username: " + username));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<TrainerDto> getAll(Pageable pageable) {
        Page<Trainer> trainers = trainerDao.findAll(pageable);

        return trainers.map(trainerMapper::toDto);
    }

    @Override
    public TrainerDto create(TrainerDto trainerDto) {
        if (trainerDto == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }

        Trainer trainer = trainerMapper.toModel(trainerDto);
        long count = trainerDao.countByUsernameStartingWith(trainer.getUsername());

        trainer.setUsername(credentialGenerator.generateUsername(trainer, count));
        trainer.setPassword(credentialGenerator.generatePassword());

        LOGGER.info("Trainer profile created for USER: {}", trainer.getUsername());

        Long trainerId = trainerDao.save(trainer);
        trainer.setId(trainerId);

        return trainerMapper.toDto(trainer);
    }

    @Override
    public TrainerDto update(TrainerDto trainerDto) {
        if (trainerDto == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }
        if (trainerDto.getId() == null) {
            throw new IllegalArgumentException("Trainer ID must not be null");
        }

        trainerDao.findById(trainerDto.getId())
                .orElseThrow(
                        () -> new EntityNotFoundException("Trainer not found with ID: " + trainerDto.getId()));

        Trainer trainer = trainerMapper.toModel(trainerDto);
        Trainer updatedTrainer = trainerDao.update(trainer);

        return trainerMapper.toDto(updatedTrainer);
    }

    @Override
    public void changePassword(TrainerDto trainerDto, String newPassword) {
        if (trainerDto == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }

        Trainer trainer = trainerDao.findByUsername(trainerDto.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found"));

        if (!trainer.getPassword().equals(trainerDto.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        trainer.setPassword(newPassword);
        trainerDao.update(trainer);
    }

    @Override
    public void changeActivationStatus(String username) {
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer username must not be null"));

        trainer.setActive(!trainer.isActive());
        trainerDao.update(trainer);
    }

    @Override
    public List<TrainerDto> getNotAssignedTrainers(String traineeUsername) {
        if (traineeUsername == null || traineeUsername.isBlank()) {
            throw new IllegalArgumentException("Trainee username must not be null or empty");
        }

        Trainee trainee = traineeDao.findByUsername(traineeUsername).orElseThrow(() -> new EntityNotFoundException("Not found Trainee"));

        return trainerDao.findAll(Pageable.unpaged())
                .getContent()
                .stream()
                .filter(t -> !trainee.getTrainers().contains(t))
                .map(trainerMapper::toDto)
                .toList();
    }
}
