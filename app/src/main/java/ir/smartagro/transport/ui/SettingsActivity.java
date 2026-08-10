package ir.smartagro.transport.ui;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import ir.smartagro.transport.R;
import ir.smartagro.transport.data.repository.AppRepository;
import ir.smartagro.transport.utils.AppPreferences;

public class SettingsActivity extends AppCompatActivity {

    private static final String PHONE_NUMBER = "989010388244";
    private static final String WHATSAPP_NUMBER = "989010388244";
    private static final String EMAIL_ADDRESS = "nobarexport@gmail.com";

    private AppPreferences prefs;
    private AppRepository dbHelper;
    private TextView tvBackupStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new AppPreferences(this);
        dbHelper = AppRepository.getInstance(this);

        initViews();
        updateBackupStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBackupStatus();
    }

    private void initViews() {
        // دکمه برگشت
        ImageView backButton = findViewById(R.id.backButtonSettings);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        // دکمه تنظیمات ایمیل بکاپ
        Button btnBackup = findViewById(R.id.btnBackupEmailSettings);
        if (btnBackup != null) {
            btnBackup.setOnClickListener(v -> showBackupConfigDialog());
        }

        // دکمه تغییر رمز
        Button btnPwd = findViewById(R.id.btnChangePassword);
        if (btnPwd != null) {
            btnPwd.setOnClickListener(v -> showChangePasswordDialog());
        }

        tvBackupStatus = findViewById(R.id.tvBackupStatus);

        // پشتیبانی
        ImageView imgWhatsapp = findViewById(R.id.imgWhatsapp);
        if (imgWhatsapp != null) {
            imgWhatsapp.setOnClickListener(v -> openWhatsapp());
        }

        TextView tvSupportText = findViewById(R.id.tvSupportText);
        if (tvSupportText != null) {
            tvSupportText.setOnClickListener(v -> openWhatsapp());
        }

        TextView tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        if (tvPhoneNumber != null) {
            tvPhoneNumber.setOnClickListener(v -> makePhoneCall());
        }

        TextView tvEmail = findViewById(R.id.tvEmail);
        if (tvEmail != null) {
            tvEmail.setOnClickListener(v -> sendEmail());
        }
    }

    private void updateBackupStatus() {
        if (tvBackupStatus == null) return;
        if (prefs.isBackupEnabled() && prefs.isBackupConfigValid()) {
            tvBackupStatus.setText("✅ بکاپ فعال — ایمیل تنظیم شده");
            tvBackupStatus.setTextColor(0xFF2E7D32);
        } else if (prefs.isBackupConfigValid()) {
            tvBackupStatus.setText("⚠️ تنظیمات ایمیل کامل است ولی بکاپ غیرفعال");
            tvBackupStatus.setTextColor(0xFFF57C00);
        } else {
            tvBackupStatus.setText("❌ تنظیمات ایمیل بکاپ هنوز کامل نشده");
            tvBackupStatus.setTextColor(0xFFC62828);
        }
    }

    private void showBackupConfigDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad / 2, pad, pad / 2);

        final EditText etS = new EditText(this);
        etS.setHint("ایمیل فرستنده (Gmail)");
        etS.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etS.setText(prefs.getBackupSender());
        layout.addView(etS);

        final EditText etP = new EditText(this);
        etP.setHint("App Password جیمیل (۱۶ کاراکتر)");
        etP.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etP.setText(prefs.getBackupAppPassword());
        layout.addView(etP);

        final EditText etR = new EditText(this);
        etR.setHint("ایمیل گیرنده بکاپ");
        etR.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etR.setText(prefs.getBackupReceiver());
        layout.addView(etR);

        final android.widget.CheckBox cbEnabled = new android.widget.CheckBox(this);
        cbEnabled.setText("فعال‌سازی بکاپ خودکار روزانه");
        cbEnabled.setChecked(prefs.isBackupEnabled());
        layout.addView(cbEnabled);

        TextView help = new TextView(this);
        help.setText("\nراهنما:\n۱. وارد حساب Google شوید\n۲. Security → 2-Step Verification را فعال کنید\n۳. App passwords بسازید و رمز ۱۶ رقمی را اینجا وارد کنید");
        help.setTextSize(12);
        help.setTextColor(0xFF666666);
        layout.addView(help);

        new AlertDialog.Builder(this)
                .setTitle("📧 تنظیمات ایمیل بکاپ")
                .setView(layout)
                .setPositiveButton("ذخیره", (d, w) -> {
                    prefs.setBackupConfig(
                            etS.getText().toString().trim(),
                            etP.getText().toString().trim(),
                            etR.getText().toString().trim()
                    );
                    boolean en = cbEnabled.isChecked();
                    prefs.setBackupEnabled(en);
                    if (en && !prefs.isBackupConfigValid()) {
                        prefs.setBackupEnabled(false);
                        Toast.makeText(this, "تنظیمات ناقص است — بکاپ غیرفعال شد", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "✅ ذخیره شد", Toast.LENGTH_SHORT).show();
                    }
                    updateBackupStatus();
                })
                .setNegativeButton("انصراف", null)
                .setNeutralButton("پاک کردن", (d, w) -> {
                    prefs.clearBackupCredentials();
                    prefs.setBackupEnabled(false);
                    Toast.makeText(this, "تنظیمات ایمیل پاک شد", Toast.LENGTH_SHORT).show();
                    updateBackupStatus();
                })
                .show();
    }

    private void showChangePasswordDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad / 2, pad, pad / 2);

        final EditText etUser = new EditText(this);
        etUser.setHint("نام کاربری");
        String last = prefs.getLastUsername();
        etUser.setText(last.isEmpty() ? "admin" : last);
        layout.addView(etUser);

        final EditText etOld = new EditText(this);
        etOld.setHint("رمز فعلی");
        etOld.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etOld);

        final EditText etNew = new EditText(this);
        etNew.setHint("رمز جدید (حداقل ۶ کاراکتر)");
        etNew.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNew);

        final EditText etConfirm = new EditText(this);
        etConfirm.setHint("تکرار رمز جدید");
        etConfirm.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etConfirm);

        new AlertDialog.Builder(this)
                .setTitle("🔑 تغییر رمز عبور")
                .setView(layout)
                .setPositiveButton("ذخیره", (d, w) -> {
                    String user = etUser.getText().toString().trim();
                    String oldP = etOld.getText().toString().trim();
                    String newP = etNew.getText().toString().trim();
                    String conf = etConfirm.getText().toString().trim();

                    if (newP.length() < 6) {
                        Toast.makeText(this, "رمز جدید باید حداقل ۶ کاراکتر باشد", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!newP.equals(conf)) {
                        Toast.makeText(this, "رمز جدید و تکرار آن یکسان نیستند", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if ("123".equals(newP)) {
                        Toast.makeText(this, "رمز ضعیف است. رمز قوی‌تری انتخاب کنید", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean ok = dbHelper.changePassword(user, oldP, newP);
                    if (ok) {
                        prefs.setForcePasswordChange(false);
                        Toast.makeText(this, "✅ رمز عبور با موفقیت تغییر کرد", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "رمز فعلی اشتباه است یا کاربر یافت نشد", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void openWhatsapp() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://wa.me/" + WHATSAPP_NUMBER));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "واتساپ نصب نیست یا خطایی رخ داد", Toast.LENGTH_SHORT).show();
        }
    }

    private void makePhoneCall() {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:+" + PHONE_NUMBER));
        startActivity(intent);
    }

    private void sendEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + EMAIL_ADDRESS));
        intent.putExtra(Intent.EXTRA_SUBJECT, "پشتیبانی SmartAgroTransport");
        try {
            startActivity(Intent.createChooser(intent, "ارسال ایمیل"));
        } catch (Exception e) {
            Toast.makeText(this, "برنامه ایمیل یافت نشد", Toast.LENGTH_SHORT).show();
        }
    }
}
