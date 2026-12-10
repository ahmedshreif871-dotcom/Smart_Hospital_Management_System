package appointment.service;

import appointment.model.*;
import appointment.repository.AppointmentRepository;

import java.time.LocalTime;
import java.util.*;

public class QueueService {
    private final AppointmentRepository appointmentRepo;
    private final List<QueueEntry> queue = new ArrayList<>();
    private Comparator<QueueEntry> orderingStrategy; // Strategy Pattern
    private int tokenCounter = 1;

    // الـ Strategy الافتراضية: الأولوية الأعلى أولاً (URGENT -> HIGH -> NORMAL) ثم الأقدم وصولاً
    public static final Comparator<QueueEntry> PRIORITY_FIRST_STRATEGY = Comparator
            .comparing(QueueEntry::getPriority).reversed()
            .thenComparing(QueueEntry::getCheckInTime);

    public QueueService(AppointmentRepository appointmentRepo) {
        this(appointmentRepo, PRIORITY_FIRST_STRATEGY);
    }

    public QueueService(AppointmentRepository appointmentRepo, Comparator<QueueEntry> orderingStrategy) {
        this.appointmentRepo = appointmentRepo;
        this.orderingStrategy = orderingStrategy;
    }

    // تقدر تغير استراتيجية الترتيب في أي وقت (Open/Closed Principle)
    public void setOrderingStrategy(Comparator<QueueEntry> orderingStrategy) {
        this.orderingStrategy = orderingStrategy;
    }

    // تسجيل وصول المريض ودخوله الطابور
    public Result checkIn(String appointmentId, Priority priority) {
        Optional<Appointment> opt = appointmentRepo.findById(appointmentId);
        if (opt.isEmpty()) return Result.fail("Appointment not found.");

        Appointment a = opt.get();
        if (!a.changeStatus(AppointmentStatus.CHECKED_IN)) {
            return Result.fail("Cannot check-in appointment in status: " + a.getStatus());
        }
        appointmentRepo.save(a);

        String token = String.format("A-%03d", tokenCounter++);
        QueueEntry entry = new QueueEntry(token, a.getId(), a.getPatientId(), a.getDoctorId(), priority, LocalTime.now());
        queue.add(entry);

        return Result.success("Checked in! Token: " + token);
    }

    // الدكتور بينادي على المريض اللي عليه الدور
    public Optional<QueueEntry> callNext(String doctorId) {
        List<QueueEntry> waitingForDoctor = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (e.getDoctorId().equals(doctorId) && e.getStatus() == QueueStatus.WAITING) {
                waitingForDoctor.add(e);
            }
        }
        if (waitingForDoctor.isEmpty()) return Optional.empty();

        waitingForDoctor.sort(orderingStrategy);
        QueueEntry next = waitingForDoctor.get(0);
        next.setStatus(QueueStatus.CALLED);
        return Optional.of(next);
    }

    // المريض دخل الكشف فعلياً
    public Result startConsultationForToken(String token) {
        QueueEntry entry = findByToken(token);
        if (entry == null) return Result.fail("Token not found.");

        entry.setStatus(QueueStatus.IN_CONSULTATION);
        appointmentRepo.findById(entry.getAppointmentId()).ifPresent(a -> {
            a.changeStatus(AppointmentStatus.IN_PROGRESS);
            appointmentRepo.save(a);
        });
        return Result.success("Patient is now in consultation.");
    }

    // المريض اتنادى عليه ومردش
    public Result markNoResponse(String token) {
        QueueEntry entry = findByToken(token);
        if (entry == null) return Result.fail("Token not found.");
        if (entry.getStatus() != QueueStatus.CALLED) {
            return Result.fail("Patient must be CALLED first before marking no-response.");
        }

        entry.setStatus(QueueStatus.REMOVED);
        return Result.success("Patient (" + token + ") removed due to no response.");
    }

    // عرض الطابور مرتب حسب الاستراتيجية الحالية
    public List<QueueEntry> getActiveQueue() {
        List<QueueEntry> active = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (e.getStatus() != QueueStatus.REMOVED) {
                active.add(e);
            }
        }
        active.sort(orderingStrategy);
        return active;
    }

    private QueueEntry findByToken(String token) {
        for (QueueEntry e : queue) {
            if (e.getToken().equals(token)) return e;
        }
        return null;
    }
}