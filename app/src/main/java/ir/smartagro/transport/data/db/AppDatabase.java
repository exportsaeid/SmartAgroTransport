package ir.smartagro.transport.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.mindrot.jbcrypt.BCrypt;

import static ir.smartagro.transport.data.db.DbContract.*;

/**
 * لایهٔ اسکیما و باز کردن دیتابیس (Singleton).
 * منطق CRUD در DAOها قرار دارد.
 */
public class AppDatabase extends SQLiteOpenHelper {

    private static volatile AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = new AppDatabase(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private AppDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Users.TABLE + "(" +
                Users.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                Users.USERNAME + " TEXT UNIQUE NOT NULL," +
                Users.PASSWORD + " TEXT NOT NULL," +
                Users.ROLE + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + Invoices.TABLE + "(" +
                Invoices.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                Invoices.NUMBER + " TEXT UNIQUE," +
                Invoices.CUSTOMER_NAME + " TEXT," +
                Invoices.CUSTOMER_PHONE + " TEXT," +
                Invoices.DATE + " TEXT," +
                Invoices.TOTAL_AMOUNT + " INTEGER," +
                Invoices.LOAD_STATUS + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + Items.TABLE + "(" +
                Items.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                Items.INVOICE_ID + " INTEGER," +
                Items.PRODUCT_NAME + " TEXT," +
                Items.WEIGHT + " REAL," +
                Items.UNIT_PRICE + " INTEGER," +
                Items.NAME + " TEXT," +
                Items.MOBILE + " TEXT," +
                Items.ADDRESS + " TEXT," +
                Items.NOTES + " TEXT," +
                "FOREIGN KEY(" + Items.INVOICE_ID + ") REFERENCES " + Invoices.TABLE + "(" + Invoices.ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + Shipments.TABLE + "(" +
                Shipments.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                Shipments.INVOICE_ID + " INTEGER," +
                Shipments.INVOICE_NUMBER + " TEXT," +
                Shipments.TRUCK_NAME + " TEXT," +
                Shipments.PLATE_NUMBER + " TEXT," +
                Shipments.DRIVER_NAME + " TEXT," +
                Shipments.DRIVER_PHONE + " TEXT," +
                Shipments.LOAD_DATE + " TEXT," +
                Shipments.CLEARANCE_STATUS + " INTEGER DEFAULT 0," +
                Shipments.TRANSPORT_COST + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + Clearances.TABLE + "(" +
                Clearances.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                Clearances.SHIPMENT_ID + " INTEGER," +
                Clearances.NAME + " TEXT," +
                Clearances.PHONE + " TEXT," +
                Clearances.BORDER + " TEXT," +
                Clearances.DATE + " TEXT," +
                Clearances.NOTES + " TEXT," +
                Clearances.COST + " INTEGER DEFAULT 0," +
                "FOREIGN KEY(" + Clearances.SHIPMENT_ID + ") REFERENCES " + Shipments.TABLE + "(" + Shipments.ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + IraqiHandovers.TABLE + "(" +
                IraqiHandovers.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                IraqiHandovers.SHIPMENT_ID + " INTEGER," +
                Clearances.NAME + " TEXT," +
                Clearances.PHONE + " TEXT," +
                Clearances.BORDER + " TEXT," +
                Clearances.DATE + " TEXT," +
                Clearances.NOTES + " TEXT," +
                Clearances.COST + " INTEGER DEFAULT 0," +
                "FOREIGN KEY(" + IraqiHandovers.SHIPMENT_ID + ") REFERENCES " + Shipments.TABLE + "(" + Shipments.ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + BuyerDelivery.TABLE + "(" +
                BuyerDelivery.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                BuyerDelivery.SHIPMENT_ID + " INTEGER," +
                BuyerDelivery.BUYER_NAME + " TEXT," +
                BuyerDelivery.BUYER_PHONE + " TEXT," +
                BuyerDelivery.HAJRA_NUMBER + " TEXT," +
                BuyerDelivery.DELIVERY_DATE + " TEXT," +
                BuyerDelivery.RECEIVED_AMOUNT + " INTEGER DEFAULT 0," +
                BuyerDelivery.NOTES + " TEXT," +
                "FOREIGN KEY(" + BuyerDelivery.SHIPMENT_ID + ") REFERENCES " + Shipments.TABLE + "(" + Shipments.ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + Attachments.TABLE + "(" +
                Attachments.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                Attachments.INVOICE_ID + " INTEGER," +
                Attachments.FILE_NAME + " TEXT," +
                Attachments.FILE_PATH + " TEXT," +
                Attachments.FILE_TYPE + " TEXT," +
                "FOREIGN KEY(" + Attachments.INVOICE_ID + ") REFERENCES " + Invoices.TABLE + "(" + Invoices.ID + ") ON DELETE CASCADE)");

        String defaultPassword = BCrypt.hashpw("123", BCrypt.gensalt());
        ContentValues adminValues = new ContentValues();
        adminValues.put(Users.USERNAME, "admin");
        adminValues.put(Users.PASSWORD, defaultPassword);
        adminValues.put(Users.ROLE, "admin");
        db.insert(Users.TABLE, null, adminValues);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 17) {
            db.execSQL("ALTER TABLE " + Items.TABLE + " ADD COLUMN " + Items.NOTES + " TEXT");
        }
        if (oldVersion < 18) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + Attachments.TABLE + "(" +
                    Attachments.ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    Attachments.INVOICE_ID + " INTEGER," +
                    Attachments.FILE_NAME + " TEXT," +
                    Attachments.FILE_PATH + " TEXT," +
                    Attachments.FILE_TYPE + " TEXT," +
                    "FOREIGN KEY(" + Attachments.INVOICE_ID + ") REFERENCES " + Invoices.TABLE + "(" + Invoices.ID + ") ON DELETE CASCADE)");
        }
    }
}
