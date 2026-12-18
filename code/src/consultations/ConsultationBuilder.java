package consultations;

import java.time.LocalDate;

public class ConsultationBuilder {
  
    String id, patientId, doctorId;
    String appointmentId = "", symptoms = "", bloodPressure = "", diagnosis = "", notes = "";
    LocalDate date = LocalDate.now();
    double temperature, weight;
    int heartRate;
    ConsultationStatus status = ConsultationStatus.IN_PROGRESS;

    public ConsultationBuilder id(String v) { this.id = v; return this; }
    public ConsultationBuilder patientId(String v) { this.patientId = v; return this; }
    public ConsultationBuilder doctorId(String v) { this.doctorId = v; return this; }
    public ConsultationBuilder appointmentId(String v) { this.appointmentId = v; return this; }
    public ConsultationBuilder date(LocalDate v) { this.date = v; return this; }
    public ConsultationBuilder symptoms(String v) { this.symptoms = v; return this; }
    public ConsultationBuilder bloodPressure(String v) { this.bloodPressure = v; return this; }
    public ConsultationBuilder temperature(double v) { this.temperature = v; return this; }
    public ConsultationBuilder heartRate(int v) { this.heartRate = v; return this; }
    public ConsultationBuilder weight(double v) { this.weight = v; return this; }
    public ConsultationBuilder diagnosis(String v) { this.diagnosis = v; return this; }
    public ConsultationBuilder notes(String v) { this.notes = v; return this; }
    public ConsultationBuilder status(ConsultationStatus v) { this.status = v; return this; }

    public Consultation build() {
        if (isBlank(id) || isBlank(patientId) || isBlank(doctorId) || date == null)
            throw new IllegalStateException("Consultation needs an id, patient, doctor and date.");
        return new Consultation(this);
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
