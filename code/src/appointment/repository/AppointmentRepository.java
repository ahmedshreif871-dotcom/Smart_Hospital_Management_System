// AppointmentRepository.java
package appointment.repository;

import appointment.model.Appointment;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository {
    void save(Appointment appointment);
    Optional<Appointment> findById(String id);
    List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date);
    List<Appointment> findAll();
}