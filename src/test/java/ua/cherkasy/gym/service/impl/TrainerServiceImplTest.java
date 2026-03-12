package ua.cherkasy.gym.service.impl;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.dto.TrainerDto;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.mapper.TrainerMapper;
import ua.cherkasy.gym.service.CredentialGenerator;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TrainerMapper trainerMapper;
    @Mock
    private CredentialGenerator credentialGenerator;

    @InjectMocks
    private TrainerServiceImpl trainerService;

    private Trainer trainer;
    private TrainerDto trainerDto;
    private Trainee trainee;

    @BeforeEach
    void setUp() {
        trainer = new Trainer();
        trainer.setId(1L);
        trainer.setUsername("alex.smith");
        trainer.setPassword("oldPass");
        trainer.setActive(true);

        trainerDto = new TrainerDto();
        trainerDto.setId(1L);
        trainerDto.setUsername("alex.smith");
        trainerDto.setPassword("oldPass");

        trainee = new Trainee();
        trainee.setUsername("john.doe");
        trainee.setTrainers(Set.of());
    }

    @Test
    void getByIdShouldReturnTrainerDtoWhenByIdExists() {
        when(trainerDao.findById(1L)).thenReturn(Optional.of(trainer));
        when(trainerMapper.toDto(trainer)).thenReturn(trainerDto);

        TrainerDto result = trainerService.getById(1L);

        assertThat(result).isEqualTo(trainerDto);

        verify(trainerDao).findById(1L);
        verify(trainerMapper).toDto(trainer);
    }

    @Test
    void getByIdShouldReturnEmptyOptionalWhenByIdDoesNotExist() {
        when(trainerDao.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> trainerService.getById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Not found Trainer with ID: " + 1L);

        verify(trainerDao).findById(1L);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void getByIdShouldThrowIllegalArgumentExceptionWhenIdIsNull() {
        assertThatThrownBy(() -> trainerService.getById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ID must not be null");
    }

    @Test
    void getByUsernameShouldReturnTrainerDtoWhenUsernameExists() {
        when(trainerDao.findByUsername("alex.smith")).thenReturn(Optional.of(trainer));
        when(trainerMapper.toDto(trainer)).thenReturn(trainerDto);

        TrainerDto result = trainerService.getByUsername("alex.smith");

        assertThat(result).isEqualTo(trainerDto);
    }

    @Test
    void getByUsernameShouldReturnEmptyOptionalWhenUsernameDoesNotExist() {
        when(trainerDao.findByUsername("alex.smith")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.getByUsername("alex.smith"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Not found Trainer with username: " + "alex.smith");

        verify(trainerDao).findByUsername("alex.smith");
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void getByUsernameShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        assertThatThrownBy(() -> trainerService.getByUsername(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username must not be null");
    }

    @Test
    void getAllShouldReturnMappedPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Trainer> trainerPage = new PageImpl<>(List.of(trainer), pageable, 1);

        when(trainerDao.findAll(pageable)).thenReturn(trainerPage);
        when(trainerMapper.toDto(trainer)).thenReturn(trainerDto);

        Page<TrainerDto> result = trainerService.getAll(pageable);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getContent()).hasSize(1),
                () -> assertThat(result.getContent().getFirst()).isSameAs(trainerDto),
                () -> assertThat(result.getTotalElements()).isEqualTo(1)
        );

        verify(trainerDao).findAll(pageable);
        verify(trainerMapper).toDto(trainer);
    }

    @Test
    void getAllShouldReturnEmptyPageWhenNoData() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Trainer> emptyPage = Page.empty(pageable);

        when(trainerDao.findAll(pageable)).thenReturn(emptyPage);

        Page<TrainerDto> result = trainerService.getAll(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();

        verify(trainerDao).findAll(pageable);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void createShouldThrowIllegalArgumentExceptionWhenTraineeDtoIsNull() {
        Assertions.assertThatThrownBy(() -> trainerService.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer must not be null");

        verifyNoInteractions(
                trainerMapper,
                traineeDao,
                credentialGenerator
        );
    }

    @Test
    void createShouldReturnCreatedTrainerDtoWhenDataIsValid() {
        when(trainerMapper.toModel(trainerDto)).thenReturn(trainer);
        when(trainerDao.countByUsernameStartingWith("alex.smith")).thenReturn(3L);
        when(credentialGenerator.generateUsername(trainer, 3L)).thenReturn("alex.smith3");
        when(credentialGenerator.generatePassword()).thenReturn("newPass");
        when(trainerMapper.toDto(trainer)).thenReturn(trainerDto);

        TrainerDto result = trainerService.create(trainerDto);

        assertAll(
                () -> assertThat(result).isSameAs(trainerDto),
                () -> assertThat(trainer.getUsername()).isEqualTo("alex.smith3"),
                () -> assertThat(trainer.getPassword()).isEqualTo("newPass")
        );

        verify(trainerDao).save(trainer);
    }

    @Test
    void updateShouldReturnUpdatedTrainerDtoWhenTrainerExists() {
        Long id = 1L;
        trainerDto.setId(id);

        when(trainerDao.findById(id)).thenReturn(Optional.of(trainer));
        when(trainerMapper.toModel(trainerDto)).thenReturn(trainer);
        when(trainerDao.update(trainer)).thenReturn(trainer);
        when(trainerMapper.toDto(trainer)).thenReturn(trainerDto);

        TrainerDto result = trainerService.update(trainerDto);

        assertThat(result).isSameAs(trainerDto);

        verify(trainerDao).findById(id);
        verify(trainerDao).update(trainer);
    }

    @Test
    void updateShouldThrowIllegalArgumentExceptionWhenTrainerIsNull() {
        assertThatThrownBy(() -> trainerService.update(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer must not be null");
    }

    @Test
    void updateShouldThrowIllegalArgumentExceptionWhenTrainerIdIsNull() {
        trainerDto.setId(null);

        assertThatThrownBy(() -> trainerService.update(trainerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer ID must not be null");
    }

    @Test
    void updateShouldThrowEntityNotFoundExceptionWhenTrainerDoesNotExist() {
        Long id = 1L;
        trainerDto.setId(id);

        when(trainerDao.findById(id)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> trainerService.update(trainerDto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Trainer not found with ID: " + id);

        verify(trainerDao).findById(id);
        verifyNoMoreInteractions(trainerDao);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void changePasswordShouldDoUpdatePasswordWhenOldPasswordMatches() {
        when(trainerDao.findByUsername("alex.smith"))
                .thenReturn(Optional.of(trainer));

        trainerService.changePassword(trainerDto, "newPass");

        assertThat(trainer.getPassword()).isEqualTo("newPass");
        verify(trainerDao).update(trainer);
    }

    @Test
    void changePasswordShouldThrowIllegalArgumentExceptionWhenOldPasswordDoesNotMatch() {
        trainerDto.setPassword("wrongPass");
        when(trainerDao.findByUsername("alex.smith"))
                .thenReturn(Optional.of(trainer));

        assertThatThrownBy(() ->
                trainerService.changePassword(trainerDto, "newPass"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid password");

        verify(trainerDao, never()).update(any());
    }

    @Test
    void changePasswordShouldThrowEntityNotFoundExceptionWhenTrainerDoesNotExist() {
        when(trainerDao.findByUsername("alex.smith"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                trainerService.changePassword(trainerDto, "newPass"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(trainerDao, never()).update(any());
    }

    @Test
    void changePasswordShouldThrowIllegalArgumentExceptionWhenDtoIsNull() {
        Assertions.assertThatThrownBy(() -> trainerService.changePassword(null, "newPass"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainer must not be null");

        verify(trainerDao, never()).update(any());
    }

    @Test
    void changeActiveStatusShouldDoUpdateActiveStatusWhenTrainerExists() {
        when(trainerDao.findByUsername("alex.smith"))
                .thenReturn(Optional.of(trainer));

        trainerService.changeActivationStatus("alex.smith");

        assertAll(
                () -> assertThat(trainer.isActive()).isFalse(),
                () -> assertThat(trainer.getUsername()).isEqualTo("alex.smith")
        );

        verify(trainerDao).update(trainer);
    }

    @Test
    void changeActiveStatusShouldThrowEntityNotFoundExceptionWhenTrainerDoesNotExist() {
        when(trainerDao.findByUsername("alex.smith"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                trainerService.changeActivationStatus("alex.smith"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getNotAssignedTrainersShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        assertThatThrownBy(() ->
                trainerService.getNotAssignedTrainers(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee username must not be null or empty");
    }

    @Test
    void getNotAssignedTrainersShouldThrowIllegalArgumentExceptionWhenUsernameIsBlank() {
        assertThatThrownBy(() ->
                trainerService.getNotAssignedTrainers("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee username must not be null or empty");
    }

    @Test
    void getNotAssignedTrainersShouldThrowNoSuchElementExceptionWhenTraineeDoesNotExist() {
        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                trainerService.getNotAssignedTrainers("john.doe"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void getNotAssignedTrainersShouldReturnAllWhenNoAssigned() {
        trainee.setTrainers(Set.of());

        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));

        Trainer anotherTrainer = new Trainer();
        anotherTrainer.setUsername("trainer1");

        Page<Trainer> trainerPage =
                new PageImpl<>(List.of(trainer, anotherTrainer));

        when(trainerDao.findAll(Pageable.unpaged()))
                .thenReturn(trainerPage);

        when(trainerMapper.toDto(any()))
                .thenReturn(new TrainerDto());

        List<TrainerDto> result =
                trainerService.getNotAssignedTrainers("john.doe");

        assertThat(result).hasSize(2);

        verify(trainerDao).findAll(Pageable.unpaged());
    }

    @Test
    void getNotAssignedTrainersShouldExcludeAlreadyAssignedTrainers() {
        Trainer assignedTrainer = trainer;
        Trainer notAssignedTrainer = new Trainer();
        notAssignedTrainer.setUsername("free.trainer");

        trainee.setTrainers(Set.of(assignedTrainer));

        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));

        Page<Trainer> trainerPage =
                new PageImpl<>(List.of(assignedTrainer, notAssignedTrainer));

        when(trainerDao.findAll(Pageable.unpaged()))
                .thenReturn(trainerPage);

        TrainerDto dto = new TrainerDto();
        when(trainerMapper.toDto(notAssignedTrainer))
                .thenReturn(dto);

        List<TrainerDto> result =
                trainerService.getNotAssignedTrainers("john.doe");

        assertThat(result).hasSize(1);

        verify(trainerMapper).toDto(notAssignedTrainer);
    }
}
