package ir.smartagro.transport.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.mindrot.jbcrypt.BCrypt;

import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.data.db.DbContract.Users;

/**
 * دسترسی به کاربران و احراز هویت
 */
public class UserDao {

    private final AppDatabase appDb;

    public UserDao(AppDatabase appDb) {
        this.appDb = appDb;
    }

    public boolean register(String username, String password, String role) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Users.USERNAME, username);
        values.put(Users.PASSWORD, BCrypt.hashpw(password, BCrypt.gensalt()));
        values.put(Users.ROLE, role);
        long id = db.insert(Users.TABLE, null, values);
        return id != -1;
    }

    /**
     * @return نقش کاربر در صورت موفقیت، در غیر این صورت null
     */
    public String login(String username, String password) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Users.TABLE,
                new String[]{Users.PASSWORD, Users.ROLE},
                Users.USERNAME + "=?",
                new String[]{username}, null, null, null);
        String role = null;
        if (cursor.moveToFirst()) {
            String hash = cursor.getString(0);
            if (BCrypt.checkpw(password, hash)) {
                role = cursor.getString(1);
            }
        }
        cursor.close();
        return role;
    }

    public boolean isUsingDefaultPassword(String username) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Users.TABLE, new String[]{Users.PASSWORD},
                Users.USERNAME + "=?", new String[]{username}, null, null, null);
        boolean isDefault = false;
        if (cursor.moveToFirst()) {
            String hash = cursor.getString(0);
            isDefault = BCrypt.checkpw("123", hash);
        }
        cursor.close();
        return isDefault;
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        String role = login(username, oldPassword);
        if (role == null) return false;
        return forceSetNewPassword(username, newPassword);
    }

    public boolean forceSetNewPassword(String username, String newPassword) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Users.PASSWORD, BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        int rows = db.update(Users.TABLE, values, Users.USERNAME + "=?", new String[]{username});
        return rows > 0;
    }
}
