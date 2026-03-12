package ua.cherkasy.gym.service.impl;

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
import ua.cherkasy.gym.dto.TraineeDto;
import ua.cherkasy.gym.entity.Trainee;
import ua.cherkasy.gym.entity.Trainer;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.mapper.TraineeMapper;
import ua.cherkasy.gym.service.CredentialGenerator;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @Mock
    private TraineeMapper traineeMapper;
    @Mock
    private CredentialGenerator credentialGenerator;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    private Trainee trainee;
    private Trainee trainee2;
    private TraineeDto traineeDto;
    private TraineeDto traineeDto2;

    @BeforeEach
    void setUp() {
        trainee = new Trainee();
        trainee.setId(1L);
        trainee.setUsername("john.doe");
        trainee.setPassword("oldPass");
        trainee.setActive(true);

        trainee2 = new Trainee();
        trainee2.setId(2L);
        trainee2.setUsername("mike.johnson");
        trainee2.setPassword("somePass");
        trainee2.setActive(true);

        traineeDto = new TraineeDto();
        traineeDto.setId(1L);
        traineeDto.setUsername("john.doe");
        traineeDto.setPassword("oldPass");

        traineeDto2 = new TraineeDto();
        traineeDto2.setId(2L);
    }

    @Test
    void getByIdShouldReturnTraineeDtoWhenByIdExists() {
        when(traineeDao.findById(1L)).thenReturn(Optional.of(trainee));
        when(traineeMapper.toDto(trainee)).thenReturn(traineeDto);

        TraineeDto result = traineeService.getById(1L);

        assertThat(result).isEqualTo(traineeDto);

        verify(traineeDao).findById(1L);
        verify(traineeMapper).toDto(trainee);
    }

    @Test
    void getByIdShouldThrowExceptionWhenByIdDoesNotExist() {
        when(traineeDao.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.getById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Not found Trainee with ID: " + 1L);

        verify(traineeDao).findById(1L);
        verifyNoInteractions(traineeMapper);
    }

    @Test
    void getByIdShouldThrowIllegalArgumentExceptionWhenIdIsNull() {
        assertThatThrownBy(() -> traineeService.getById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ID must not be null");
    }

    @Test
    void getByUsernameShouldReturnTraineeDtoWhenUsernameExists() {
        when(traineeDao.findByUsername("john.doe")).thenReturn(Optional.of(trainee));
        when(traineeMapper.toDto(trainee)).thenReturn(traineeDto);

        TraineeDto result = traineeService.getByUsername("john.doe");

        assertThat(result).isEqualTo(traineeDto);
    }

    @Test
    void getByUsernameShouldThrowExceptionWhenUsernameDoesNotExist() {
        when(traineeDao.findByUsername("john.doe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.getByUsername("john.doe"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Not found Trainee with username: " + "john.doe");

        verify(traineeDao).findByUsername("john.doe");
        verifyNoInteractions(traineeMapper);
    }

    @Test
    void getByUsernameShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        assertThatThrownBy(() -> traineeService.getByUsername(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username must not be null");
    }

    @Test
    void getAllShouldReturnMappedPage() {
        Pageable pageable = PageRequest.of(0, 2);

        List<Trainee> traineeList = List.of(trainee, trainee2);
        Page<Trainee> traineePage = new PageImpl<>(traineeList, pageable, 2);

        when(traineeDao.findAll(pageable)).thenReturn(traineePage);
        when(traineeMapper.toDto(trainee)).thenReturn(traineeDto);
        when(traineeMapper.toDto(trainee2)).thenReturn(traineeDto2);

        Page<TraineeDto> result = traineeService.getAll(pageable);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getContent())
                        .containsExactly(traineeDto, traineeDto2),
                () -> assertThat(result.getTotalElements()).isEqualTo(2),
                () -> assertThat(result.getNumber()).isZero(),
                () -> assertThat(result.getSize()).isEqualTo(2)
        );

        verify(traineeDao).findAll(pageable);
        verify(traineeMapper).toDto(trainee);
        verify(traineeMapper).toDto(trainee2);
    }

    @Test
    void getAllShouldReturnEmptyPageWhenNoData() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Trainee> emptyPage = Page.empty(pageable);

        when(traineeDao.findAll(pageable)).thenReturn(emptyPage);

        Page<TraineeDto> result = traineeService.getAll(pageable);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result.getContent()).isEmpty(),
                () -> assertThat(result.getTotalElements()).isZero()
        );

        verify(traineeDao).findAll(pageable);
        verifyNoInteractions(traineeMapper);
    }

    @Test
    void createShouldThrowIllegalArgumentExceptionWhenTraineeDtoIsNull() {
        assertThatThrownBy(() -> traineeService.create(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee must not be null");

        verifyNoInteractions(
                traineeMapper,
                traineeDao,
                credentialGenerator
        );
    }

    @Test
    void createShouldReturnCreatedTraineeDtoWhenDataIsValid() {
        when(traineeMapper.toModel(traineeDto)).thenReturn(trainee);
        when(traineeDao.countByUsernameStartingWith("john.doe")).thenReturn(2L);
        when(credentialGenerator.generateUsername(trainee, 2L))
                .thenReturn("john.doe2");
        when(credentialGenerator.generatePassword())
                .thenReturn("newPass");
        when(traineeMapper.toDto(trainee)).thenReturn(traineeDto);

        TraineeDto result = traineeService.create(traineeDto);

        assertAll(
                () -> assertThat(result).isSameAs(traineeDto),
                () -> assertThat(trainee.getUsername()).isEqualTo("john.doe2"),
                () -> assertThat(trainee.getPassword()).isEqualTo("newPass")
        );

        verify(traineeDao).save(trainee);
    }

    @Test
    void updateShouldReturnUpdatedTraineeDtoWhenTraineeExists() {
        Long id = 1L;
        traineeDto.setId(id);

        when(traineeDao.findById(id)).thenReturn(Optional.of(trainee));
        when(traineeMapper.toModel(traineeDto)).thenReturn(trainee);
        when(traineeDao.update(trainee)).thenReturn(trainee);
        when(traineeMapper.toDto(trainee)).thenReturn(traineeDto);

        TraineeDto result = traineeService.update(traineeDto);

        assertThat(result).isSameAs(traineeDto);

        verify(traineeDao).findById(id);
        verify(traineeDao).update(trainee);
    }

    @Test
    void updateShouldThrowIllegalArgumentExceptionWhenTraineeIsNull() {
        assertThatThrownBy(() -> traineeService.update(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee must not be null");
    }

    @Test
    void updateShouldThrowIllegalArgumentExceptionWhenTraineeIdIsNull() {
        traineeDto.setId(null);

        assertThatThrownBy(() -> traineeService.update(traineeDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee ID must not be null");
    }

    @Test
    void updateShouldThrowEntityNotFoundExceptionWhenTraineeDoesNotExist() {
        Long id = 1L;
        traineeDto.setId(id);

        when(traineeDao.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.update(traineeDto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Trainee not found with ID: " + id);

        verify(traineeDao).findById(id);
        verifyNoMoreInteractions(traineeDao);
        verifyNoInteractions(traineeMapper);
    }

    @Test
    void deleteByIdShouldDoDeleteByIdWhenIdIsValid() {
        traineeService.deleteById(5L);

        verify(traineeDao).deleteById(5L);
    }

    @Test
    void deleteByIdShouldThrowIllegalArgumentExceptionWhenIdIsNull() {
        assertThatThrownBy(() -> traineeService.deleteById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ID must not be null");
    }

    @Test
    void changePasswordShouldDoUpdatePasswordWhenOldPasswordMatches() {
        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));

        traineeService.changePassword(traineeDto, "newPass");

        assertThat(trainee.getPassword()).isEqualTo("newPass");
        verify(traineeDao).update(trainee);
    }

    @Test
    void changePasswordShouldThrowIllegalArgumentExceptionWhenOldPasswordDoesNotMatch() {
        traineeDto.setPassword("wrongPass");
        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));

        assertThatThrownBy(() ->
                traineeService.changePassword(traineeDto, "newPass"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid password");

        verify(traineeDao, never()).update(any());
    }

    @Test
    void changePasswordShouldThrowEntityNotFoundExceptionWhenTraineeDoesNotExist() {
        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                traineeService.changePassword(traineeDto, "newPass"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(traineeDao, never()).update(any());
    }

    @Test
    void changePasswordShouldThrowIllegalArgumentExceptionWhenDtoIsNull() {
        assertThatThrownBy(() -> traineeService.changePassword(null, "newPass"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Trainee must not be null");

        verify(traineeDao, never()).update(any());
    }

    @Test
    void changeActivationStatusShouldDoUpdateActiveStatusWhenUserExists() {
        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));

        traineeService.changeActivationStatus("john.doe");

        assertThat(trainee.isActive()).isFalse();
        verify(traineeDao).update(trainee);
    }

    @Test
    void changeActivationStatusShouldThrowEntityNotFoundExceptionWhenUserDoesNotExist() {
        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                traineeService.changeActivationStatus("john.doe"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void deleteByUsernameShouldDoDeleteByUsernameWhenUsernameIsValid() {
        traineeService.deleteByUsername("john.doe");

        verify(traineeDao).deleteByUsername("john.doe");
    }

    @Test
    void deleteByUsernameShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        assertThatThrownBy(() -> traineeService.deleteByUsername(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteByUsernameShouldThrowIllegalArgumentExceptionWhenUsernameIsBlank() {
        assertThatThrownBy(() -> traineeService.deleteByUsername("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateTrainersShouldReturnUpdatedTraineeDtoWhenDataIsValid() {
        Trainer trainer = new Trainer();
        trainer.setId(10L);

        Set<Long> idSet = Set.of(10L);

        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));
        when(trainerDao.findAllById(idSet))
                .thenReturn(List.of(trainer));
        when(traineeDao.update(trainee))
                .thenReturn(trainee);
        when(traineeMapper.toDto(trainee))
                .thenReturn(traineeDto);

        TraineeDto result = traineeService.updateTrainers(
                "john.doe", idSet);

        assertAll(
                () -> assertThat(result).isSameAs(traineeDto),
                () -> assertThat(trainee.getTrainers()).containsExactly(trainer)
        );
    }

    @Test
    void updateTrainersShouldThrowIllegalArgumentExceptionWhenUsernameIsNull() {
        Set<Long> idSet = Set.of(1L);

        assertThatThrownBy(() ->
                traineeService.updateTrainers(null, idSet))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateTrainersShouldThrowIllegalArgumentExceptionWhenUsernameIsBlank() {
        Set<Long> idSet = Set.of(1L);

        assertThatThrownBy(() ->
                traineeService.updateTrainers(" ", idSet))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateTrainersShouldThrowIllegalArgumentExceptionWhenTrainerIdsIsNull() {
        assertThatThrownBy(() ->
                traineeService.updateTrainers("john.doe", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateTrainersShouldThrowEntityNotFoundExceptionWhenTraineeDoesNotExist() {
        Set<Long> idSet = Set.of(1L);

        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                traineeService.updateTrainers("john.doe", idSet))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Trainee username must not be null");
    }

    @Test
    void updateTrainersShouldThrowEntityNotFoundExceptionWhenTrainerDoesNotExist() {
        Set<Long> idSet = Set.of(10L);

        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));
        when(trainerDao.findAllById(idSet))
                .thenReturn(Collections.emptyList());

        assertThatThrownBy(() ->
                traineeService.updateTrainers("john.doe", idSet))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("One or more trainers not found");
    }

    @Test
    void updateTrainersShouldThrowEntityNotFoundExceptionWhenSomeTrainerIdsDoNotExist() {
        Set<Long> idSet = Set.of(10L, 20L);

        Trainer trainer = new Trainer();
        trainer.setId(10L);

        when(traineeDao.findByUsername("john.doe"))
                .thenReturn(Optional.of(trainee));
        when(trainerDao.findAllById(idSet))
                .thenReturn(List.of(trainer));

        assertThatThrownBy(() ->
                traineeService.updateTrainers("john.doe", idSet))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("One or more trainers not found");
    }
}
