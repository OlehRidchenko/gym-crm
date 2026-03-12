package ua.cherkasy.gym.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.TrainingDao;
import ua.cherkasy.gym.dao.TrainingTypeDao;
import ua.cherkasy.gym.dto.TrainingDto;
import ua.cherkasy.gym.dto.TrainingTypeDto;
import ua.cherkasy.gym.entity.Training;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.mapper.TrainingMapper;
import ua.cherkasy.gym.mapper.TrainingTypeMapper;
import ua.cherkasy.gym.service.TrainingService;

import java.time.LocalDate;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TrainingServiceImpl implements TrainingService {
    private final TrainingDao trainingDao;
    private final TrainingMapper trainingMapper;
    private final TrainingTypeDao trainingTypeDao;
    private final TrainingTypeMapper trainingTypeMapper;

    @Transactional(readOnly = true)
    @Override
    public TrainingDto getTrainingById(Long id) {
        Training training = trainingDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Training not found with ID: " + id));

        return trainingMapper.toDto(training);
    }

    @Transactional(readOnly = true)
    @Override
    public List<TrainingDto> getAllTraining() {
        return trainingDao.findAll().stream()
                .map(trainingMapper::toDto)
                .toList();
    }

    @Override
    public TrainingDto create(TrainingDto trainingDto) {
        if (trainingDto == null) {
            throw new IllegalArgumentException("Training must not be null");
        }
        if (trainingDto.getTrainee() == null) {
            throw new IllegalArgumentException("Trainee must not be null");
        }
        if (trainingDto.getTrainer() == null) {
            throw new IllegalArgumentException("Trainer must not be null");
        }
        if (trainingDto.getTrainingType() == null) {
            throw new IllegalArgumentException("Training type must not be null");
        }

        Training training = trainingMapper.toModel(trainingDto);
        Long id = trainingDao.save(training);
        training.setId(id);

        LOGGER.info("Created training with ID: {}", id);
        return trainingMapper.toDto(training);
    }

    @Transactional(readOnly = true)
    @Override
    public List<TrainingDto> getTraineeTrainings(String traineeUsername,
                                                 LocalDate fromDate,
                                                 LocalDate toDate,
                                                 String trainerUsername,
                                                 Long trainingTypeId) {
        if (traineeUsername == null || traineeUsername.isBlank()) {
            throw new IllegalArgumentException("Trainee username is required");
        }

        return trainingDao
                .findTrainingByTraineeUsernameAndCriteria(
                        traineeUsername, fromDate, toDate, trainerUsername, trainingTypeId)
                .stream()
                .map(trainingMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<TrainingDto> getTrainerTrainings(String trainerUsername,
                                                 LocalDate fromDate,
                                                 LocalDate toDate,
                                                 String traineeUsername) {
        if (trainerUsername == null || trainerUsername.isBlank()) {
            throw new IllegalArgumentException("Trainer username is required");
        }

        return trainingDao
                .findTrainingByTrainerUsernameAndCriteria(
                        trainerUsername, fromDate, toDate, traineeUsername)
                .stream()
                .map(trainingMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public TrainingTypeDto getTrainingTypeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        return trainingTypeDao.findById(id)
                .map(trainingTypeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Not found TrainingType with ID: " + id));
    }

    @Transactional(readOnly = true)
    @Override
    public TrainingTypeDto getByType(String typeName) {
        if (typeName == null) {
            throw new IllegalArgumentException("Type name must not be null");
        }

        return trainingTypeDao.findByType(typeName)
                .map(trainingTypeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Not found TrainingType with type: " + typeName));
    }


    @Transactional(readOnly = true)
    @Override
    public List<TrainingTypeDto> getAllTrainingType() {
        return trainingTypeDao.findAll()
                .stream()
                .map(trainingTypeMapper::toDto)
                .toList();
    }
}
