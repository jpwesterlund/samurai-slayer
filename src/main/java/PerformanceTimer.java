import java.time.Duration;
import java.time.Instant;

public final class PerformanceTimer {

    // Utility class; prevent instantiation
    private PerformanceTimer() {
    }

    /**
     * Calculates telapsed time between two points in milliseconds
     *
     * @param start starting timestamp
     * @param end   ending timestamp
     * @return elapsed time in milliseconds
     */
    public static long elapsedMillis(Instant start, Instant end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Start and end times cannot be null.");
        }

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "End time cannot occur before start time.");
        }

        return Duration.between(start, end).toMillis();
    }
}