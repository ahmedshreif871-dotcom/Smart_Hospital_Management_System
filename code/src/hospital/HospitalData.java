package hospital;
import patients.service.PatientService;import patients.repository.TextPatientRepository;import doctors.service.DoctorService;import doctors.repository.*;
public class HospitalData {
 public static final PatientService PATIENTS=new PatientService(new TextPatientRepository());
 public static final DoctorService DOCTORS=new DoctorService(new TextDoctorRepository(),new DepartmentRepository());
 private HospitalData(){}
}
