package patients.model;
import java.time.LocalDate;

public class Patient {
    private String id, name, phone, address, emergencyContact;
    private LocalDate dateOfBirth;
    private boolean active;
    public Patient(String id, String name, String phone, String address, LocalDate dateOfBirth, String emergencyContact, boolean active) {
        this.id=id; this.name=name; this.phone=phone; this.address=address; this.dateOfBirth=dateOfBirth; this.emergencyContact=emergencyContact; this.active=active;
    }
    public String getId(){return id;} public String getName(){return name;} public String getPhone(){return phone;}
    public String getAddress(){return address;} public LocalDate getDateOfBirth(){return dateOfBirth;}
    public String getEmergencyContact(){return emergencyContact;} public boolean isActive(){return active;}
    public void update(String name,String phone,String address,LocalDate dob,String emergency){this.name=name;this.phone=phone;this.address=address;this.dateOfBirth=dob;this.emergencyContact=emergency;}
    public void deactivate(){active=false;}
    public void activate(){active=true;}
}
