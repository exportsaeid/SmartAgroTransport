package ir.smartagro.transport.data.repository;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import java.util.List;

import ir.smartagro.transport.data.dao.AttachmentDao;
import ir.smartagro.transport.data.dao.ClearanceDao;
import ir.smartagro.transport.data.dao.DeliveryDao;
import ir.smartagro.transport.data.dao.InvoiceDao;
import ir.smartagro.transport.data.dao.ShipmentDao;
import ir.smartagro.transport.data.dao.UserDao;
import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.model.BuyerDelivery;
import ir.smartagro.transport.model.Clearance;
import ir.smartagro.transport.model.Invoice;
import ir.smartagro.transport.model.InvoiceItem;
import ir.smartagro.transport.model.IraqiHandover;
import ir.smartagro.transport.model.Shipment;

/**
 * نقطهٔ ورود یکپارچه به لایهٔ داده برای UI.
 * جایگزین کامل {@code DatabaseHelper}.
 */
public class AppRepository {

    private static volatile AppRepository instance;

    private final InvoiceDao invoiceDao;
    private final ShipmentDao shipmentDao;
    private final ClearanceDao clearanceDao;
    private final DeliveryDao deliveryDao;
    private final AttachmentDao attachmentDao;
    private final UserDao userDao;

    public static AppRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (AppRepository.class) {
                if (instance == null) {
                    instance = new AppRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private AppRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.invoiceDao = new InvoiceDao(db);
        this.shipmentDao = new ShipmentDao(db);
        this.clearanceDao = new ClearanceDao(db, shipmentDao);
        this.deliveryDao = new DeliveryDao(db);
        this.attachmentDao = new AttachmentDao(db);
        this.userDao = new UserDao(db);
    }

    // ---- Invoice ----
    public boolean hasShipment(long invoiceId) { return invoiceDao.hasShipment(invoiceId); }
    public String generateInvoiceNumber() { return invoiceDao.generateInvoiceNumber(); }
    public long addInvoice(Invoice invoice) { return invoiceDao.insert(invoice); }
    public List<Invoice> getAllInvoices() { return invoiceDao.getAll(); }
    public void updateInvoice(Invoice invoice) { invoiceDao.update(invoice); }
    public void deleteInvoice(long invoiceId) { invoiceDao.delete(invoiceId); }
    public Invoice getInvoiceById(long invoiceId) { return invoiceDao.getById(invoiceId); }
    public List<Invoice> getReadyInvoices() { return invoiceDao.getReadyInvoices(); }
    public void updateInvoiceLoadStatus(long invoiceId, int status) { invoiceDao.updateLoadStatus(invoiceId, status); }
    public long getInvoiceTotalById(long invoiceId) { return invoiceDao.getTotalById(invoiceId); }
    public long addInvoiceItem(InvoiceItem item, long invoiceId) { return invoiceDao.addInvoiceItem(item, invoiceId); }

    // ---- Shipment ----
    public long addShipment(Shipment shipment) { return shipmentDao.insert(shipment); }
    public boolean updateShipment(Shipment shipment) { return shipmentDao.update(shipment); }
    public List<Shipment> getAllShipments() { return shipmentDao.getAll(); }
    public List<Shipment> getInTransitShipments() { return shipmentDao.getInTransit(); }
    public List<Shipment> getClearedShipments() { return shipmentDao.getCleared(); }
    public void updateShipmentClearanceStatus(long shipmentId, int status) {
        shipmentDao.updateClearanceStatus(shipmentId, status);
    }

    // ---- Clearance / Iraqi ----
    public long addClearance(Clearance clearance) { return clearanceDao.insert(clearance); }
    public boolean updateClearance(Clearance clearance) { return clearanceDao.update(clearance); }
    public Clearance getClearanceByShipmentId(long shipmentId) { return clearanceDao.getByShipmentId(shipmentId); }
    public boolean hasClearance(long shipmentId) { return clearanceDao.hasClearance(shipmentId); }
    public long addIraqiHandover(IraqiHandover handover) { return clearanceDao.insertIraqi(handover); }
    public boolean updateIraqiHandover(IraqiHandover handover) { return clearanceDao.updateIraqi(handover); }
    public IraqiHandover getIraqiHandoverByShipmentId(long shipmentId) {
        return clearanceDao.getIraqiByShipmentId(shipmentId);
    }

    // ---- Buyer delivery ----
    public long addBuyerDelivery(BuyerDelivery delivery) { return deliveryDao.insert(delivery); }
    public boolean updateBuyerDelivery(BuyerDelivery delivery) { return deliveryDao.update(delivery); }
    public BuyerDelivery getBuyerDeliveryByShipmentId(long shipmentId) {
        return deliveryDao.getByShipmentId(shipmentId);
    }

    // ---- Attachments ----
    public String saveFileToInternalStorage(Context context, Uri uri, String customName, long invoiceId) {
        return attachmentDao.saveFileToInternalStorage(context, uri, customName, invoiceId);
    }
    public long addAttachment(long invoiceId, String fileName, String filePath, String fileType) {
        return attachmentDao.insert(invoiceId, fileName, filePath, fileType);
    }
    public Cursor getAttachmentsByInvoice(long invoiceId) { return attachmentDao.getByInvoice(invoiceId); }
    public String getLatestAttachmentPath(long invoiceId) { return attachmentDao.getLatestPath(invoiceId); }
    public boolean updateAttachmentFileName(long attachmentId, String newFileName) {
        return attachmentDao.updateFileName(attachmentId, newFileName);
    }
    public boolean deleteAttachment(long attachmentId) { return attachmentDao.delete(attachmentId); }
    public boolean deleteAllAttachments(long invoiceId) { return attachmentDao.deleteAllForInvoice(invoiceId); }

    // ---- Auth ----
    public boolean registerUser(String username, String password, String role) {
        return userDao.register(username, password, role);
    }
    public String login(String username, String password) { return userDao.login(username, password); }
    public boolean isUsingDefaultPassword(String username) { return userDao.isUsingDefaultPassword(username); }
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        return userDao.changePassword(username, oldPassword, newPassword);
    }
    public boolean forceSetNewPassword(String username, String newPassword) {
        return userDao.forceSetNewPassword(username, newPassword);
    }

    // دسترسی مستقیم به DAOها در صورت نیاز ViewModel
    public InvoiceDao invoices() { return invoiceDao; }
    public ShipmentDao shipments() { return shipmentDao; }
    public ClearanceDao clearances() { return clearanceDao; }
    public DeliveryDao deliveries() { return deliveryDao; }
    public AttachmentDao attachments() { return attachmentDao; }
    public UserDao users() { return userDao; }
}
