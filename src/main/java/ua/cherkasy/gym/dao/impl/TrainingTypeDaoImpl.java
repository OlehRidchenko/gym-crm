package ua.cherkasy.gym.dao.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.Dao;
import ua.cherkasy.gym.dao.TrainingTypeDao;
import ua.cherkasy.gym.entity.TrainingType;

import java.util.List;
import java.util.Optional;

@Dao
@Log4j2
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class TrainingTypeDaoImpl implements TrainingTypeDao {
    private final SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<TrainingType> findById(Long id) {
        return Optional.ofNullable(getCurrentSession().get(TrainingType.class, id));
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<TrainingType> findByType(String typeName) {
        return getCurrentSession()
                .createQuery("FROM TrainingType WHERE typeName = :name", TrainingType.class)
                .setParameter("name", typeName)
                .uniqueResultOptional();

    }

    @Transactional(readOnly = true)
    @Override
    public List<TrainingType> findAll() {
        return getCurrentSession()
                .createQuery("FROM TrainingType ", TrainingType.class)
                .getResultList();
    }
}
