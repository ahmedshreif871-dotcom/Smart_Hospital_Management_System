package prescriptions;

import hospital.DataFiles;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stores prescriptions in data/prescriptions.txt.
 * A prescription is one "P" line followed by one "I" line per medicine:
 *   P|id|consultationId|patientId|doctorId|date|status
 *   I|medicineId|name|dosage|frequency|days|instructions|quantity|dispensed
 */
public class PrescriptionRepository {

    private static final Object LOCK = new Object();   // one writer at a time
    private final Path file = DataFiles.file("prescriptions.txt");

    public PrescriptionRepository() {
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create prescriptions file", e);
        }
    }

    public List<Prescription> findAll() {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read prescriptions file", e);
        }
        List<Prescription> out = new ArrayList<>();
        PrescriptionBuilder current = null;
        String lastLine = "";
        try {
            for (String line : lines) {
                if (line.isBlank()) continue;
                lastLine = line;
                String[] f = line.split("\\|", -1);
                if (f[0].equals("P") && f.length == 7) {
                    if (current != null) out.add(current.build());
                    current = new PrescriptionBuilder().id(f[1]).consultationId(f[2]).patientId(f[3])
                            .doctorId(f[4]).date(LocalDate.parse(f[5])).status(PrescriptionStatus.valueOf(f[6]));
                } else if (f[0].equals("I") && f.length == 9 && current != null) {
                    current.addLoadedItem(new PrescriptionItem(Integer.parseInt(f[1]), f[2], f[3], f[4],
                            Integer.parseInt(f[5]), f[6], Integer.parseInt(f[7]), Integer.parseInt(f[8])));
                } else {
                    throw new IllegalStateException("bad line");
                }
            }
            if (current != null) out.add(current.build());
        } catch (RuntimeException e) {
            // A damaged file stops the operation; we never rewrite it and lose records silently.
            throw new IllegalStateException("prescriptions.txt is damaged near: " + lastLine, e);
        }
        return out;
    }

    public Optional<Prescription> findById(String id) {
        for (Prescription p : findAll()) if (p.getId().equals(id)) return Optional.of(p);
        return Optional.empty();
    }

    public List<Prescription> findByPatient(String patientId) {
        List<Prescription> out = new ArrayList<>();
        for (Prescription p : findAll()) if (p.getPatientId().equals(patientId)) out.add(p);
        return out;
    }

    /** Prescriptions that still need the pharmacy's attention. */
    public List<Prescription> findPending() {
        List<Prescription> out = new ArrayList<>();
        for (Prescription p : findAll())
            if (p.getStatus() == PrescriptionStatus.PENDING || p.getStatus() == PrescriptionStatus.PARTIALLY_DISPENSED)
                out.add(p);
        return out;
    }

    /** Inserts the prescription, or replaces the one with the same id. */
    public void save(Prescription p) {
        synchronized (LOCK) {
            List<Prescription> all = findAll();
            all.removeIf(old -> old.getId().equals(p.getId()));
            all.add(p);
            writeAll(all);
        }
    }

    public void delete(String id) {
        synchronized (LOCK) {
            List<Prescription> all = findAll();
            all.removeIf(old -> old.getId().equals(id));
            writeAll(all);
        }
    }

    public String nextId() {
        int max = 0;
        for (Prescription p : findAll()) {
            try {
                max = Math.max(max, Integer.parseInt(p.getId().replace("RX-", "")));
            } catch (NumberFormatException ignored) { }
        }
        return String.format(java.util.Locale.ROOT, "RX-%04d", max + 1);
    }

    private void writeAll(List<Prescription> all) {
        List<String> lines = new ArrayList<>();
        for (Prescription p : all) {
            lines.add(String.join("|", "P", p.getId(), p.getConsultationId(), p.getPatientId(),
                    p.getDoctorId(), p.getDate().toString(), p.getStatus().name()));
            for (PrescriptionItem i : p.getItems())
                lines.add(String.join("|", "I", String.valueOf(i.getMedicineId()), i.getMedicineName(),
                        i.getDosage(), i.getFrequency(), String.valueOf(i.getDurationDays()),
                        i.getInstructions(), String.valueOf(i.getQuantity()),
                        String.valueOf(i.getDispensedQuantity())));
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save prescriptions file", e);
        }
    }
}
