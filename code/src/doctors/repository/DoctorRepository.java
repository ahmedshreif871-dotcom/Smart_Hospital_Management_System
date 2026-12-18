package doctors.repository;
import doctors.model.Doctor; import java.util.*;
public interface DoctorRepository {List<Doctor> findAll(); Optional<Doctor> findById(String id); void save(Doctor doctor);}
