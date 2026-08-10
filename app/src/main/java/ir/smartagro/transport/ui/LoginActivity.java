package ir.smartagro.transport.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import ir.smartagro.transport.R;
import ir.smartagro.transport.data.repository.AuthRepository;
import ir.smartagro.transport.utils.AppPreferences;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private TextView tvError;
    private Button btnLogin;

    private AuthRepository authRepository;
    private AppPreferences prefs;

    private Executor executor;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        btnLogin = findViewById(R.id.btnLogin);

        authRepository = new AuthRepository(this);
        prefs = new AppPreferences(this);

        executor = ContextCompat.getMainExecutor(this);

        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    showManualLoginFields();
                    return;
                }
                showError("خطا در اثر انگشت: " + errString);
                showManualLoginFields();
            }

            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                // ورود با اثر انگشت — اگر قبلاً با رمز پیش‌فرض وارد شده، همچنان اجبار تغییر
                String lastUser = prefs.getLastUsername();
                if (lastUser.isEmpty()) lastUser = "admin";
                if (authRepository.isUsingDefaultPassword(lastUser) || prefs.isForcePasswordChange()) {
                    showForceChangePasswordDialog(lastUser);
                } else {
                    goToMainScreen();
                }
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("ورود با اثر انگشت")
                .setSubtitle("انگشت خود را روی حسگر قرار دهید")
                .setNegativeButtonText("استفاده از نام کاربری و رمز عبور")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();

        checkBiometricAvailability();
        btnLogin.setOnClickListener(v -> attemptManualLogin());
    }

    private void checkBiometricAvailability() {
        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG);

        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
            biometricPrompt.authenticate(promptInfo);
        } else {
            showManualLoginFields();
            Toast.makeText(this, "اثر انگشت در دسترس نیست. از نام کاربری و رمز عبور استفاده کنید", Toast.LENGTH_LONG).show();
        }
    }

    private void showManualLoginFields() {
        if (btnLogin != null) btnLogin.setVisibility(View.VISIBLE);
        if (tvError != null) tvError.setVisibility(View.GONE);
    }

    private void attemptManualLogin() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (username.isEmpty() || password.isEmpty()) {
            showError("نام کاربری و رمز عبور را وارد کنید");
            return;
        }

        String role = authRepository.login(username, password);

        if (role != null) {
            prefs.setLastUsername(username);
            Toast.makeText(this, "ورود موفق! خوش آمدید (" + role + ")", Toast.LENGTH_SHORT).show();

            // اگر رمز پیش‌فرض "123" است یا پرچم اجبار فعال است → تغییر اجباری
            if (authRepository.isUsingDefaultPassword(username) || prefs.isForcePasswordChange()) {
                showForceChangePasswordDialog(username);
            } else {
                goToMainScreen();
            }
        } else {
            showError("نام کاربری یا رمز عبور اشتباه است");
        }
    }

    /**
     * دیالوگ اجباری تغییر رمز عبور (پس از ورود با رمز پیش‌فرض)
     */
    private void showForceChangePasswordDialog(final String username) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 8);

        final EditText etNew = new EditText(this);
        etNew.setHint("رمز عبور جدید (حداقل ۶ کاراکتر)");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNew);

        final EditText etConfirm = new EditText(this);
        etConfirm.setHint("تکرار رمز عبور جدید");
        etConfirm.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etConfirm);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("⚠️ تغییر اجباری رمز عبور")
                .setMessage("رمز عبور فعلی شما پیش‌فرض یا ناامن است.\nبرای امنیت، لطفاً رمز جدیدی انتخاب کنید.")
                .setView(layout)
                .setCancelable(false)
                .setPositiveButton("ذخیره", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String newPass = etNew.getText().toString().trim();
                String confirm = etConfirm.getText().toString().trim();

                if (newPass.length() < 6) {
                    etNew.setError("حداقل ۶ کاراکتر");
                    return;
                }
                if (!newPass.equals(confirm)) {
                    etConfirm.setError("رمزها یکسان نیستند");
                    return;
                }
                if ("123".equals(newPass) || "admin".equalsIgnoreCase(newPass)) {
                    etNew.setError("رمز ضعیف است. رمز قوی‌تری انتخاب کنید");
                    return;
                }

                boolean ok = authRepository.forceSetNewPassword(username, newPass);
                if (ok) {
                    prefs.setForcePasswordChange(false);
                    Toast.makeText(LoginActivity.this, "رمز عبور با موفقیت تغییر کرد", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    goToMainScreen();
                } else {
                    Toast.makeText(LoginActivity.this, "خطا در ذخیره رمز جدید", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void goToMainScreen() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void showError(String message) {
        if (tvError != null) {
            tvError.setText(message);
            tvError.setVisibility(View.VISIBLE);
        }
    }
}
