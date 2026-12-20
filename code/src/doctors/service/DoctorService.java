package doctors.service;
import doctors.model.Doctor;import doctors.repository.*;import java.time.LocalTime;import java.util.*;
public class DoctorService {
 private final DoctorRepository repo;private final DepartmentRepository departments;
 public DoctorService(DoctorRepository r,DepartmentRepository d){repo=r;departments=d;}
 public List<Doctor> getAll(){return repo.findAll();}public List<String> getDepartments(){return departments.getAll();}public void addDepartment(String n){departments.add(n);}public Optional<Doctor> find(String id){return repo.findById(id);}
 public List<Doctor> search(String field,String value){String q=value.toLowerCase();List<Doctor> out=new ArrayList<>();for(Doctor d:getAll()){String v=field.equals("Doctor ID")?d.getId():field.equals("Name")?d.getName():d.getPhone();if(v.toLowerCase().contains(q))out.add(d);}return out;}
 public Doctor add(String n,String p,String dep,String spec,String days,String start,String end,String duration,String fee){validate(n,p,dep,spec,days,start,end,duration,fee);Doctor d=new Doctor(nextId(),n.trim(),p.trim(),dep,spec,days,LocalTime.parse(start),LocalTime.parse(end),Integer.parseInt(duration),Double.parseDouble(fee),true);repo.save(d);return d;}
 public void edit(String id,String n,String p,String dep,String spec,String days,String start,String end,String duration,String fee){Doctor d=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Doctor not found."));validate(n,p,dep,spec,days,start,end,duration,fee);d.update(n.trim(),p.trim(),dep,spec,days,LocalTime.parse(start),LocalTime.parse(end),Integer.parseInt(duration),Double.parseDouble(fee));repo.save(d);}
 public void deactivate(String id){Doctor d=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Doctor not found."));d.deactivate();repo.save(d);}
public void activate(String id){Doctor d=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Doctor not found."));d.activate();repo.save(d);}
 private void validate(String n,String p,String dep,String spec,String days,String s,String e,String dur,String fee){try{if(n.isBlank()||p.isBlank()||spec.isBlank()||days.isBlank()||!departments.getAll().contains(dep))throw new IllegalArgumentException();LocalTime a=LocalTime.parse(s),b=LocalTime.parse(e);int m=Integer.parseInt(dur);double f=Double.parseDouble(fee);if(!a.isBefore(b)||m<=0||f<0||!Double.isFinite(f))throw new IllegalArgumentException();}catch(Exception ex){throw new IllegalArgumentException("Check all doctor fields. Use HH:mm times, positive appointment duration and a valid fee.");}}
 private String nextId(){int max=0;for(Doctor d:getAll())try{max=Math.max(max,Integer.parseInt(d.getId().replace("D-","")));}catch(Exception ignored){}return String.format(java.util.Locale.ROOT, "D-%04d",max+1);}
}
