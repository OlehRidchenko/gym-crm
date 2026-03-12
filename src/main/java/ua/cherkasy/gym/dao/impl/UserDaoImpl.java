package ua.cherkasy.gym.dao.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.Dao;
import ua.cherkasy.gym.dao.UserDao;
import ua.cherkasy.gym.entity.User;

import java.util.Optional;

@Dao
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class UserDaoImpl implements UserDao {
    private final SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public User update(User entity) {
        return getCurrentSession().merge(entity);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return getCurrentSession()
                .createQuery("FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }
}
