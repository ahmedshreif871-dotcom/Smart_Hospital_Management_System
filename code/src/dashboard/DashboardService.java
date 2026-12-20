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
import java.util.Comparator; //byq2ren ben el el 3naser w trtebha 3shan nrateb el mwa3ed
import java.util.HashSet;//by5zen el 3naser mn 8er tekrar(3ndo 3 mawa3ed y5leh mared wa7ed msh3)
import java.util.List; 
import java.util.Set;// interface bnst5demha m3 HashSet
import java.util.function.Supplier;
import pharmacy.Medicine;
  //Facade pattern: eny at3amel m3 kza service 3n tareq wagha wa7da bs
// Facade: el dashbourd screen byt3amel m3 el class da bas w howa beygma3 el arqam men el appointments w el queue w el billing w el pharmacy
//est5demna single tone fe ActivityLog fa est5demt hena getinstance()
public class DashboardService { 
            // static 3shan b3mel object mn Stats mn 8er ma n3mel object mn DashboardService
    public static class Stats {//bygma3 kol el arqam elly el dashboard bt3redha 
       
        public int patientsToday;
        public int appointmentsToday;
        public int completedToday;
        public int cancelledToday;
        public int waiting;
        public int called;
        public int inConsultation; // d5al LL doctor
        public double revenueToday;
        public int lowStockCount;
        public List<ActivityLog.Activity> recent = new ArrayList<>();
    }
        //final y3ny munfa3sh a8yaroh L reference tany
    private final AppointmentService appointments;//ref m4 byt8yar laken el me3ad nafso yt8yar 3ady
    private final QueueService queue;
    private final BillingService billing;
    private final Supplier<List<Medicine>> medicines; //supplier msh list 3shan pharmacy data loaded mn file fa 3shan ast5dem el data wa2t ma a7tagha bs

    public DashboardService(AppointmentService appointments, QueueService queue,
                            BillingService billing, Supplier<List<Medicine>> medicines) {
                    //nya5od el objects mn barah 3shan ykon fe Dependency Injection
        this.appointments = appointments;
        this.queue = queue;
        this.billing = billing;
        this.medicines = medicines;
    }
    // kol marra bn7seb el arqam men el data el 7a2e2eya (mesh arqam sabta)
    public Stats getStats() {
        Stats s = new Stats();
        LocalDate today = LocalDate.now();

        Set<String> patients = new HashSet<>(); //3shan nmna3 el tekrar
        for (Appointment a : appointments.getAllAppointments()) {
            if (!a.getSlot().date().equals(today)) continue; //skip law el me3ad msh enharda
            s.appointmentsToday++;
            patients.add(a.getPatientId());
            if (a.getStatus() == AppointmentStatus.COMPLETED) s.completedToday++;
            if (a.getStatus() == AppointmentStatus.CANCELLED) s.cancelledToday++;
        }
        s.patientsToday = patients.size();

        // el queue kam wa7ed mestany aw etnada 3alehaw da5al LL doctor
        for (QueueEntry e : queue.getActiveQueue()) {
            if (e.getStatus() == QueueEntry.Status.WAITING) s.waiting++;
            else if (e.getStatus() == QueueEntry.Status.CALLED) s.called++;
            else if (e.getStatus() == QueueEntry.Status.IN_CONSULTATION) s.inConsultation++;
        }

        s.revenueToday = billing.getRevenueOn(today);

        for (Medicine m : medicines.get()) {
            if (!"In Stock".equals(m.getStorageCase())) s.lowStockCount++;
        }

        //a5er 8 3amlayat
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
// el osbo3 bybda2 mn Monday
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
