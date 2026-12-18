package billing.service;

import billing.model.Invoice;
import billing.model.Invoice.InvoiceStatus;
import billing.model.InvoiceItem;
import billing.model.Payment;
import billing.repository.FileInvoiceRepository.StorageException;
import billing.repository.InvoiceRepository;
import billing.util.ActivityLog;
import billing.util.Helpers;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections; // b3kes el result b reverse
import java.util.List;
import java.util.Locale;

public class BillingService {
    private final InvoiceRepository repository;
    private final ActivityLog log;
    // kol el bills fel memory w bn3mel save fel file ba3d kol ta3del
    private final List<Invoice> invoices;

    public BillingService(InvoiceRepository repository, ActivityLog log) {
        this.repository = repository;
        this.log = log;
        this.invoices = new ArrayList<>(repository.loadAll()); 
    }

    // bn3mel invoice gdeda feha consultation fee btrga3 null law tamam aw rasalet error
    // (synchronized 3ashan 2 shasha mayeshta3'alosh 3ala nafs el data fe nafs el wa2t)
    public synchronized String createInvoice(String patientId, String patientName, double consultationFee) {
        
        if (!Helpers.validString(patientId))
            return "Patient ID is required.";
        if (!Helpers.validString(patientName))
            return "Patient name is required.";
        if (!Helpers.validAmount(consultationFee)) 
            return "Consultation fee cannot be negative.";

        Invoice inv = new Invoice(nextId(), patientId.trim(), patientName.trim(), LocalDate.now());
        inv.addItem(new InvoiceItem("Consultation Fee", 1, consultationFee));
        invoices.add(inv);
        String error = trySave();
        if (error != null) {
            invoices.remove(inv);
            return error;
        }
        log.add(ActivityLog.BILLING, "Invoice " + inv.getId() + " created for " + inv.getPatientName());
        return null;
    }

    //bndfa3 (khedma/dawa) lel invoice, mamnoo3 law el invoice PAID
    public synchronized String addItem(String invoiceId, String description, int quantity, double unitPrice) {
        Invoice inv = findById(invoiceId);
        if (inv == null) 
            return "Invoice not found.";
        if (inv.getStatus() == InvoiceStatus.PAID) 
            return "A fully paid invoice cannot be changed.";
        if (!Helpers.validString(description)) 
            return "Item description is required.";
        if (!Helpers.validPositive(quantity)) 
            return "Quantity must be at least 1.";
        if (!Helpers.validAmount(unitPrice)) 
            return "Unit price cannot be negative.";

        inv.addItem(new InvoiceItem(description.trim(), quantity, unitPrice));
        String error = trySave();
        if (error != null) {
            inv.removeLastItem();
            return error;
        }
        log.add(ActivityLog.BILLING, "Item added to " + inv.getId() + ": " + description.trim());
        return null;
    }

    // 5asm nesba sabta w mamno3 y5aly el total a2al men elly etdafa3 abl keda
    public synchronized String applyDiscount(String invoiceId, double percent, double fixed) {
        Invoice inv = findById(invoiceId);
        if (inv == null) 
            return "Invoice not found.";
        if (inv.getStatus() == InvoiceStatus.PAID) 
            return "A fully paid invoice cannot be changed.";
        if (!Helpers.validPercent(percent)) 
            return "Discount percent must be between 0 and 100.";
        if (!Helpers.validAmount(fixed)) 
            return "Fixed discount cannot be negative.";
        if (inv.totalWith(percent, fixed) < inv.getPaid()) {
            return "This discount would make the total smaller than what the patient already paid ("
                    + Helpers.formatMoney(inv.getPaid()) + ").";
        }

        double oldPercent = inv.getDiscountPercent();
        double oldFixed = inv.getDiscountFixed();
        inv.setDiscount(percent, fixed);
        String error = trySave();
        if (error != null) {
            inv.setDiscount(oldPercent, oldFixed);
            return error;
        }
        log.add(ActivityLog.BILLING, "Discount updated on " + inv.getId());
        return null;
    }

    // el daf3 el kamel aw part of it 
    // bn2arab el mabla8 el awel b3den bn validate (el invoice + tare2t el daf3) 2abl ma nesagel
    public synchronized String pay(String invoiceId, double amount, PaymentMethod method) {
        Invoice inv = findById(invoiceId);
        if (inv == null) 
            return "Invoice not found.";
        if (method == null) 
            return "Please choose a payment method.";
        if (Double.isFinite(amount))
            amount = Helpers.roundMoney(amount); 
        String error = inv.validatePayment(amount);
        if (error == null) 
            error = method.validate(inv, amount);
        if (error != null)
            return error;

        inv.addPayment(new Payment(LocalDateTime.now(), amount, method.getName()));
        error = trySave();
        if (error != null) {
            // law el save fa4el bn4el el daf3a 3ashan el data mateb2ash 8alat
            inv.removeLastPayment();
            return error;
        }
        log.add(ActivityLog.PAYMENT, "Payment received: " + Helpers.formatMoney(amount) + " for " + inv.getId());
        return null;
    }

    public synchronized Invoice findById(String id) {
        for (Invoice inv : invoices) {
            if (inv.getId().equals(id)) 
                return inv;
        }
        return null;
    }

    public synchronized List<Invoice> search(String text) {
        String q = "";
        if (text != null) {
            q = text.trim().toLowerCase(Locale.ROOT);
        }
        
        List<Invoice> result = new ArrayList<>();
        for (Invoice inv : invoices) {
            if (q.isEmpty()
                    || inv.getId().toLowerCase(Locale.ROOT).contains(q)
                    || inv.getPatientId().toLowerCase(Locale.ROOT).contains(q)
                    || inv.getPatientName().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(inv);
            }
        }
        Collections.reverse(result);
        return result;
    }

    public synchronized List<Invoice> getAllInvoices() {
        return new ArrayList<>(invoices);
    }

    public synchronized List<Invoice> getOpenInvoices() {
        List<Invoice> result = new ArrayList<>();
        for (Invoice inv : invoices) {
            if (inv.getStatus() != InvoiceStatus.PAID) result.add(inv);
        }
        return result;
    }

    // eyrad yom mo3ayan (lel dashboard) = magmo3 kol el daf3at fel yom da
    public synchronized double getRevenueOn(LocalDate day) {
        double sum = 0;
        for (Invoice inv : invoices) {
            for (Payment p : inv.getPayments()) {
                if (p.getTime().toLocalDate().equals(day)) sum += p.getAmount();
            }
        }
        return Helpers.roundMoney(sum);
    }

    public synchronized double getTotalBilled() {
        double sum = 0;
        for (Invoice inv : invoices) sum += inv.getTotal();
        return Helpers.roundMoney(sum);
    }

    public synchronized double getTotalCollected() {
        double sum = 0;
        for (Invoice inv : invoices) sum += inv.getPaid();
        return Helpers.roundMoney(sum);
    }

    public synchronized double getTotalOutstanding() {
        double sum = 0;
        for (Invoice inv : invoices) sum += inv.getRemaining();
        return Helpers.roundMoney(sum);
    }

    public synchronized int countByStatus(InvoiceStatus status) {
        int n = 0;
        for (Invoice inv : invoices) {
            if (inv.getStatus() == status) n++;
        }
        return n;
    }

    // bnwalled raqam el invoice el gaya
    private String nextId() {
        int max = 0;
        for (Invoice inv : invoices) {
            String id = inv.getId();
            try {
                max = Math.max(max, Integer.parseInt(id.substring(id.lastIndexOf('-') + 1)));
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format(Locale.US, "INV-%d-%04d", LocalDate.now().getYear(), max + 1);
    }

    // bn7awel n save w law fashel bnrga3 m(t)bedal ma el app y3mel crash
    private String trySave() {
        try {
            repository.saveAll(invoices);
            return null;
        } catch (StorageException e) {
            return e.getMessage() + " Your last change was cancelled.";
        }
    }
}
