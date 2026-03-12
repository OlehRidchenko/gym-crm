package ua.cherkasy.gym.dao.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.AuthenticationDao;
import ua.cherkasy.gym.dao.Dao;

@Dao
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class AuthenticationDaoImpl implements AuthenticationDao {
    private final SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public boolean authenticate(String username, String password) {
        return getCurrentSession()
                .createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username AND u.password = :password",
                        Long.class)
                .setParameter("username", username)
                .setParameter("password", password)
                .getSingleResult() > 0;
    }
}
