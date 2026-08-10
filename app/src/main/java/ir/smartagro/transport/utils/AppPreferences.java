package ir.smartagro.transport.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * مدیریت تنظیمات امن اپلیکیشن (ایمیل بکاپ، پرچم تغییر رمز و غیره)
 * هیچ credential حساسی در کد هاردکد نمی‌شود.
 */
public class AppPreferences {

    private static final String PREF_NAME = "smart_agro_prefs";

    // کلیدهای ایمیل بکاپ
    public static final String KEY_BACKUP_SENDER = "backup_sender_email";
    public static final String KEY_BACKUP_APP_PASSWORD = "backup_app_password";
    public static final String KEY_BACKUP_RECEIVER = "backup_receiver_email";
    public static final String KEY_BACKUP_ENABLED = "backup_enabled";

    // پرچم‌های امنیتی
    public static final String KEY_FORCE_PASSWORD_CHANGE = "force_password_change";
    public static final String KEY_LAST_USERNAME = "last_username";

    private final SharedPreferences prefs;

    public AppPreferences(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ---------- ایمیل بکاپ ----------
    public void setBackupConfig(String sender, String appPassword, String receiver) {
        prefs.edit()
                .putString(KEY_BACKUP_SENDER, sender != null ? sender.trim() : "")
                .putString(KEY_BACKUP_APP_PASSWORD, appPassword != null ? appPassword.trim() : "")
                .putString(KEY_BACKUP_RECEIVER, receiver != null ? receiver.trim() : "")
                .apply();
    }

    public String getBackupSender() {
        return prefs.getString(KEY_BACKUP_SENDER, "");
    }

    public String getBackupAppPassword() {
        return prefs.getString(KEY_BACKUP_APP_PASSWORD, "");
    }

    public String getBackupReceiver() {
        return prefs.getString(KEY_BACKUP_RECEIVER, "");
    }

    public boolean isBackupConfigValid() {
        String sender = getBackupSender();
        String password = getBackupAppPassword();
        String receiver = getBackupReceiver();
        return !sender.isEmpty()
                && sender.contains("@")
                && !password.isEmpty()
                && !receiver.isEmpty()
                && receiver.contains("@");
    }

    public void setBackupEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BACKUP_ENABLED, enabled).apply();
    }

    public boolean isBackupEnabled() {
        return prefs.getBoolean(KEY_BACKUP_ENABLED, false);
    }

    // ---------- تغییر اجباری رمز ----------
    public void setForcePasswordChange(boolean force) {
        prefs.edit().putBoolean(KEY_FORCE_PASSWORD_CHANGE, force).apply();
    }

    public boolean isForcePasswordChange() {
        return prefs.getBoolean(KEY_FORCE_PASSWORD_CHANGE, false);
    }

    public void setLastUsername(String username) {
        prefs.edit().putString(KEY_LAST_USERNAME, username != null ? username : "").apply();
    }

    public String getLastUsername() {
        return prefs.getString(KEY_LAST_USERNAME, "");
    }

    /** پاک کردن تنظیمات ایمیل (برای امنیت هنگام خروج یا ریست) */
    public void clearBackupCredentials() {
        prefs.edit()
                .remove(KEY_BACKUP_SENDER)
                .remove(KEY_BACKUP_APP_PASSWORD)
                .remove(KEY_BACKUP_RECEIVER)
                .apply();
    }
}
