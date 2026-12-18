package consultations;

import java.util.List;
import java.util.Optional;

public interface ConsultationRepository {
    List<Consultation> findAll();
    Optional<Consultation> findById(String id);
    List<Consultation> findByPatient(String patientId);
    void save(Consultation consultation);
}