package ir.smartagro.transport.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.data.db.DbContract.Shipments;
import ir.smartagro.transport.model.Shipment;

public class ShipmentDao {
    private final AppDatabase appDb;

    public ShipmentDao(AppDatabase appDb) {
        this.appDb = appDb;
    }

    private Shipment fromCursor(Cursor c) {
        Shipment s = new Shipment();
        s.setId(c.getLong(c.getColumnIndexOrThrow(Shipments.ID)));
        s.setInvoiceId(c.getLong(c.getColumnIndexOrThrow(Shipments.INVOICE_ID)));
        s.setInvoiceNumber(c.getString(c.getColumnIndexOrThrow(Shipments.INVOICE_NUMBER)));
        s.setTruckName(c.getString(c.getColumnIndexOrThrow(Shipments.TRUCK_NAME)));
        s.setPlateNumber(c.getString(c.getColumnIndexOrThrow(Shipments.PLATE_NUMBER)));
        s.setDriverName(c.getString(c.getColumnIndexOrThrow(Shipments.DRIVER_NAME)));
        s.setDriverPhone(c.getString(c.getColumnIndexOrThrow(Shipments.DRIVER_PHONE)));
        s.setLoadDate(c.getString(c.getColumnIndexOrThrow(Shipments.LOAD_DATE)));
        int costIdx = c.getColumnIndex(Shipments.TRANSPORT_COST);
        if (costIdx >= 0 && !c.isNull(costIdx)) {
            s.setTransportCost(c.getLong(costIdx));
        }
        return s;
    }

    private List<Shipment> queryList(String selection, String[] args) {
        List<Shipment> list = new ArrayList<>();
        SQLiteDatabase db = appDb.getReadableDatabase();
        Cursor cursor = db.query(Shipments.TABLE, null, selection, args, null, null, Shipments.LOAD_DATE + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(fromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public long insert(Shipment shipment) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Shipments.INVOICE_ID, shipment.getInvoiceId());
        values.put(Shipments.INVOICE_NUMBER, shipment.getInvoiceNumber());
        values.put(Shipments.TRUCK_NAME, shipment.getTruckName());
        values.put(Shipments.PLATE_NUMBER, shipment.getPlateNumber());
        values.put(Shipments.DRIVER_NAME, shipment.getDriverName());
        values.put(Shipments.DRIVER_PHONE, shipment.getDriverPhone());
        values.put(Shipments.LOAD_DATE, shipment.getLoadDate());
        values.put(Shipments.TRANSPORT_COST, shipment.getTransportCost());
        return db.insert(Shipments.TABLE, null, values);
    }

    public boolean update(Shipment shipment) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Shipments.TRUCK_NAME, shipment.getTruckName());
        values.put(Shipments.PLATE_NUMBER, shipment.getPlateNumber());
        values.put(Shipments.DRIVER_NAME, shipment.getDriverName());
        values.put(Shipments.DRIVER_PHONE, shipment.getDriverPhone());
        values.put(Shipments.LOAD_DATE, shipment.getLoadDate());
        values.put(Shipments.TRANSPORT_COST, shipment.getTransportCost());
        int rows = db.update(Shipments.TABLE, values, Shipments.ID + "=?",
                new String[]{String.valueOf(shipment.getId())});
        return rows > 0;
    }

    public List<Shipment> getAll() {
        return queryList(null, null);
    }

    public List<Shipment> getInTransit() {
        return queryList(Shipments.CLEARANCE_STATUS + " = 0", null);
    }

    public List<Shipment> getCleared() {
        return queryList(Shipments.CLEARANCE_STATUS + " = 1", null);
    }

    public void updateClearanceStatus(long shipmentId, int status) {
        SQLiteDatabase db = appDb.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Shipments.CLEARANCE_STATUS, status);
        db.update(Shipments.TABLE, values, Shipments.ID + "=?",
                new String[]{String.valueOf(shipmentId)});
    }
}
