// InMemoryAppointmentRepository.java
package appointment.repository;

import appointment.model.Appointment;
import java.time.LocalDate;
import java.util.*;

public class InMemoryAppointmentRepository implements AppointmentRepository {
    private final Map<String, Appointment> storage = new HashMap<>();

    @Override
    public void save(Appointment appointment) {
        storage.put(appointment.getId(), appointment);
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : storage.values()) {
            if (a.getDoctorId().equals(doctorId) && a.getSlot().date().equals(date)) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<>(storage.values());
    }
}