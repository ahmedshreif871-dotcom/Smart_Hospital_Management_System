package appointment.service;

import appointment.model.*;
import appointment.repository.AppointmentRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class AppointmentService {
    // Interfaces صغيرة لربط الموديول بشغل الشخص الأول (Interface Segregation Principle)
    public interface PatientLookup {
        boolean exists(String patientId);
    }

    public interface DoctorLookup {
        boolean existsAndActive(String doctorId);
        LocalTime getWorkStart(String doctorId);
        LocalTime getWorkEnd(String doctorId);
        /** Whether the doctor works on this day of the week. Default: every day. */
        default boolean worksOn(String doctorId, DayOfWeek day) { return true; }
    }

    private final AppointmentRepository repo;
    private final PatientLookup patients;
    private final DoctorLookup doctors;

    public AppointmentService(AppointmentRepository repo, PatientLookup patients, DoctorLookup doctors) {
        this.repo = repo;
        this.patients = patients;
        this.doctors = doctors;
    }

    public String book(String patientId, String doctorId, TimeSlot slot) {
    if (!patients.exists(patientId)) return "Patient not found.";
    if (!doctors.existsAndActive(doctorId)) return "Doctor not found or inactive.";
    String error = validateSlot(patientId, doctorId, slot, null);
    if (error != null) return error;

    String id = "APT-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
    String result = save(new Appointment(id, patientId, doctorId, slot));
    if (result.equals("OK")) billing.util.ActivityLog.getInstance().add(billing.util.ActivityLog.APPOINTMENT, "Appointment " + id + " booked for patient " + patientId);
    return result;
    }

    public String reschedule(String appointmentId, TimeSlot newSlot) {
        Optional<Appointment> opt = repo.findById(appointmentId);
        if (opt.isEmpty()) return "Appointment not found.";

        Appointment a = opt.get();
        if (a.getStatus() != AppointmentStatus.BOOKED) return "Only BOOKED appointments can be rescheduled.";
        String error = validateSlot(a.getPatientId(), a.getDoctorId(), newSlot, a.getId());
        if (error != null) return error;

        a.reschedule(newSlot);
        return save(a);
    }

    private String validateSlot(String patientId, String doctorId, TimeSlot slot, String ignoreId) {
        if (!slot.start().isBefore(slot.end())) return "Invalid time slot.";
        if (isPastDate(slot)) return "Cannot book or move an appointment to a past date.";
        if (!doctors.worksOn(doctorId, slot.date().getDayOfWeek())) return "Doctor does not work on " + slot.date().getDayOfWeek() + ".";
        if (!isWithinWorkingHours(doctorId, slot)) return "Outside doctor's working hours.";
        if (hasOverlap(doctorId, slot, ignoreId)) return "Doctor is busy in this time slot.";
        if (patientHasOverlap(patientId, slot, ignoreId)) return "Patient already has an appointment at this time.";
        return null;
    }

    public String cancel(String appointmentId) {
        String result = changeStatus(appointmentId, AppointmentStatus.CANCELLED);
        if (result.equals("OK")) billing.util.ActivityLog.getInstance().add(billing.util.ActivityLog.APPOINTMENT, "Appointment " + appointmentId + " cancelled");
        return result;
    }

    public String markNoShow(String appointmentId) {
        return changeStatus(appointmentId, AppointmentStatus.NO_SHOW);
    }

    public String complete(String appointmentId) {
        return changeStatus(appointmentId, AppointmentStatus.COMPLETED);
    }

    public List<TimeSlot> getAvailableSlots(String doctorId, LocalDate date, int minutes) {
        List<TimeSlot> list = new ArrayList<>();
        if (!doctors.existsAndActive(doctorId) || minutes <= 0) return list;
        if (!doctors.worksOn(doctorId, date.getDayOfWeek())) return list;

        LocalTime cur = doctors.getWorkStart(doctorId);
        LocalTime end = doctors.getWorkEnd(doctorId);
        while (!cur.plusMinutes(minutes).isAfter(end)) {
            TimeSlot candidate = new TimeSlot(date, cur, cur.plusMinutes(minutes));
            if (!hasOverlap(doctorId, candidate, null)) list.add(candidate);
            cur = cur.plusMinutes(minutes);
        }
        return list;
    }

    public List<Appointment> getAllAppointments() {
        return repo.findAll();
    }

    private String changeStatus(String id, AppointmentStatus next) {
        Optional<Appointment> opt = repo.findById(id);
        if (opt.isEmpty()) return "Appointment not found.";
        Appointment a = opt.get();
        if (!a.changeStatus(next)) return "Cannot move from " + a.getStatus() + " to " + next;
        return save(a);
    }

    /** Saves the appointment. Returns "OK", or a clear message if the file could not be saved. */
    private String save(Appointment a) {
        try {
            repo.save(a);
            return "OK";
        } catch (IllegalStateException ex) {
            return "Could not save data: " + ex.getMessage();
        }
    }

    private boolean isWithinWorkingHours(String doctorId, TimeSlot slot) {
        return !slot.start().isBefore(doctors.getWorkStart(doctorId))
            && !slot.end().isAfter(doctors.getWorkEnd(doctorId));
    }

    /** Only the date is checked, so a walk-in can still be booked for a slot earlier today. */
    private boolean isPastDate(TimeSlot slot) {
        return slot.date().isBefore(LocalDate.now());
    }

    /** True if this patient already has another active appointment that overlaps the slot (with any doctor). */
    private boolean patientHasOverlap(String patientId, TimeSlot slot, String ignoreId) {
        for (Appointment existing : repo.findAll()) {
            if (!existing.getPatientId().equals(patientId)) continue;
            if (existing.getId().equals(ignoreId)) continue;
            if (existing.getStatus() == AppointmentStatus.CANCELLED || existing.getStatus() == AppointmentStatus.NO_SHOW) continue;
            if (existing.getSlot().overlaps(slot)) return true;
        }
        return false;
    }

    private boolean hasOverlap(String doctorId, TimeSlot slot, String ignoreId) {
        for (Appointment existing : repo.findByDoctorAndDate(doctorId, slot.date())) {
            if (existing.getId().equals(ignoreId)) continue;
            if (existing.getStatus() == AppointmentStatus.CANCELLED || existing.getStatus() == AppointmentStatus.NO_SHOW) continue;
            if (existing.getSlot().overlaps(slot)) return true;
        }
        return false;
    }
}