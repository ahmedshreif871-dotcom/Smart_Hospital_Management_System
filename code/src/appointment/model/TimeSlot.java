package appointment.model;
import java.time.LocalDate;
import java.time.LocalTime;

public record TimeSlot(LocalDate date, LocalTime start, LocalTime end) {
    public boolean overlaps(TimeSlot o) {
        return date.equals(o.date) && start.isBefore(o.end) && o.start.isBefore(end);
    }
}

// (record) here to replace writing private final date ... start ....end and methods etc