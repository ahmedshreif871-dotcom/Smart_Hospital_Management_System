package appointment.service;

import java.time.LocalTime;

public class ExternalLookup {

    public interface PatientLookup {
        boolean exists(String patientId);
    }

    public interface DoctorLookup {
        boolean existsAndActive(String doctorId);
        LocalTime getWorkStart(String doctorId);
        LocalTime getWorkEnd(String doctorId);
    }
}