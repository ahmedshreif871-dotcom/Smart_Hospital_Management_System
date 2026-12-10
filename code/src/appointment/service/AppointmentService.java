package appointment.service;

import appointment.model.*;
import appointment.repository.AppointmentRepository;
import appointment.service.ExternalLookup.DoctorLookup;
import appointment.service.ExternalLookup.PatientLookup;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AppointmentService {
    private final AppointmentRepository repo;
    private final PatientLookup patients;
    private final DoctorLookup doctors;

    public AppointmentService(AppointmentRepository repo, PatientLookup patients, DoctorLookup doctors) {
        this.repo = repo;
        this.patients = patients;
        this.doctors = doctors;
    }

    public Result book(String patientId, String doctorId, TimeSlot slot) {
        if (!patients.exists(patientId)) {
            return Result.fail("Patient not found.");
        }
        if (!doctors.existsAndActive(doctorId)) {
            return Result.fail("Doctor not found or inactive.");
        }
        if (!slot.start().isBefore(slot.end())) {
            return Result.fail("Invalid time slot.");
        }
        if (!isWithinWorkingHours(doctorId, slot)) {
            return Result.fail("Selected time is outside doctor's working hours.");
        }
        if (hasOverlap(doctorId, slot, null)) {
            return Result.fail("Doctor already has an appointment in this time slot.");
        }

        String id = "APT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Appointment appointment = new Appointment(id, patientId, doctorId, slot);
        repo.save(appointment);
        return Result.success("Appointment booked successfully (" + id + ").");
    }

    public Result reschedule(String appointmentId, TimeSlot newSlot) {
        Optional<Appointment> opt = repo.findById(appointmentId);
        if (opt.isEmpty()) return Result.fail("Appointment not found.");

        Appointment a = opt.get();
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            return Result.fail("Only BOOKED appointments can be rescheduled.");
        }
        if (!isWithinWorkingHours(a.getDoctorId(), newSlot)) {
            return Result.fail("New time is outside doctor's working hours.");
        }
        if (hasOverlap(a.getDoctorId(), newSlot, a.getId())) {
            return Result.fail("Doctor is busy in the new time slot.");
        }

        a.reschedule(newSlot);
        repo.save(a);
        return Result.success("Appointment rescheduled.");
    }

    public Result cancel(String appointmentId) {
        return updateStatus(appointmentId, AppointmentStatus.CANCELLED, "Appointment cancelled.");
    }

    public Result markNoShow(String appointmentId) {
        return updateStatus(appointmentId, AppointmentStatus.NO_SHOW, "Marked as No-Show.");
    }

    public Result startConsultation(String appointmentId) {
        return updateStatus(appointmentId, AppointmentStatus.IN_PROGRESS, "Consultation started.");
    }

    public Result completeConsultation(String appointmentId) {
        return updateStatus(appointmentId, AppointmentStatus.COMPLETED, "Consultation completed.");
    }

    // ميثود مساعدة لعرض المواعيد المتاحة لدكتور في يوم معين (بافتراض الكشف 30 دقيقة)
    public List<TimeSlot> getAvailableSlots(String doctorId, LocalDate date, int slotMinutes) {
        List<TimeSlot> available = new ArrayList<>();
        if (!doctors.existsAndActive(doctorId)) return available;

        LocalTime current = doctors.getWorkStart(doctorId);
        LocalTime end = doctors.getWorkEnd(doctorId);

        while (!current.plusMinutes(slotMinutes).isAfter(end)) {
            TimeSlot candidate = new TimeSlot(date, current, current.plusMinutes(slotMinutes));
            if (!hasOverlap(doctorId, candidate, null)) {
                available.add(candidate);
            }
            current = current.plusMinutes(slotMinutes);
        }
        return available;
    }

    public List<Appointment> getDoctorSchedule(String doctorId, LocalDate date) {
        return repo.findByDoctorAndDate(doctorId, date);
    }

    public List<Appointment> getAllAppointments() {
        return repo.findAll();
    }

    private Result updateStatus(String appointmentId, AppointmentStatus next, String successMsg) {
        Optional<Appointment> opt = repo.findById(appointmentId);
        if (opt.isEmpty()) return Result.fail("Appointment not found.");

        Appointment a = opt.get();
        if (!a.changeStatus(next)) {
            return Result.fail("Cannot change status from " + a.getStatus() + " to " + next + ".");
        }
        repo.save(a);
        return Result.success(successMsg);
    }

    private boolean isWithinWorkingHours(String doctorId, TimeSlot slot) {
        LocalTime workStart = doctors.getWorkStart(doctorId);
        LocalTime workEnd = doctors.getWorkEnd(doctorId);
        return !slot.start().isBefore(workStart) && !slot.end().isAfter(workEnd);
    }

    private boolean hasOverlap(String doctorId, TimeSlot slot, String ignoreAppointmentId) {
        for (Appointment existing : repo.findByDoctorAndDate(doctorId, slot.date())) {
            if (existing.getId().equals(ignoreAppointmentId)) continue;
            // المواعيد الملغاة أو اللي محضرتش مبتحجزش وقت الدكتور
            if (existing.getStatus() == AppointmentStatus.CANCELLED || existing.getStatus() == AppointmentStatus.NO_SHOW) {
                continue;
            }
            if (existing.getSlot().overlaps(slot)) {
                return true;
            }
        }
        return false;
    }
}