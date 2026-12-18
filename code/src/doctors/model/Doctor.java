package doctors.model;
import java.time.LocalTime; import java.util.*;
public class Doctor {
 private String id,name,phone,department,specialty,workingDays; private LocalTime start,end; private int duration; private double fee; private boolean active;
 public Doctor(String id,String name,String phone,String department,String specialty,String days,LocalTime start,LocalTime end,int duration,double fee,boolean active){this.id=id;this.name=name;this.phone=phone;this.department=department;this.specialty=specialty;this.workingDays=days;this.start=start;this.end=end;this.duration=duration;this.fee=fee;this.active=active;}
 public String getId(){return id;} public String getName(){return name;} public String getPhone(){return phone;} public String getDepartment(){return department;} public String getSpecialty(){return specialty;} public String getWorkingDays(){return workingDays;} public LocalTime getStart(){return start;} public LocalTime getEnd(){return end;} public int getDuration(){return duration;} public double getFee(){return fee;} public boolean isActive(){return active;}
 public void update(String n,String p,String dep,String spec,String days,LocalTime s,LocalTime e,int d,double f){name=n;phone=p;department=dep;specialty=spec;workingDays=days;start=s;end=e;duration=d;fee=f;}
 public void deactivate(){active=false;}
 public void activate(){active=true;}
}
