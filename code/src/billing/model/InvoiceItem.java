package billing.model;

import billing.util.Helpers;

public class InvoiceItem {
    private final String description;
    private final int quantity;
    private final double unitPrice;

    public InvoiceItem(String description, int quantity, double unitPrice) {
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getDescription() { 
        return description; }
    public int getQuantity() { 
        return quantity; }
    public double getUnitPrice() { 
        return unitPrice; }

    // el amount = el amount * se3r el wa7da
    public double getAmount() {
        return Helpers.roundMoney(quantity * unitPrice);
    }
}
