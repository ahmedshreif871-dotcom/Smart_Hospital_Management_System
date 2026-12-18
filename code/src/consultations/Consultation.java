package consultations;

import java.time.LocalDate;

public class Consultation {
    private final String id;
    private final String patientId;
    private final String doctorId;
    private final String appointmentId;  
    private final LocalDate date;

    private String symptoms;
    private String bloodPressure;
    private double temperature;
    private int heartRate;
    private double weight;
    private String diagnosis;
    private String notes;
    private ConsultationStatus status;

   
    Consultation(ConsultationBuilder b) {
        this.id = b.id;
        this.patientId = b.patientId;
        this.doctorId = b.doctorId;
        this.appointmentId = b.appointmentId;
        this.date = b.date;
        this.symptoms = b.symptoms;
        this.bloodPressure = b.bloodPressure;
        this.temperature = b.temperature;
        this.heartRate = b.heartRate;
        this.weight = b.weight;
        this.diagnosis = b.diagnosis;
        this.notes = b.notes;
        this.status = b.status;
    }

    public void recordDetails(String symptoms, String bloodPressure, double temperature,
                              int heartRate, double weight, String diagnosis, String notes) {
        this.symptoms = symptoms;
        this.bloodPressure = bloodPressure;
        this.temperature = temperature;
        this.heartRate = heartRate;
        this.weight = weight;
        this.diagnosis = diagnosis;
        this.notes = notes;
    }

    public boolean complete() {
        if (status != ConsultationStatus.IN_PROGRESS) return false;
        status = ConsultationStatus.COMPLETED;
        return true;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public String getAppointmentId() { return appointmentId; }
    public LocalDate getDate() { return date; }
    public String getSymptoms() { return symptoms; }
    public String getBloodPressure() { return bloodPressure; }
    public double getTemperature() { return temperature; }
    public int getHeartRate() { return heartRate; }
    public double getWeight() { return weight; }
    public String getDiagnosis() { return diagnosis; }
    public String getNotes() { return notes; }
    public ConsultationStatus getStatus() { return status; }
}