package billing.model;

import billing.service.PriceCalculator;
import billing.service.PriceCalculator.BaseTotal;
import billing.service.PriceCalculator.FixedDiscount;
import billing.service.PriceCalculator.PercentDiscount;
import billing.util.Helpers;
import java.time.LocalDate; //1-7-2006
import java.util.ArrayList; //3shan dynamic w n add w remove fe el list
import java.util.Collections;//3shan feha(unmodified) fa m5lesh class mn bara y3del fe el list
import java.util.List;
// collection-> interface bt7ded el 3mleyat elle b3melha
// collections-> class feh methods gahza
//Decorator
public class Invoice {
    private final String id;
    private final String patientId;
    private final String patientName;
    private final LocalDate date;
    private final List<InvoiceItem> items = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private double discountPercent;  
    private double discountFixed;     

    public Invoice(String id, String patientId, String patientName, LocalDate date) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.date = date;
    }

    public String getId() {
         return id; }

    public String getPatientId() { 
        return patientId; }

    public String getPatientName() { 
        return patientName; }

    public LocalDate getDate() { 
        return date; }

    public double getDiscountPercent() {
        return discountPercent; }

    public double getDiscountFixed() {
        return discountFixed; }

    public List<InvoiceItem> getItems() {
        return Collections.unmodifiableList(items); }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments); }

    public void addItem(InvoiceItem item) {
        items.add(item); }

    public void removeLastItem() {
        if (!items.isEmpty()) 
            items.remove(items.size() - 1);
         }

    public void addPayment(Payment p) {
        payments.add(p); }

    public void removeLastPayment() { 
        if (!payments.isEmpty())
            payments.remove(payments.size() - 1); }

    public void setDiscount(double percent, double fixed) {
        this.discountPercent = percent;
        this.discountFixed = fixed;
    }

    // subtotal = magmo3 kol el flos 2abl el 5asm
    public double getSubtotal() {
        double sum = 0;
        for (InvoiceItem i : items)
             sum += i.getAmount();

        return Helpers.roundMoney(sum);
    }

    // el total = el subtotal ba3d el 5asm 
    public double getTotal() {
        return Helpers.roundMoney(totalWith(discountPercent, discountFixed));
    }

    // bn7seb el total bel Decorator-> BaseTotal w ba3den bndef 3leh el 5asm
    public double totalWith(double percent, double fixed) 
    {
        PriceCalculator calc = new BaseTotal(getSubtotal());
        if (percent > 0)
            calc = new PercentDiscount(calc, percent);
        if (fixed > 0)
            calc = new FixedDiscount(calc, fixed);
        return calc.calculate();
    }

    public double getDiscountAmount() {
        return Helpers.roundMoney(getSubtotal() - getTotal());
    }

    // magmo3 kol elly etdafa3 le7ad delwa2ty
    public double getPaid() {
        double sum = 0;
        for (Payment p : payments)
            sum += p.getAmount();
        return Helpers.roundMoney(sum);
    }

    // elle f2del = total - elly etdafa3 w mayenzelsh a2al men 0
    public double getRemaining() {
        return Math.max(0, Helpers.roundMoney(getTotal() - getPaid()));
    }

    // el 7alah btt7seb men el arqam nafsaha(mesh mkhazna)fa mate3melsh out of sync
    public InvoiceStatus getStatus() {
        if (getRemaining() <= 0) 
            return InvoiceStatus.PAID;
        if (getPaid() <= 0) 
            return InvoiceStatus.UNPAID;
        return InvoiceStatus.PARTIALLY_PAID;
    }

    // terga3 error law el daf3a 8alat / null law kol 7aga tamam (validation 3ady msh exception)
    public String validatePayment(double amount) {
        if (getStatus() == InvoiceStatus.PAID)
            return "This invoice is already fully paid.";
        if (!Double.isFinite(amount) || amount <= 0)
            return "Payment amount must be a valid number greater than zero.";
        if (amount > getRemaining()) {
            return "Amount is more than the remaining balance (" + Helpers.formatMoney(getRemaining()) + ").";
        }
        return null;
    }
    public enum InvoiceStatus { // options mo3yana msh 3ayza 7ad y8ayar feha
        UNPAID("Unpaid"), 
        PARTIALLY_PAID("Partially Paid"),
         PAID("Paid");

        private final String label;

        InvoiceStatus(String label) {
             this.label = label; }

        public String getLabel() {
             return label; }

        @Override
        public String toString() {
             return label; }
    }
}
