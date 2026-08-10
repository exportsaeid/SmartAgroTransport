package ir.smartagro.transport.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ibm.icu.util.PersianCalendar;

import java.util.ArrayList;
import java.util.List;

import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.data.db.DbContract.Invoices;
import ir.smartagro.transport.data.db.DbContract.Items;
import ir.smartagro.transport.data.db.DbContract.Shipments;
import ir.smartagro.transport.model.Invoice;
import ir.smartagro.transport.model.InvoiceItem;

/**
 * دسترسی به دادهٔ فاکتور و آیتم‌ها
 */
public class InvoiceDao {

    private final AppDatabase appDb;

    public InvoiceDao(AppDatabase appDb) {
        this.appDb = appDb;
    }

    public boolean hasShipment(long invoiceId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Shipments.TABLE, new String[]{Shipments.ID},
                Shipments.INVOICE_ID + "=?", new String[]{String.valueOf(invoiceId)},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String generateInvoiceNumber() {
        PersianCalendar persianCalendar = new PersianCalendar();
        int persianYear = persianCalendar.get(PersianCalendar.YEAR);
        String prefix = String.valueOf(persianYear);

        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + Invoices.NUMBER + " FROM " + Invoices.TABLE +
                        " WHERE " + Invoices.NUMBER + " LIKE ? ORDER BY " + Invoices.ID + " DESC LIMIT 1",
                new String[]{prefix + "%"});

        int nextSeq = 1;
        if (cursor.moveToFirst()) {
            String lastNumber = cursor.getString(0);
            String lastSeqStr = lastNumber.substring(prefix.length());
            try {
                nextSeq = Integer.parseInt(lastSeqStr) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = 1;
            }
        }
        cursor.close();
        return prefix + String.format("%04d", nextSeq);
    }

    public long insert(Invoice invoice) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(Invoices.CUSTOMER_NAME, invoice.getCustomerName());
            values.put(Invoices.CUSTOMER_PHONE, invoice.getCustomerPhone());
            values.put(Invoices.DATE, invoice.getDate());
            values.put(Invoices.TOTAL_AMOUNT, invoice.getGrandTotal());
            values.put(Invoices.LOAD_STATUS, 0);
            String invoiceNumber = generateInvoiceNumber();
            invoice.setInvoiceNumber(invoiceNumber);
            values.put(Invoices.NUMBER, invoiceNumber);
            long invoiceId = db.insert(Invoices.TABLE, null, values);
            invoice.setId(invoiceId);
            if (invoice.getItems() != null) {
                for (InvoiceItem item : invoice.getItems()) {
                    insertItem(db, item, invoiceId);
                }
            }
            db.setTransactionSuccessful();
            return invoiceId;
        } finally {
            db.endTransaction();
        }
    }

    private void insertItem(SQLiteDatabase db, InvoiceItem item, long invoiceId) {
        ContentValues itemValues = new ContentValues();
        itemValues.put(Items.INVOICE_ID, invoiceId);
        itemValues.put(Items.PRODUCT_NAME, item.getProductName());
        itemValues.put(Items.WEIGHT, item.getWeight());
        itemValues.put(Items.UNIT_PRICE, item.getUnitPrice());
        itemValues.put(Items.NAME, item.getName());
        itemValues.put(Items.MOBILE, item.getMobile());
        itemValues.put(Items.ADDRESS, item.getAddress());
        itemValues.put(Items.NOTES, item.getNotes());
        db.insert(Items.TABLE, null, itemValues);
    }

    public long addInvoiceItem(InvoiceItem item, long invoiceId) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        insertItem(db, item, invoiceId);
        return invoiceId;
    }

    public List<InvoiceItem> getItemsByInvoiceId(long invoiceId) {
        List<InvoiceItem> items = new ArrayList<>();
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Items.TABLE, null, Items.INVOICE_ID + "=?",
                new String[]{String.valueOf(invoiceId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                InvoiceItem item = new InvoiceItem(
                        cursor.getString(cursor.getColumnIndexOrThrow(Items.PRODUCT_NAME)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(Items.WEIGHT)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(Items.UNIT_PRICE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Items.NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Items.MOBILE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Items.ADDRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Items.NOTES))
                );
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    private Invoice cursorToInvoice(Cursor cursor, boolean withItems) {
        Invoice invoice = new Invoice();
        invoice.setId(cursor.getLong(cursor.getColumnIndexOrThrow(Invoices.ID)));
        invoice.setInvoiceNumber(cursor.getString(cursor.getColumnIndexOrThrow(Invoices.NUMBER)));
        invoice.setCustomerName(cursor.getString(cursor.getColumnIndexOrThrow(Invoices.CUSTOMER_NAME)));
        invoice.setCustomerPhone(cursor.getString(cursor.getColumnIndexOrThrow(Invoices.CUSTOMER_PHONE)));
        invoice.setDate(cursor.getString(cursor.getColumnIndexOrThrow(Invoices.DATE)));
        invoice.setGrandTotal(cursor.getLong(cursor.getColumnIndexOrThrow(Invoices.TOTAL_AMOUNT)));
        if (withItems) {
            invoice.setItems(getItemsByInvoiceId(invoice.getId()));
        }
        return invoice;
    }

    public List<Invoice> getAll() {
        List<Invoice> list = new ArrayList<>();
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Invoices.TABLE, null, null, null, null, null, Invoices.DATE + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToInvoice(cursor, true));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Invoice> getReadyInvoices() {
        List<Invoice> list = new ArrayList<>();
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Invoices.TABLE, null,
                Invoices.LOAD_STATUS + " = 0 OR " + Invoices.LOAD_STATUS + " IS NULL",
                null, null, null, Invoices.DATE + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToInvoice(cursor, true));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Invoice getById(long invoiceId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Invoices.TABLE, null, Invoices.ID + "=?",
                new String[]{String.valueOf(invoiceId)}, null, null, null);
        Invoice invoice = null;
        if (cursor.moveToFirst()) {
            invoice = cursorToInvoice(cursor, true);
        }
        cursor.close();
        return invoice;
    }

    public void update(Invoice invoice) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(Invoices.CUSTOMER_NAME, invoice.getCustomerName());
            values.put(Invoices.CUSTOMER_PHONE, invoice.getCustomerPhone());
            values.put(Invoices.DATE, invoice.getDate());
            values.put(Invoices.TOTAL_AMOUNT, invoice.getGrandTotal());
            db.update(Invoices.TABLE, values, Invoices.ID + "=?",
                    new String[]{String.valueOf(invoice.getId())});
            db.delete(Items.TABLE, Items.INVOICE_ID + "=?",
                    new String[]{String.valueOf(invoice.getId())});
            if (invoice.getItems() != null) {
                for (InvoiceItem item : invoice.getItems()) {
                    insertItem(db, item, invoice.getId());
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void delete(long invoiceId) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        db.delete(Items.TABLE, Items.INVOICE_ID + "=?", new String[]{String.valueOf(invoiceId)});
        db.delete(Invoices.TABLE, Invoices.ID + "=?", new String[]{String.valueOf(invoiceId)});
    }

    public void updateLoadStatus(long invoiceId, int status) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Invoices.LOAD_STATUS, status);
        db.update(Invoices.TABLE, values, Invoices.ID + "=?", new String[]{String.valueOf(invoiceId)});
    }

    public long getTotalById(long invoiceId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Invoices.TABLE, new String[]{Invoices.TOTAL_AMOUNT},
                Invoices.ID + "=?", new String[]{String.valueOf(invoiceId)}, null, null, null);
        long total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getLong(0);
        }
        cursor.close();
        return total;
    }
}
