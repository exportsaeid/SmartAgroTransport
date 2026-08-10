package ir.smartagro.transport.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.data.db.DbContract.Clearances;
import ir.smartagro.transport.data.db.DbContract.IraqiHandovers;
import ir.smartagro.transport.model.Clearance;
import ir.smartagro.transport.model.IraqiHandover;

public class ClearanceDao {
    private final AppDatabase appDb;
    private final ShipmentDao shipmentDao;

    public ClearanceDao(AppDatabase appDb, ShipmentDao shipmentDao) {
        this.appDb = appDb;
        this.shipmentDao = shipmentDao;
    }

    public long insert(Clearance clearance) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Clearances.SHIPMENT_ID, clearance.getShipmentId());
        values.put(Clearances.NAME, clearance.getClearanceName());
        values.put(Clearances.PHONE, clearance.getClearancePhone());
        values.put(Clearances.BORDER, clearance.getBorderName());
        values.put(Clearances.DATE, clearance.getClearanceDate());
        values.put(Clearances.NOTES, clearance.getNotes());
        values.put(Clearances.COST, clearance.getClearanceCost());
        long id = db.insert(Clearances.TABLE, null, values);
        shipmentDao.updateClearanceStatus(clearance.getShipmentId(), 1);
        return id;
    }

    public boolean update(Clearance clearance) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Clearances.NAME, clearance.getClearanceName());
        values.put(Clearances.PHONE, clearance.getClearancePhone());
        values.put(Clearances.BORDER, clearance.getBorderName());
        values.put(Clearances.NOTES, clearance.getNotes());
        values.put(Clearances.COST, clearance.getClearanceCost());
        values.put(Clearances.DATE, clearance.getClearanceDate());
        int rows = db.update(Clearances.TABLE, values, Clearances.ID + "=?",
                new String[]{String.valueOf(clearance.getId())});
        return rows > 0;
    }

    public Clearance getByShipmentId(long shipmentId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Clearances.TABLE, null, Clearances.SHIPMENT_ID + "=?",
                new String[]{String.valueOf(shipmentId)}, null, null, null);
        Clearance clearance = null;
        if (cursor.moveToFirst()) {
            clearance = new Clearance();
            clearance.setId(cursor.getLong(cursor.getColumnIndexOrThrow(Clearances.ID)));
            clearance.setShipmentId(cursor.getLong(cursor.getColumnIndexOrThrow(Clearances.SHIPMENT_ID)));
            clearance.setClearanceName(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.NAME)));
            clearance.setClearancePhone(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.PHONE)));
            clearance.setBorderName(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.BORDER)));
            clearance.setClearanceDate(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.DATE)));
            clearance.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.NOTES)));
            clearance.setClearanceCost(cursor.getLong(cursor.getColumnIndexOrThrow(Clearances.COST)));
        }
        cursor.close();
        return clearance;
    }

    public boolean hasClearance(long shipmentId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Clearances.TABLE, new String[]{Clearances.ID},
                Clearances.SHIPMENT_ID + "=?", new String[]{String.valueOf(shipmentId)},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public long insertIraqi(IraqiHandover handover) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(IraqiHandovers.SHIPMENT_ID, handover.getShipmentId());
        values.put(Clearances.NAME, handover.getClearanceName());
        values.put(Clearances.PHONE, handover.getClearancePhone());
        values.put(Clearances.BORDER, handover.getBorderName());
        values.put(Clearances.DATE, handover.getClearanceDate());
        values.put(Clearances.NOTES, handover.getNotes());
        values.put(Clearances.COST, handover.getClearanceCost());
        return db.insert(IraqiHandovers.TABLE, null, values);
    }

    public boolean updateIraqi(IraqiHandover handover) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Clearances.NAME, handover.getClearanceName());
        values.put(Clearances.PHONE, handover.getClearancePhone());
        values.put(Clearances.BORDER, handover.getBorderName());
        values.put(Clearances.NOTES, handover.getNotes());
        values.put(Clearances.COST, handover.getClearanceCost());
        values.put(Clearances.DATE, handover.getClearanceDate());
        int rows = db.update(IraqiHandovers.TABLE, values, IraqiHandovers.ID + "=?",
                new String[]{String.valueOf(handover.getId())});
        return rows > 0;
    }

    public IraqiHandover getIraqiByShipmentId(long shipmentId) {
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(IraqiHandovers.TABLE, null, IraqiHandovers.SHIPMENT_ID + "=?",
                new String[]{String.valueOf(shipmentId)}, null, null, null);
        IraqiHandover handover = null;
        if (cursor.moveToFirst()) {
            handover = new IraqiHandover();
            handover.setId(cursor.getLong(cursor.getColumnIndexOrThrow(IraqiHandovers.ID)));
            handover.setShipmentId(cursor.getLong(cursor.getColumnIndexOrThrow(IraqiHandovers.SHIPMENT_ID)));
            handover.setClearanceName(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.NAME)));
            handover.setClearancePhone(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.PHONE)));
            handover.setBorderName(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.BORDER)));
            handover.setClearanceDate(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.DATE)));
            handover.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(Clearances.NOTES)));
            handover.setClearanceCost(cursor.getLong(cursor.getColumnIndexOrThrow(Clearances.COST)));
        }
        cursor.close();
        return handover;
    }
}
