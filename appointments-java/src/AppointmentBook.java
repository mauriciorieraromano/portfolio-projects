import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Business rules: appointments of the same professional cannot overlap. */
public class AppointmentBook {
    public record Appointment(long id, String professional, String client, LocalDateTime start, int minutes) {
        LocalDateTime end() {
            return start.plusMinutes(minutes);
        }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    private final List<Appointment> appointments = new ArrayList<>();
    private long nextId = 1;

    public synchronized Appointment book(String professional, String client, LocalDateTime start, int minutes) {
        if (professional == null || professional.isBlank() || client == null || client.isBlank()) {
            throw new IllegalArgumentException("professional and client are required");
        }
        if (minutes < 5 || minutes > 480) {
            throw new IllegalArgumentException("minutes must be between 5 and 480");
        }
        Appointment candidate = new Appointment(nextId, professional.trim(), client.trim(), start, minutes);
        boolean overlaps = appointments.stream().anyMatch(a ->
                a.professional().equalsIgnoreCase(candidate.professional())
                        && a.start().isBefore(candidate.end())
                        && candidate.start().isBefore(a.end()));
        if (overlaps) {
            throw new ConflictException("That time is already booked");
        }
        appointments.add(candidate);
        nextId++;
        return candidate;
    }

    public synchronized boolean cancel(long id) {
        return appointments.removeIf(a -> a.id() == id);
    }

    public synchronized List<Appointment> list() {
        return appointments.stream().sorted(Comparator.comparing(Appointment::start)).toList();
    }
}
