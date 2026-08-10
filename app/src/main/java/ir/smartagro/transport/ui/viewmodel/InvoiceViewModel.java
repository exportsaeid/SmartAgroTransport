package ir.smartagro.transport.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import ir.smartagro.transport.data.repository.InvoiceRepository;
import ir.smartagro.transport.model.Invoice;
import ir.smartagro.transport.model.InvoiceItem;

/**
 * ViewModel صفحهٔ ثبت/ویرایش فاکتور – جایگزین InvoicePresenter
 */
public class InvoiceViewModel extends AndroidViewModel {

    private final InvoiceRepository repository;

    private final MutableLiveData<List<InvoiceItem>> itemsLive = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Long> totalLive = new MutableLiveData<>(0L);
    private final MutableLiveData<String> messageLive = new MutableLiveData<>();
    private final MutableLiveData<Long> savedInvoiceIdLive = new MutableLiveData<>();

    private long editingInvoiceId = -1;

    public InvoiceViewModel(@NonNull Application application) {
        super(application);
        this.repository = new InvoiceRepository(application);
    }

    public LiveData<List<InvoiceItem>> getItems() {
        return itemsLive;
    }

    public LiveData<Long> getTotal() {
        return totalLive;
    }

    public LiveData<String> getMessages() {
        return messageLive;
    }

    public LiveData<Long> getSavedInvoiceId() {
        return savedInvoiceIdLive;
    }

    public long getEditingInvoiceId() {
        return editingInvoiceId;
    }

    public void setEditingInvoiceId(long id) {
        this.editingInvoiceId = id;
    }

    public List<InvoiceItem> getItemsSnapshot() {
        List<InvoiceItem> list = itemsLive.getValue();
        return list != null ? list : new ArrayList<>();
    }

    public void loadForEdit(Invoice invoice) {
        if (invoice == null) return;
        editingInvoiceId = invoice.getId();
        List<InvoiceItem> copy = new ArrayList<>();
        if (invoice.getItems() != null) {
            copy.addAll(invoice.getItems());
        }
        itemsLive.setValue(copy);
        recalculateTotal();
    }

    public void clearForm() {
        editingInvoiceId = -1;
        itemsLive.setValue(new ArrayList<>());
        totalLive.setValue(0L);
    }

    public void addItem(String productName, long weight, long unitPrice,
                        String name, String mobile, String address, String notes) {
        if (productName == null || productName.trim().isEmpty()) {
            messageLive.setValue("نام محصول را وارد کنید");
            return;
        }
        if (weight <= 0 || unitPrice <= 0) {
            messageLive.setValue("وزن و قیمت باید بزرگتر از صفر باشند");
            return;
        }
        InvoiceItem item = new InvoiceItem(productName, weight, unitPrice, name, mobile, address, notes);
        List<InvoiceItem> list = new ArrayList<>(getItemsSnapshot());
        list.add(item);
        itemsLive.setValue(list);
        recalculateTotal();
    }

    public void removeItem(int position) {
        List<InvoiceItem> list = new ArrayList<>(getItemsSnapshot());
        if (position >= 0 && position < list.size()) {
            list.remove(position);
            itemsLive.setValue(list);
            recalculateTotal();
        }
    }

    public void updateItem(int position, InvoiceItem item) {
        List<InvoiceItem> list = new ArrayList<>(getItemsSnapshot());
        if (position >= 0 && position < list.size()) {
            list.set(position, item);
            itemsLive.setValue(list);
            recalculateTotal();
        }
    }

    private void recalculateTotal() {
        long total = 0;
        for (InvoiceItem item : getItemsSnapshot()) {
            total += item.getRowTotal();
        }
        totalLive.setValue(total);
    }

    public long getGrandTotal() {
        Long t = totalLive.getValue();
        return t != null ? t : 0L;
    }

    /**
     * ذخیره یا به‌روزرسانی فاکتور
     * @return شناسه فاکتور یا -1 در صورت خطا
     */
    public long saveInvoice(String customerName, String customerPhone, String date) {
        List<InvoiceItem> items = getItemsSnapshot();
        if (items.isEmpty()) {
            messageLive.setValue("⚠️ فاکتور خالی است! ابتدا آیتم اضافه کنید.");
            return -1;
        }

        Invoice invoice = new Invoice();
        invoice.setCustomerName(customerName);
        invoice.setCustomerPhone(customerPhone);
        invoice.setDate(date);
        invoice.setItems(new ArrayList<>(items));
        invoice.setGrandTotal(getGrandTotal());

        long id;
        if (editingInvoiceId > 0) {
            invoice.setId(editingInvoiceId);
            repository.update(invoice);
            id = editingInvoiceId;
            messageLive.setValue("فاکتور به‌روزرسانی شد");
        } else {
            id = repository.save(invoice);
            editingInvoiceId = id;
            messageLive.setValue("فاکتور ذخیره شد");
        }
        savedInvoiceIdLive.setValue(id);
        return id;
    }

    public Invoice buildInvoiceForPreview(String customerName, String customerPhone, String date) {
        Invoice invoice = new Invoice();
        invoice.setId(editingInvoiceId);
        invoice.setCustomerName(customerName);
        invoice.setCustomerPhone(customerPhone);
        invoice.setDate(date);
        invoice.setItems(new ArrayList<>(getItemsSnapshot()));
        invoice.setGrandTotal(getGrandTotal());
        return invoice;
    }

    public InvoiceRepository getRepository() {
        return repository;
    }
}
