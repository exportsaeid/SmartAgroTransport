package ir.smartagro.transport.data.repository;

import android.content.Context;

import ir.smartagro.transport.data.dao.UserDao;
import ir.smartagro.transport.data.db.AppDatabase;

/**
 * لایهٔ Repository برای احراز هویت
 */
public class AuthRepository {

    private final UserDao userDao;

    public AuthRepository(Context context) {
        this.userDao = new UserDao(AppDatabase.getInstance(context));
    }

    public String login(String username, String password) {
        return userDao.login(username, password);
    }

    public boolean register(String username, String password, String role) {
        return userDao.register(username, password, role);
    }

    public boolean isUsingDefaultPassword(String username) {
        return userDao.isUsingDefaultPassword(username);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        return userDao.changePassword(username, oldPassword, newPassword);
    }

    public boolean forceSetNewPassword(String username, String newPassword) {
        return userDao.forceSetNewPassword(username, newPassword);
    }
}
