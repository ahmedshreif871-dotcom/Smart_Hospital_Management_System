import appointment.model.Appointment;
import appointment.model.AppointmentStatus;
import appointment.model.TimeSlot;
import appointment.repository.InMemoryAppointmentRepository;
import appointment.service.AppointmentService;
import billing.model.Invoice;
import billing.repository.FileInvoiceRepository;
import billing.service.BillingService;
import billing.service.PaymentMethod;
import billing.util.ActivityLog;
import pharmacy.FullOnlyPolicy;
import pharmacy.PartialPolicy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Small test runner (no libraries needed). Covers normal, invalid and boundary cases.
 * Run from the "code" folder:
 *   javac -encoding UTF-8 -d out $(find src tests -name "*.java")  &&  java -cp out AppTests
 */
public class AppTests {
    static int passed = 0, failed = 0;

    static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    public static void main(String[] args) throws Exception {
        appointmentTests();
        billingTests();
        pharmacyPolicyTests();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    // ---------------------------------------------------------------- appointments
    static void appointmentTests() {
        InMemoryAppointmentRepository repo = new InMemoryAppointmentRepository();
        AppointmentService.PatientLookup patients = id -> "P-0001".equals(id);
        AppointmentService.DoctorLookup doctors = new AppointmentService.DoctorLookup() {
            public boolean existsAndActive(String id) { return "D-0001".equals(id); }   // D-0002 = inactive
            public LocalTime getWorkStart(String id) { return LocalTime.of(9, 0); }
            public LocalTime getWorkEnd(String id) { return LocalTime.of(15, 0); }
        };
        AppointmentService service = new AppointmentService(repo, patients, doctors);
        LocalDate day = LocalDate.now().plusDays(1);

        // normal
        check("book a valid appointment", service.book("P-0001", "D-0001", slot(day, 10, 0, 10, 30)).equals("OK"));
        // invalid operations
        check("nonexistent patient is rejected", service.book("P-9999", "D-0001", slot(day, 11, 0, 11, 30)).equals("Patient not found."));
        check("inactive doctor is rejected", service.book("P-0001", "D-0002", slot(day, 11, 0, 11, 30)).equals("Doctor not found or inactive."));
        check("outside working hours is rejected", service.book("P-0001", "D-0001", slot(day, 7, 0, 7, 30)).equals("Outside doctor's working hours."));
        check("same doctor, overlapping slot is rejected", service.book("P-0001", "D-0001", slot(day, 10, 15, 10, 45)).startsWith("Doctor is busy"));
        check("past date is rejected", !service.book("P-0001", "D-0001", slot(LocalDate.now().minusDays(1), 10, 0, 10, 30)).equals("OK"));
        // boundaries
        check("slot ending exactly at closing time is allowed", service.book("P-0001", "D-0001", slot(day, 14, 30, 15, 0)).equals("OK"));
        check("slot ending 1 minute after closing is rejected", !service.book("P-0001", "D-0001", slot(day.plusDays(1), 14, 31, 15, 1)).equals("OK"));
        check("back-to-back slots do not overlap", service.book("P-0001", "D-0001", slot(day, 10, 30, 11, 0)).equals("OK"));
        // status rules
        Appointment a = service.getAllAppointments().get(0);
        a.changeStatus(AppointmentStatus.CHECKED_IN);
        a.changeStatus(AppointmentStatus.IN_PROGRESS);
        a.changeStatus(AppointmentStatus.COMPLETED);
        check("cancelling a completed appointment is rejected", service.cancel(a.getId()).startsWith("Cannot move from COMPLETED"));
    }

    // ---------------------------------------------------------------- billing
    static void billingTests() throws Exception {
        Path file = Files.createTempFile("invoices", ".txt");
        Files.delete(file);
        BillingService billing = new BillingService(new FileInvoiceRepository(file), ActivityLog.getInstance());

        check("create invoice", billing.createInvoice("P-0001", "Omar", 500) == null);
        Invoice inv = billing.getAllInvoices().get(0);
        PaymentMethod cash = new PaymentMethod.CashFactory().create();
        PaymentMethod card = new PaymentMethod.CardFactory().create();

        check("new invoice is UNPAID", inv.getStatus() == Invoice.InvoiceStatus.UNPAID);
        check("negative fee is rejected", billing.createInvoice("P-0001", "Omar", -1) != null);
        check("payment of 0 is rejected", billing.pay(inv.getId(), 0, cash) != null);
        check("negative payment is rejected", billing.pay(inv.getId(), -50, cash) != null);
        check("payment above the balance is rejected", billing.pay(inv.getId(), 501, cash) != null);
        check("card payment below the minimum is rejected", billing.pay(inv.getId(), 5, card) != null);
        check("partial payment accepted", billing.pay(inv.getId(), 200, cash) == null);
        check("invoice becomes PARTIALLY_PAID", inv.getStatus() == Invoice.InvoiceStatus.PARTIALLY_PAID);
        check("remaining balance is correct", inv.getRemaining() == 300.0);
        check("paying exactly the balance is accepted", billing.pay(inv.getId(), 300, cash) == null);
        check("invoice becomes PAID", inv.getStatus() == Invoice.InvoiceStatus.PAID);
        check("paying a PAID invoice is rejected", billing.pay(inv.getId(), 1, cash) != null);

        // data survives a restart
        BillingService reloaded = new BillingService(new FileInvoiceRepository(file), ActivityLog.getInstance());
        check("invoices are reloaded from the file", reloaded.getAllInvoices().size() == 1
                && reloaded.getAllInvoices().get(0).getPaid() == 500.0);

        // unexpected failure: saving fails -> change is cancelled, nothing is left half done
        Path blocker = Files.createTempFile("blocker", ".txt");
        BillingService broken = new BillingService(new FileInvoiceRepository(blocker.resolve("invoices.txt")), ActivityLog.getInstance());
        check("failed save returns a message", broken.createInvoice("P-0001", "Omar", 100) != null);
        check("failed save leaves no invoice behind", broken.getAllInvoices().isEmpty());
    }

    // ---------------------------------------------------------------- pharmacy policies
    static void pharmacyPolicyTests() {
        check("partial policy gives what is available", new PartialPolicy().amountToDispense(10, 4) == 4);
        check("partial policy never exceeds the request", new PartialPolicy().amountToDispense(3, 50) == 3);
        check("full-only policy refuses when stock is short", new FullOnlyPolicy().amountToDispense(10, 4) == 0);
        check("full-only policy gives all when stock is enough", new FullOnlyPolicy().amountToDispense(10, 10) == 10);
        check("nothing is dispensed from empty stock", new PartialPolicy().amountToDispense(5, 0) == 0);
    }

    static TimeSlot slot(LocalDate d, int h1, int m1, int h2, int m2) {
        return new TimeSlot(d, LocalTime.of(h1, m1), LocalTime.of(h2, m2));
    }
}
