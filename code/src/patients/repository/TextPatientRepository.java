package patients.repository;
import patients.model.Patient; import java.io.*; import java.nio.file.*; import java.time.LocalDate; import java.util.*;
public class TextPatientRepository implements PatientRepository {
 private final Path file=hospital.DataFiles.file("patients.txt");
 public TextPatientRepository(){try{Files.createDirectories(file.getParent());if(!Files.exists(file))Files.createFile(file);}catch(IOException e){throw new IllegalStateException("Cannot create patients file",e);}}
 public List<Patient> findAll(){List<Patient> out=new ArrayList<>();try(BufferedReader r=Files.newBufferedReader(file)){String line;while((line=r.readLine())!=null){String[] x=line.split("\\|",-1);if(x.length!=7)continue;try{out.add(new Patient(x[0],x[1],x[2],x[3],LocalDate.parse(x[4]),x[5],Boolean.parseBoolean(x[6])));}catch(Exception ignored){}}}catch(IOException e){throw new IllegalStateException("Cannot read patients file",e);}return out;}
 public Optional<Patient> findById(String id){return findAll().stream().filter(p->p.getId().equalsIgnoreCase(id)).findFirst();}
 public void save(Patient p){List<Patient> all=findAll();all.removeIf(old->old.getId().equals(p.getId()));all.add(p);try(BufferedWriter w=Files.newBufferedWriter(file)){for(Patient x:all)w.write(String.join("|",x.getId(),clean(x.getName()),clean(x.getPhone()),clean(x.getAddress()),x.getDateOfBirth().toString(),clean(x.getEmergencyContact()),String.valueOf(x.isActive()))+"\n");}catch(IOException e){throw new IllegalStateException("Cannot save patients file",e);}}
 private String clean(String s){return s.replace("|","/").replace("\n"," ");}
}
