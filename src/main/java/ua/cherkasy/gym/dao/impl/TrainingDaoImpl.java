package ua.cherkasy.gym.dao.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.Dao;
import ua.cherkasy.gym.dao.TrainingDao;
import ua.cherkasy.gym.entity.Training;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Dao
@Log4j2
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class TrainingDaoImpl implements TrainingDao {
    private final SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public Long save(Training training) {
        getCurrentSession().persist(training);
        getCurrentSession().flush();

        return training.getId();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Training> findById(Long id) {
        return Optional.ofNullable(getCurrentSession().get(Training.class, id));
    }

    @Override
    public List<Training> findAll() {
        return getCurrentSession()
                .createQuery("FROM Training", Training.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Training> findTrainingByTraineeUsernameAndCriteria(String traineeUsername,
                                                                   LocalDate fromDate,
                                                                   LocalDate toDate,
                                                                   String trainerUsername,
                                                                   Long trainingTypeId) {
        StringBuilder query = new StringBuilder(
                "FROM Training t WHERE t.trainee.username = :traineeUsername");

        if (fromDate != null) {
            query.append(" AND t.trainingDate >= :fromDate");
        }
        if (toDate != null) {
            query.append(" AND t.trainingDate <= :toDate");
        }
        if (trainerUsername != null && !trainerUsername.isEmpty()) {
            query.append(" AND t.trainer.username = :trainerUsername");
        }
        if (trainingTypeId != null) {
            query.append(" AND t.trainingType.id = :trainingTypeId");
        }

        Query<Training> finalQuery = getCurrentSession()
                .createQuery(query.toString(), Training.class)
                .setParameter("traineeUsername", traineeUsername);

        if (fromDate != null) {
            finalQuery.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            finalQuery.setParameter("toDate", toDate);
        }
        if (trainerUsername != null && !trainerUsername.isEmpty()) {
            finalQuery.setParameter("trainerUsername", trainerUsername);
        }
        if (trainingTypeId != null) {
            finalQuery.setParameter("trainingTypeId", trainingTypeId);
        }

        return finalQuery.getResultList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Training> findTrainingByTrainerUsernameAndCriteria(String trainerUsername,
                                                                   LocalDate fromDate,
                                                                   LocalDate toDate,
                                                                   String traineeUsername) {
        StringBuilder query = new StringBuilder(
                "FROM Training t WHERE t.trainer.username = :trainerUsername");

        if (fromDate != null) {
            query.append(" AND t.trainingDate >= :fromDate");
        }
        if (toDate != null) {
            query.append(" AND t.trainingDate <= :toDate");
        }
        if (traineeUsername != null && !traineeUsername.isEmpty()) {
            query.append(" AND t.trainee.username = :traineeUsername");
        }

        Query<Training> finalQuery = getCurrentSession()
                .createQuery(query.toString(), Training.class)
                .setParameter("trainerUsername", trainerUsername);

        if (fromDate != null) {
            finalQuery.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            finalQuery.setParameter("toDate", toDate);
        }
        if (traineeUsername != null && !traineeUsername.isEmpty()) {
            finalQuery.setParameter("traineeUsername", traineeUsername);
        }

        return finalQuery.getResultList();
    }
}
