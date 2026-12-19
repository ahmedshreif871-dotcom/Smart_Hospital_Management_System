package appointment.repository;

import appointment.model.Appointment;
import appointment.model.AppointmentStatus;
import appointment.model.TimeSlot;
import hospital.DataFiles;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stores appointments in data/appointments.txt, one line per appointment:
 * id|patientId|doctorId|date|start|end|STATUS
 */
public class FileAppointmentRepository implements AppointmentRepository {

    private final Path file = DataFiles.file("appointments.txt");

    public FileAppointmentRepository() {
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the appointments file", e);
        }
    }

    @Override
    public synchronized void save(Appointment appointment) {
        List<Appointment> all = findAll();
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(appointment.getId())) {
                all.set(i, appointment);
                replaced = true;
                break;
            }
        }
        if (!replaced) all.add(appointment);
        writeAll(all);
    }

    @Override
    public synchronized Optional<Appointment> findById(String id) {
        for (Appointment a : findAll()) {
            if (a.getId().equals(id)) return Optional.of(a);
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : findAll()) {
            if (a.getDoctorId().equals(doctorId) && a.getSlot().date().equals(date)) result.add(a);
        }
        return result;
    }

    @Override
    public synchronized List<Appointment> findAll() {
        List<Appointment> out = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] x = line.split("\\|", -1);
                if (x.length != 7) continue;               // skip broken lines
                try {
                    TimeSlot slot = new TimeSlot(LocalDate.parse(x[3]), LocalTime.parse(x[4]), LocalTime.parse(x[5]));
                    out.add(new Appointment(x[0], x[1], x[2], slot, AppointmentStatus.valueOf(x[6])));
                } catch (RuntimeException ignored) {
                    // corrupted line (bad date or status): skip it, keep the rest
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the appointments file", e);
        }
        return out;
    }

    /** Writes to a temp file first, then replaces the real file, so a failed save never leaves a half-written file. */
    private void writeAll(List<Appointment> all) {
        List<String> lines = new ArrayList<>();
        for (Appointment a : all) {
            TimeSlot s = a.getSlot();
            lines.add(String.join("|", a.getId(), a.getPatientId(), a.getDoctorId(),
                    s.date().toString(), s.start().toString(), s.end().toString(), a.getStatus().name()));
        }
        try {
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(tmp, lines);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save the appointments file", e);
        }
    }
}
