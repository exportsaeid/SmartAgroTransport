package ir.smartagro.transport.data.repository;

import android.content.Context;

import java.util.List;

import ir.smartagro.transport.data.dao.InvoiceDao;
import ir.smartagro.transport.data.db.AppDatabase;
import ir.smartagro.transport.model.Invoice;
import ir.smartagro.transport.model.InvoiceItem;

/**
 * لایهٔ Repository برای فاکتورها – واسط بین ViewModel و DAO
 */
public class InvoiceRepository {

    private final InvoiceDao invoiceDao;

    public InvoiceRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.invoiceDao = new InvoiceDao(db);
    }

    public InvoiceRepository(InvoiceDao invoiceDao) {
        this.invoiceDao = invoiceDao;
    }

    public long save(Invoice invoice) {
        return invoiceDao.insert(invoice);
    }

    public void update(Invoice invoice) {
        invoiceDao.update(invoice);
    }

    public void delete(long invoiceId) {
        invoiceDao.delete(invoiceId);
    }

    public Invoice getById(long id) {
        return invoiceDao.getById(id);
    }

    public List<Invoice> getAll() {
        return invoiceDao.getAll();
    }

    public List<Invoice> getReadyInvoices() {
        return invoiceDao.getReadyInvoices();
    }

    public String generateInvoiceNumber() {
        return invoiceDao.generateInvoiceNumber();
    }

    public boolean hasShipment(long invoiceId) {
        return invoiceDao.hasShipment(invoiceId);
    }

    public void updateLoadStatus(long invoiceId, int status) {
        invoiceDao.updateLoadStatus(invoiceId, status);
    }

    public long getTotalById(long invoiceId) {
        return invoiceDao.getTotalById(invoiceId);
    }

    public long addItem(InvoiceItem item, long invoiceId) {
        return invoiceDao.addInvoiceItem(item, invoiceId);
    }
}
