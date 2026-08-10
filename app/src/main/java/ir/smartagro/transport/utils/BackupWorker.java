package ir.smartagro.transport.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

/**
 * Worker بکاپ خودکار.
 * هیچ credentialی در کد هاردکد نشده — همه از AppPreferences خوانده می‌شود.
 */
public class BackupWorker extends Worker {

    private static final String TAG = "BackupWorker";
    private static final String DB_NAME = "invoice_db";
    private static final String ATTACHMENTS_FOLDER = "invoice_attachments";
    private static final String CHANNEL_ID = "backup_channel";

    public BackupWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppPreferences prefs = new AppPreferences(getApplicationContext());

        if (!prefs.isBackupEnabled()) {
            Log.i(TAG, "Backup disabled by user");
            return Result.success();
        }

        if (!prefs.isBackupConfigValid()) {
            showNotification("بکاپ ناموفق", "تنظیمات ایمیل بکاپ کامل نیست. از منوی تنظیمات تکمیل کنید.");
            Log.w(TAG, "Backup email config incomplete");
            return Result.failure();
        }

        try {
            File dbFile = getApplicationContext().getDatabasePath(DB_NAME);

            if (dbFile == null || !dbFile.exists()) {
                showNotification("خطا در بکاپ", "دیتابیس پیدا نشد");
                return Result.retry();
            }

            File zipFile = new File(getApplicationContext().getCacheDir(),
                    "backup_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".zip");

            createFullBackupZip(dbFile, zipFile);
            sendEmail(zipFile, prefs);

            if (zipFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                zipFile.delete();
            }

            showNotification("بکاپ موفق", "بکاپ کامل با موفقیت ایمیل شد");
            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "Backup failed", e);
            showNotification("خطا در بکاپ", "خطا: " + (e.getMessage() != null ? e.getMessage() : "نامشخص"));
            return Result.retry();
        }
    }

    private void createFullBackupZip(File dbFile, File zipFile) throws Exception {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            addFileToZip(zos, dbFile, "database/" + dbFile.getName());

            File wal = new File(dbFile.getAbsolutePath() + "-wal");
            File shm = new File(dbFile.getAbsolutePath() + "-shm");
            if (wal.exists()) addFileToZip(zos, wal, "database/" + wal.getName());
            if (shm.exists()) addFileToZip(zos, shm, "database/" + shm.getName());

            File attachmentsDir = new File(getApplicationContext().getFilesDir(), ATTACHMENTS_FOLDER);
            if (attachmentsDir.exists() && attachmentsDir.isDirectory()) {
                addDirectoryToZip(zos, attachmentsDir, "attachments");
            }
        }
    }

    private void addFileToZip(ZipOutputStream zos, File file, String entryName) throws Exception {
        ZipEntry entry = new ZipEntry(entryName);
        zos.putNextEntry(entry);
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = fis.read(buffer)) > 0) {
                zos.write(buffer, 0, len);
            }
        }
        zos.closeEntry();
    }

    private void addDirectoryToZip(ZipOutputStream zos, File dir, String basePath) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.isDirectory()) {
                addDirectoryToZip(zos, file, basePath + "/" + file.getName());
            } else {
                addFileToZip(zos, file, basePath + "/" + file.getName());
            }
        }
    }

    private void sendEmail(File attachment, AppPreferences prefs) throws MessagingException {
        final String sender = prefs.getBackupSender();
        final String appPassword = prefs.getBackupAppPassword();
        final String receiver = prefs.getBackupReceiver();

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sender, appPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(receiver));

        String fileName = attachment.getName();
        message.setSubject("📦 بکاپ خودکار SmartAgroTransport - " + fileName);

        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(
                "سلام،\n\n" +
                "فایل بکاپ کامل اپلیکیشن SmartAgroTransport پیوست شده است.\n" +
                "این بکاپ شامل:\n" +
                "✅ فایل دیتابیس (invoice_db)\n" +
                "✅ فایل‌های همراه دیتابیس\n" +
                "✅ تمام فایل‌های پیوست فاکتورها\n\n" +
                "تاریخ بکاپ: " + new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault()).format(new Date()) + "\n" +
                "نام فایل: " + fileName + "\n\n" +
                "با تشکر\n" +
                "(این ایمیل به‌صورت خودکار ارسال شده است)"
        );

        MimeBodyPart filePart = new MimeBodyPart();
        try {
            filePart.attachFile(attachment);
        } catch (Exception e) {
            throw new MessagingException("خطا در افزودن فایل به ایمیل: " + e.getMessage());
        }

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(filePart);
        message.setContent(multipart);

        Transport.send(message);
    }

    private void showNotification(String title, String message) {
        NotificationManager nm = (NotificationManager)
                getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "بکاپ خودکار", NotificationManager.IMPORTANCE_DEFAULT);
            nm.createNotificationChannel(ch);
        }

        NotificationCompat.Builder b = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        nm.notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE), b.build());
    }
}
