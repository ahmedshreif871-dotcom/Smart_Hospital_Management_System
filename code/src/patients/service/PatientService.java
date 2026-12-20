package patients.service;
import patients.model.Patient; import patients.repository.PatientRepository; import java.time.LocalDate; import java.util.*;
public class PatientService {
 private final PatientRepository repo;
 public PatientService(PatientRepository repo){this.repo=repo;}
 public List<Patient> getAll(){return repo.findAll();}
 public Optional<Patient> find(String id){return repo.findById(id);}
 public List<Patient> search(String field,String value){String q=value.toLowerCase();List<Patient> out=new ArrayList<>();for(Patient p:getAll()){String v=field.equals("Patient ID")?p.getId():field.equals("Name")?p.getName():p.getPhone();if(v.toLowerCase().contains(q))out.add(p);}return out;}
 public Patient add(String name,String phone,String address,LocalDate dob,String emergency){validate(name,phone,address,dob,emergency,null);String id=nextId();Patient p=new Patient(id,name.trim(),phone.trim(),address.trim(),dob,emergency.trim(),true);repo.save(p);billing.util.ActivityLog.getInstance().add(billing.util.ActivityLog.PATIENT,"New patient registered: "+id+" - "+p.getName());return p;}
 public void edit(String id,String name,String phone,String address,LocalDate dob,String emergency){Patient p=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Patient not found."));validate(name,phone,address,dob,emergency,id);p.update(name.trim(),phone.trim(),address.trim(),dob,emergency.trim());repo.save(p);}
 public void deactivate(String id){Patient p=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Patient not found."));p.deactivate();repo.save(p);}
public void activate(String id){Patient p=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Patient not found."));for(Patient o:getAll())if(o.isActive()&&o.getPhone().equals(p.getPhone())&&!o.getId().equals(id))throw new IllegalArgumentException("Cannot activate: another active patient already uses this phone number.");p.activate();repo.save(p);}
 private void validate(String n,String ph,String a,LocalDate d,String e,String ignore){if(n==null||n.isBlank()||ph==null||ph.isBlank()||a==null||a.isBlank()||e==null||e.isBlank()||d==null)throw new IllegalArgumentException("All patient fields are required.");if(!ph.matches("[+0-9() -]{7,20}"))throw new IllegalArgumentException("Enter a valid phone number.");if(d.isAfter(LocalDate.now()))throw new IllegalArgumentException("Date of birth cannot be in the future.");for(Patient p:getAll())if(p.isActive()&&p.getPhone().equals(ph.trim())&&!p.getId().equals(ignore))throw new IllegalArgumentException("An active patient already uses this phone number.");}
 private String nextId(){int max=0;for(Patient p:getAll())try{max=Math.max(max,Integer.parseInt(p.getId().replace("P-","")));}catch(Exception ignored){}return String.format(java.util.Locale.ROOT, "P-%04d",max+1);}
}
