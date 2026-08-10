package ir.smartagro.transport.data.db;

/**
 * قرارداد جداول و ستون‌های دیتابیس – تنها منبع ثابت‌های اسکیما
 */
public final class DbContract {
    private DbContract() {}

    public static final String DATABASE_NAME = "invoice_db";
    public static final int DATABASE_VERSION = 19;

    public static final class Users {
        public static final String TABLE = "users";
        public static final String ID = "user_id";
        public static final String USERNAME = "username";
        public static final String PASSWORD = "password";
        public static final String ROLE = "role";
    }

    public static final class Invoices {
        public static final String TABLE = "invoices";
        public static final String ID = "id";
        public static final String NUMBER = "invoice_number";
        public static final String CUSTOMER_NAME = "customer_name";
        public static final String CUSTOMER_PHONE = "customer_phone";
        public static final String DATE = "date";
        public static final String TOTAL_AMOUNT = "total_amount";
        public static final String LOAD_STATUS = "load_status";
    }

    public static final class Items {
        public static final String TABLE = "invoice_items";
        public static final String ID = "id";
        public static final String INVOICE_ID = "invoice_id";
        public static final String PRODUCT_NAME = "product_name";
        public static final String WEIGHT = "weight";
        public static final String UNIT_PRICE = "unit_price";
        public static final String NAME = "name";
        public static final String MOBILE = "mobile";
        public static final String ADDRESS = "address";
        public static final String NOTES = "notes";
    }

    public static final class Shipments {
        public static final String TABLE = "shipments";
        public static final String ID = "id";
        public static final String INVOICE_ID = "invoice_id";
        public static final String INVOICE_NUMBER = "invoice_number";
        public static final String TRUCK_NAME = "truck_name";
        public static final String PLATE_NUMBER = "plate_number";
        public static final String DRIVER_NAME = "driver_name";
        public static final String DRIVER_PHONE = "driver_phone";
        public static final String LOAD_DATE = "load_date";
        public static final String CLEARANCE_STATUS = "clearance_status";
        public static final String TRANSPORT_COST = "transport_cost";
    }

    public static final class Clearances {
        public static final String TABLE = "clearances";
        public static final String ID = "id";
        public static final String SHIPMENT_ID = "shipment_id";
        public static final String NAME = "clearance_name";
        public static final String PHONE = "clearance_phone";
        public static final String BORDER = "border_name";
        public static final String DATE = "clearance_date";
        public static final String NOTES = "notes";
        public static final String COST = "clearance_cost";
    }

    public static final class IraqiHandovers {
        public static final String TABLE = "iraqi_handovers";
        public static final String ID = "id";
        public static final String SHIPMENT_ID = "shipment_id";
    }

    public static final class BuyerDelivery {
        public static final String TABLE = "buyer_delivery";
        public static final String ID = "id";
        public static final String SHIPMENT_ID = "shipment_id";
        public static final String BUYER_NAME = "buyer_name";
        public static final String BUYER_PHONE = "buyer_phone";
        public static final String HAJRA_NUMBER = "hajra_number";
        public static final String DELIVERY_DATE = "delivery_date";
        public static final String RECEIVED_AMOUNT = "received_amount";
        public static final String NOTES = "notes";
    }

    public static final class Attachments {
        public static final String TABLE = "attachments";
        public static final String ID = "id";
        public static final String INVOICE_ID = "invoice_id";
        public static final String FILE_NAME = "file_name";
        public static final String FILE_PATH = "file_path";
        public static final String FILE_TYPE = "file_type";
    }
}
