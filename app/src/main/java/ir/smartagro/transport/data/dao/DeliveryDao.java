package ir.smartagro.transport.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.data.db.DbContract;
import ir.smartagro.transport.model.BuyerDelivery;

public class DeliveryDao {
    private final AppDatabase appDb;

    public DeliveryDao(AppDatabase appDb) {
        this.appDb = appDb;
    }

    public long insert(BuyerDelivery delivery) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DbContract.BuyerDelivery.SHIPMENT_ID, delivery.getShipmentId());
        values.put(DbContract.BuyerDelivery.BUYER_NAME, delivery.getBuyerName());
        values.put(DbContract.BuyerDelivery.BUYER_PHONE, delivery.getBuyerPhone());
        values.put(DbContract.BuyerDelivery.HAJRA_NUMBER, delivery.getHajraNumber());
        values.put(DbContract.BuyerDelivery.DELIVERY_DATE, delivery.getDeliveryDate());
        values.put(DbContract.BuyerDelivery.RECEIVED_AMOUNT, delivery.getReceivedAmount());
        values.put(DbContract.BuyerDelivery.NOTES, delivery.getNotes());
        return db.insert(DbContract.BuyerDelivery.TABLE, null, values);
    }

    public boolean update(BuyerDelivery delivery) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DbContract.BuyerDelivery.BUYER_NAME, delivery.getBuyerName());
        values.put(DbContract.BuyerDelivery.BUYER_PHONE, delivery.getBuyerPhone());
        values.put(DbContract.BuyerDelivery.HAJRA_NUMBER, delivery.getHajraNumber());
        values.put(DbContract.BuyerDelivery.DELIVERY_DATE, delivery.getDeliveryDate());
        values.put(DbContract.BuyerDelivery.RECEIVED_AMOUNT, delivery.getReceivedAmount());
        values.put(DbContract.BuyerDelivery.NOTES, delivery.getNotes());
        int rows = db.update(DbContract.BuyerDelivery.TABLE, values,
                DbContract.BuyerDelivery.ID + "=?", new String[]{String.valueOf(delivery.getId())});
        return rows > 0;
    }

    public BuyerDelivery getByShipmentId(long shipmentId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(DbContract.BuyerDelivery.TABLE, null,
                DbContract.BuyerDelivery.SHIPMENT_ID + "=?",
                new String[]{String.valueOf(shipmentId)}, null, null, null);
        BuyerDelivery delivery = null;
        if (cursor.moveToFirst()) {
            delivery = new BuyerDelivery();
            delivery.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.ID)));
            delivery.setShipmentId(cursor.getLong(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.SHIPMENT_ID)));
            delivery.setBuyerName(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.BUYER_NAME)));
            delivery.setBuyerPhone(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.BUYER_PHONE)));
            delivery.setHajraNumber(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.HAJRA_NUMBER)));
            delivery.setDeliveryDate(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.DELIVERY_DATE)));
            delivery.setReceivedAmount(cursor.getLong(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.RECEIVED_AMOUNT)));
            delivery.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.BuyerDelivery.NOTES)));
        }
        cursor.close();
        return delivery;
    }
}
