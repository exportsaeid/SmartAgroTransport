package ir.smartagro.transport.data.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.data.db.DbContract.Attachments;

public class AttachmentDao {
    private final AppDatabase appDb;

    public AttachmentDao(AppDatabase appDb) {
        this.appDb = appDb;
    }

    public String saveFileToInternalStorage(Context context, Uri uri, String customName, long invoiceId) {
        try {
            File dir = new File(context.getFilesDir(), "invoice_attachments");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String extension = "";
            int dotIndex = customName.lastIndexOf('.');
            if (dotIndex > 0) {
                extension = customName.substring(dotIndex);
            }
            String uniqueFileName = UUID.randomUUID().toString() + extension;
            File destinationFile = new File(dir, uniqueFileName);
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(destinationFile);
            byte[] buffer = new byte[8192];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();
            return destinationFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public long insert(long invoiceId, String fileName, String filePath, String fileType) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Attachments.INVOICE_ID, invoiceId);
        values.put(Attachments.FILE_NAME, fileName);
        values.put(Attachments.FILE_PATH, filePath);
        values.put(Attachments.FILE_TYPE, fileType);
        return db.insert(Attachments.TABLE, null, values);
    }

    public Cursor getByInvoice(long invoiceId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        return db.query(Attachments.TABLE, null, Attachments.INVOICE_ID + "=?",
                new String[]{String.valueOf(invoiceId)}, null, null, Attachments.ID + " DESC");
    }

    public String getLatestPath(long invoiceId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Attachments.TABLE, new String[]{Attachments.FILE_PATH},
                Attachments.INVOICE_ID + "=?", new String[]{String.valueOf(invoiceId)},
                null, null, Attachments.ID + " DESC", "1");
        String path = null;
        if (cursor.moveToFirst()) {
            path = cursor.getString(0);
        }
        cursor.close();
        return path;
    }

    public boolean updateFileName(long attachmentId, String newFileName) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Attachments.FILE_NAME, newFileName);
        int rows = db.update(Attachments.TABLE, values, Attachments.ID + "=?",
                new String[]{String.valueOf(attachmentId)});
        return rows > 0;
    }

    public boolean delete(long attachmentId) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        String filePath = null;
        Cursor cursor = db.query(Attachments.TABLE, new String[]{Attachments.FILE_PATH},
                Attachments.ID + "=?", new String[]{String.valueOf(attachmentId)},
                null, null, null);
        if (cursor.moveToFirst()) {
            filePath = cursor.getString(0);
        }
        cursor.close();
        int rowsDeleted = db.delete(Attachments.TABLE, Attachments.ID + "=?",
                new String[]{String.valueOf(attachmentId)});
        if (rowsDeleted > 0 && filePath != null) {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        }
        return rowsDeleted > 0;
    }

    public boolean deleteAllForInvoice(long invoiceId) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        Cursor cursor = db.query(Attachments.TABLE, new String[]{Attachments.FILE_PATH},
                Attachments.INVOICE_ID + "=?", new String[]{String.valueOf(invoiceId)},
                null, null, null);
        while (cursor.moveToNext()) {
            String filePath = cursor.getString(0);
            if (filePath != null) {
                File file = new File(filePath);
                if (file.exists()) {
                    file.delete();
                }
            }
        }
        cursor.close();
        int rowsDeleted = db.delete(Attachments.TABLE, Attachments.INVOICE_ID + "=?",
                new String[]{String.valueOf(invoiceId)});
        return rowsDeleted > 0;
    }
}
