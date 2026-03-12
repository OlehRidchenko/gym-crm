package ua.cherkasy.gym.dao.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.Dao;
import ua.cherkasy.gym.dao.TraineeDao;
import ua.cherkasy.gym.entity.Trainee;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Dao
@Log4j2
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class TraineeDaoImpl implements TraineeDao {
    private final SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public Long save(Trainee entity) {
        getCurrentSession().persist(entity);
        getCurrentSession().flush();

        return entity.getId();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Trainee> findById(Long id) {
        return Optional.ofNullable(getCurrentSession().get(Trainee.class, id));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Trainee> findAll(Pageable pageable) {
        Long count = getCurrentSession()
                .createQuery("SELECT COUNT(t) FROM Trainee t", Long.class)
                .getSingleResult();

        if (count == 0) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }

        List<Trainee> trainees = getCurrentSession()
                .createQuery("SELECT t FROM Trainee t", Trainee.class)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        if (!trainees.isEmpty()) {
            getCurrentSession()
                    .createQuery("SELECT t FROM Trainee t JOIN FETCH t.trainers WHERE t IN :trainees", Trainee.class)
                    .setParameter("trainees", trainees)
                    .getResultList();
        }

        return new PageImpl<>(trainees, pageable, count);
    }

    @Override
    public Trainee update(Trainee entity) {
        return getCurrentSession().merge(entity);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Trainee> findByUsername(String username) {
        return getCurrentSession()
                .createQuery("FROM Trainee t LEFT JOIN FETCH t.trainers WHERE t.username = :username", Trainee.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Transactional(readOnly = true)
    @Override
    public long countByUsernameStartingWith(String usernamePrefix) {
        return getCurrentSession()
                .createQuery(
                        "SELECT COUNT(t) FROM Trainee t WHERE t.username LIKE :prefix",
                        Long.class
                )
                .setParameter("prefix", usernamePrefix + "%")
                .uniqueResult();
    }

    @Override
    public void deleteById(Long id) {
        Trainee trainee = getCurrentSession().get(Trainee.class, id);
        getCurrentSession().remove(trainee);
    }

    @Override
    public void deleteByUsername(String username) {
        Trainee trainee = getCurrentSession()
                .createQuery(
                        "FROM Trainee t WHERE t.username = :username",
                        Trainee.class
                )
                .setParameter("username", username)
                .uniqueResult();

        if (trainee != null) {
            getCurrentSession().remove(trainee);
        }
    }
}
