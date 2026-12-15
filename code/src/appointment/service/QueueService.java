package appointment.service;

import appointment.model.*;
import appointment.model.QueueEntry.Priority;
import appointment.model.QueueEntry.Status;
import appointment.repository.AppointmentRepository;

import java.time.LocalTime;
import java.util.*;

public class QueueService {
    private final AppointmentRepository appointmentRepo;
    private final List<QueueEntry> queue = new ArrayList<>();
    private Comparator<QueueEntry> strategy; // Strategy Pattern
    private int counter = 1;

    public static final Comparator<QueueEntry> BY_PRIORITY = Comparator
            .comparing(QueueEntry::getPriority).reversed()
            .thenComparing(QueueEntry::getCheckInTime);

    public QueueService(AppointmentRepository appointmentRepo) {
        this.appointmentRepo = appointmentRepo;
        this.strategy = BY_PRIORITY;
    }

    public void setOrderingStrategy(Comparator<QueueEntry> strategy) {
        this.strategy = strategy;
    }

    public String checkIn(String appointmentId, Priority priority) {
        Optional<Appointment> opt = appointmentRepo.findById(appointmentId);
        if (opt.isEmpty()) return "Appointment not found.";

        Appointment a = opt.get();
        if (!a.changeStatus(AppointmentStatus.CHECKED_IN)) {
            return "Cannot check-in from status: " + a.getStatus();
        }
        appointmentRepo.save(a);

        String token = String.format("A-%03d", counter++);
        queue.add(new QueueEntry(token, a.getId(), a.getPatientId(), a.getDoctorId(), priority, LocalTime.now()));
        return "OK";
    }

    public Optional<QueueEntry> callNext(String doctorId) {
        List<QueueEntry> waiting = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (e.getDoctorId().equals(doctorId) && e.getStatus() == Status.WAITING) waiting.add(e);
        }
        if (waiting.isEmpty()) return Optional.empty();

        waiting.sort(strategy);
        QueueEntry next = waiting.get(0);
        next.setStatus(Status.CALLED);
        return Optional.of(next);
    }

    public String startConsultation(String token) {
        QueueEntry e = findByToken(token);
        if (e == null) return "Token not found.";
        if (e.getStatus() != Status.CALLED) return "Patient must be CALLED first.";
        e.setStatus(Status.IN_CONSULTATION);
        appointmentRepo.findById(e.getAppointmentId()).ifPresent(a -> {
            a.changeStatus(AppointmentStatus.IN_PROGRESS);
            appointmentRepo.save(a);
        });
        return "OK";
    }

    public String markNoResponse(String token) {
        QueueEntry e = findByToken(token);
        if (e == null) return "Token not found.";
        if (e.getStatus() != Status.CALLED) return "Patient must be CALLED first.";
        e.setStatus(Status.REMOVED);
        return "OK";
    }

    public List<QueueEntry> getActiveQueue() {
        List<QueueEntry> active = new ArrayList<>();
        for (QueueEntry e : queue) {
            if (e.getStatus() != Status.REMOVED) active.add(e);
        }
        active.sort(strategy);
        return active;
    }

    private QueueEntry findByToken(String token) {
        for (QueueEntry e : queue) {
            if (e.getToken().equals(token)) return e;
        }
        return null;
    }
}