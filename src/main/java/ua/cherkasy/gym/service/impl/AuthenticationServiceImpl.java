package ua.cherkasy.gym.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.cherkasy.gym.dao.AuthenticationDao;
import ua.cherkasy.gym.dao.UserDao;
import ua.cherkasy.gym.entity.User;
import ua.cherkasy.gym.exception.EntityNotFoundException;
import ua.cherkasy.gym.service.AuthenticationService;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {
    private final AuthenticationDao authenticationDao;
    private final UserDao userDao;

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password must not be null");
        }

        return authenticationDao.authenticate(username, password);
    }

    @Override
    public void changePassword(String username, String oldPass, String newPass) {
        User user = userDao.findByUsername(username)
                .orElseThrow(
                        () -> new EntityNotFoundException("User not found"));

        user.setPassword(newPass);
        userDao.update(user);
    }
}
