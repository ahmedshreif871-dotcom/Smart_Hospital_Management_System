package dashboard;

import appointment.model.Appointment;
import appointment.model.AppointmentStatus;
import appointment.model.QueueEntry;
import appointment.service.AppointmentService;
import appointment.service.QueueService;
import billing.service.BillingService;
import billing.util.ActivityLog;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import pharmacy.Medicine;

  //Facade pattern: the dashboard screen talks only to this class,
// Facade: el shasha btekallem el class da bas, w howa beygma3 el arqam men el appointments w el queue w el billing w el pharmacy
public class DashboardService {

    public static class Stats {
        public int patientsToday;
        public int appointmentsToday;
        public int completedToday;
        public int cancelledToday;
        public int waiting;
        public int called;
        public int inConsultation;
        public double revenueToday;
        public int lowStockCount;
        public List<ActivityLog.Activity> recent = new ArrayList<>();
    }

    private final AppointmentService appointments;
    private final QueueService queue;
    private final BillingService billing;
    private final Supplier<List<Medicine>> medicines; // pharmacy data (loaded from file)

    public DashboardService(AppointmentService appointments, QueueService queue,
                            BillingService billing, Supplier<List<Medicine>> medicines) {
        this.appointments = appointments;
        this.queue = queue;
        this.billing = billing;
        this.medicines = medicines;
    }

    // kol marra bn7seb el arqam men el data el 7a2e2eya (mesh arqam sabta)
    public Stats getStats() {
        Stats s = new Stats();
        LocalDate today = LocalDate.now();

        // el mawa3eed bta3et el naharda bas: bn3odd el kol w el mekmela w el mal8eya
        // appointments
        Set<String> patients = new HashSet<>();
        for (Appointment a : appointments.getAllAppointments()) {
            if (!a.getSlot().date().equals(today)) continue;
            s.appointmentsToday++;
            patients.add(a.getPatientId());
            if (a.getStatus() == AppointmentStatus.COMPLETED) s.completedToday++;
            if (a.getStatus() == AppointmentStatus.CANCELLED) s.cancelledToday++;
        }
        s.patientsToday = patients.size();

        // el queue: kam wa7ed beyestanna, kam etnada 3aleih, kam ga3ed 3and el doctor
        for (QueueEntry e : queue.getActiveQueue()) {
            if (e.getStatus() == QueueEntry.Status.WAITING) s.waiting++;
            else if (e.getStatus() == QueueEntry.Status.CALLED) s.called++;
            else if (e.getStatus() == QueueEntry.Status.IN_CONSULTATION) s.inConsultation++;
        }

        // billing
        s.revenueToday = billing.getRevenueOn(today);

        // pharmacy
        for (Medicine m : medicines.get()) {
            if (!"In Stock".equals(m.getStorageCase())) s.lowStockCount++;
        }

        // recent activity
        s.recent = ActivityLog.getInstance().recent(8);
        return s;
    }

    public List<Appointment> getTodaysSchedule() {
        LocalDate today = LocalDate.now();
        List<Appointment> list = new ArrayList<>();
        for (Appointment a : appointments.getAllAppointments()) {
            if (a.getSlot().date().equals(today)) list.add(a);
        }
        list.sort(Comparator.comparing(a -> a.getSlot().start()));
        return list;
    }

    public int[] getWeekCounts() {
        int[] counts = new int[7];
        LocalDate monday = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        for (Appointment a : appointments.getAllAppointments()) {
            long diff = java.time.temporal.ChronoUnit.DAYS.between(monday, a.getSlot().date());
            if (diff >= 0 && diff < 7) counts[(int) diff]++;
        }
        return counts;
    }
}
