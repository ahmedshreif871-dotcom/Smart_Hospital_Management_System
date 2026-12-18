package doctors.repository;
import doctors.model.Doctor; import java.io.*; import java.nio.file.*; import java.time.LocalTime; import java.util.*;
public class TextDoctorRepository implements DoctorRepository {
 private final Path file=hospital.DataFiles.file("doctors.txt");
 public TextDoctorRepository(){try{Files.createDirectories(file.getParent());if(!Files.exists(file))Files.createFile(file);}catch(IOException e){throw new IllegalStateException("Cannot create doctors file",e);}}
 public List<Doctor> findAll(){List<Doctor> out=new ArrayList<>();try(BufferedReader r=Files.newBufferedReader(file)){String line;while((line=r.readLine())!=null){String[] x=line.split("\\|",-1);if(x.length!=11)continue;try{out.add(new Doctor(x[0],x[1],x[2],x[3],x[4],x[5],LocalTime.parse(x[6]),LocalTime.parse(x[7]),Integer.parseInt(x[8]),Double.parseDouble(x[9]),Boolean.parseBoolean(x[10])));}catch(Exception ignored){}}}catch(IOException e){throw new IllegalStateException("Cannot read doctors file",e);}return out;}
 public Optional<Doctor> findById(String id){return findAll().stream().filter(d->d.getId().equalsIgnoreCase(id)).findFirst();}
 public void save(Doctor d){List<Doctor> all=findAll();all.removeIf(old->old.getId().equals(d.getId()));all.add(d);try(BufferedWriter w=Files.newBufferedWriter(file)){for(Doctor x:all)w.write(String.join("|",clean(x.getId()),clean(x.getName()),clean(x.getPhone()),clean(x.getDepartment()),clean(x.getSpecialty()),clean(x.getWorkingDays()),x.getStart().toString(),x.getEnd().toString(),String.valueOf(x.getDuration()),String.valueOf(x.getFee()),String.valueOf(x.isActive()))+"\n");}catch(IOException e){throw new IllegalStateException("Cannot save doctors file",e);}}
 private String clean(String s){return s.replace("|","/").replace("\n"," ");}
}
