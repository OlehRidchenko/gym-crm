package ua.cherkasy.gym.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.mapper.TraineeMapper;
import ua.cherkasy.gym.service.CredentialGenerator;
import ua.cherkasy.gym.service.TraineeService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TraineeServiceImpl implements TraineeService {
    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TraineeMapper traineeMapper;
    private final CredentialGenerator credentialGenerator;

    @Transactional(readOnly = true)
    @Override
    public TraineeDto getById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        return traineeDao.findById(id)
                .map(traineeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Not found Trainee with ID: " + id));
    }

    @Transactional(readOnly = true)
    @Override
    public TraineeDto getByUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username must not be null");
        }

        return traineeDao.findByUsername(username)
                .map(traineeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Not found Trainee with username: " + username));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<TraineeDto> getAll(Pageable pageable) {
        Page<Trainee> trainees = traineeDao.findAll(pageable);

        return trainees.map(traineeMapper::toDto);
    }

    @Override
    public TraineeDto create(TraineeDto traineeDto) {
        if (traineeDto == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }

        Trainee trainee = traineeMapper.toModel(traineeDto);
        long count = traineeDao.countByUsernameStartingWith(trainee.getUsername());

        trainee.setUsername(credentialGenerator.generateUsername(trainee, count));
        trainee.setPassword(credentialGenerator.generatePassword());

        LOGGER.info("Trainee profile created for USER: {}", trainee.getUsername());

        Long traineeId = traineeDao.save(trainee);
        trainee.setId(traineeId);

        return traineeMapper.toDto(trainee);
    }

    @Override
    public TraineeDto update(TraineeDto traineeDto) {
        if (traineeDto == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }
        if (traineeDto.getId() == null) {
            throw new IllegalArgumentException("Trainee ID must not be null");
        }

        traineeDao.findById(traineeDto.getId())
                .orElseThrow(
                        () -> new EntityNotFoundException("Trainee not found with ID: " + traineeDto.getId()));

        Trainee trainee = traineeMapper.toModel(traineeDto);
        Trainee updatedTrainee = traineeDao.update(trainee);

        return traineeMapper.toDto(updatedTrainee);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        traineeDao.deleteById(id);
    }

    @Override
    public void changePassword(TraineeDto traineeDto, String newPassword) {
        if (traineeDto == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }

        Trainee trainee = traineeDao.findByUsername(traineeDto.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found"));

        if (!trainee.getPassword().equals(traineeDto.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        trainee.setPassword(newPassword);
        traineeDao.update(trainee);
    }

    @Override
    public void changeActivationStatus(String username) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee username must not be null"));

        trainee.setActive(!trainee.isActive());
        traineeDao.update(trainee);
    }

    @Override
    public void deleteByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username must not be null or empty");
        }

        traineeDao.deleteByUsername(username);
    }

    @Override
    public TraineeDto updateTrainers(String traineeUsername, Set<Long> trainerIds) {
        if (traineeUsername == null || traineeUsername.isBlank()) {
            throw new IllegalArgumentException("Trainee username must not be null or empty");
        }
        if (trainerIds == null) {
            throw new IllegalArgumentException("Trainer IDs set must not be null");
        }

        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new EntityNotFoundException("Trainee username must not be null"));

        List<Trainer> trainers = trainerDao.findAllById(trainerIds);

        if (trainers.size() != trainerIds.size()) {
            throw new EntityNotFoundException("One or more trainers not found");
        }

        trainee.setTrainers(new HashSet<>(trainers));
        return traineeMapper.toDto(traineeDao.update(trainee));
    }
}
