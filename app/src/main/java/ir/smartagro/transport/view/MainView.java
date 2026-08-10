package ir.smartagro.transport.view;

import ir.smartagro.transport.model.Invoice;

public interface MainView {
    void updateItemsList();
    void updateTotalAmount(long total);
    void showToast(String message);
    void showAddItemDialog();
    void navigateToPreview(Invoice invoice);

    String getCustomerName();
    String getCustomerPhone();
    String getCurrentDate();
}