package appointment.model;
import java.time.LocalDate;
import java.time.LocalTime;

public record TimeSlot(LocalDate date, LocalTime start, LocalTime end) {
    public boolean overlaps(TimeSlot o) {
        return date.equals(o.date) && start.isBefore(o.end) && o.start.isBefore(end);
    }

}