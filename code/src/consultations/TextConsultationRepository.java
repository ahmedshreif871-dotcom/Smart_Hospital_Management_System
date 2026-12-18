package consultations;

import hospital.DataFiles;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class TextConsultationRepository implements ConsultationRepository {

    private final Path file = DataFiles.file("consultations.txt");

    public TextConsultationRepository() {
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create consultations file", e);
        }
    }

    @Override
    public List<Consultation> findAll() {
        List<Consultation> out = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] f = line.split("\\|", -1);
                if (f.length != 13) continue;          // سطر فاضي أو تالف: نتجاهله
                try {
                    out.add(parse(f));
                } catch (RuntimeException ignored) { }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read consultations file", e);
        }
        return out;
    }

    @Override
    public Optional<Consultation> findById(String id) {
        return findAll().stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public List<Consultation> findByPatient(String patientId) {
        List<Consultation> out = new ArrayList<>();
        for (Consultation c : findAll())
            if (c.getPatientId().equals(patientId)) out.add(c);
        return out;
    }

    @Override
    public void save(Consultation c) {
        List<Consultation> all = findAll();
        all.removeIf(old -> old.getId().equals(c.getId()));  
        all.add(c);

        List<String> lines = new ArrayList<>();
        for (Consultation x : all) lines.add(format(x));
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save consultations file", e);
        }
    }

    private String format(Consultation c) {
        return String.join("|",
                c.getId(), c.getPatientId(), c.getDoctorId(), c.getAppointmentId(),
                c.getDate().toString(),
                c.getSymptoms(), c.getBloodPressure(),
                String.valueOf(c.getTemperature()), String.valueOf(c.getHeartRate()),
                String.valueOf(c.getWeight()),
                c.getDiagnosis(), c.getNotes(),
                c.getStatus().name());
    }

    private Consultation parse(String[] f) {
        return new ConsultationBuilder()
                .id(f[0]).patientId(f[1]).doctorId(f[2]).appointmentId(f[3])
                .date(LocalDate.parse(f[4]))
                .symptoms(f[5]).bloodPressure(f[6])
                .temperature(Double.parseDouble(f[7]))
                .heartRate(Integer.parseInt(f[8]))
                .weight(Double.parseDouble(f[9]))
                .diagnosis(f[10]).notes(f[11])
                .status(ConsultationStatus.valueOf(f[12]))
                .build();
    }
}