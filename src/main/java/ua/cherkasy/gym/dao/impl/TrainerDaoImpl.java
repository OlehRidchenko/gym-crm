package ua.cherkasy.gym.dao.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.Dao;
import ua.cherkasy.gym.dao.TrainerDao;
import ua.cherkasy.gym.entity.Trainer;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Dao
@Log4j2
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class TrainerDaoImpl implements TrainerDao {
    private final SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public Long save(Trainer entity) {
        getCurrentSession().persist(entity);
        getCurrentSession().flush();

        return entity.getId();
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Trainer> findById(Long id) {
        return Optional.ofNullable(getCurrentSession().get(Trainer.class, id));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Trainer> findAll(Pageable pageable) {
        Long count = getCurrentSession()
                .createQuery("SELECT COUNT(t) FROM Trainer t", Long.class)
                .getSingleResult();

        if (count == 0) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }

        Query<Trainer> query = getCurrentSession()
                .createQuery("SELECT t FROM Trainer t", Trainer.class);

        if (pageable.isPaged()) {
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }

        List<Trainer> trainers = query.getResultList();

        if (!trainers.isEmpty()) {
            getCurrentSession()
                    .createQuery("SELECT DISTINCT t FROM Trainer t JOIN FETCH t.trainees WHERE t IN :trainers", Trainer.class)
                    .setParameter("trainers", trainers)
                    .getResultList();
        }

        return new PageImpl<>(trainers, pageable, count);
    }

    @Override
    public Trainer update(Trainer entity) {
        return getCurrentSession().merge(entity);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Trainer> findByUsername(String username) {
        return getCurrentSession()
                .createQuery("FROM Trainer t WHERE t.username = :username", Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Transactional(readOnly = true)
    @Override
    public long countByUsernameStartingWith(String usernamePrefix) {
        return getCurrentSession()
                .createQuery(
                        "SELECT COUNT(t) FROM Trainer t WHERE t.username LIKE :prefix",
                        Long.class
                )
                .setParameter("prefix", usernamePrefix + "%")
                .uniqueResult();
    }

    @Override
    public List<Trainer> findAllById(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        return getCurrentSession().createQuery("FROM Trainer t WHERE t.id IN :ids", Trainer.class)
                .setParameter("ids", ids)
                .list();
    }
}
