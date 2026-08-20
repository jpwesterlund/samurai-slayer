import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class BattleLogger implements AutoCloseable {

    private final BufferedWriter writer;
    private final PrintStream console;

    /**
     * Creates battle logger that writes events to console
     * and specified log file
     *
     * A new battle replaces contents of existing log file
     *
     * @param logFilePath path of battle log
     * @throws IOException if the log file cannot be created/opened
     */
    public BattleLogger(Path logFilePath) throws IOException {
        if (logFilePath == null) {
            throw new IllegalArgumentException(
                    "Log file path cannot be null.");
        }

        console = System.out;

        writer = Files.newBufferedWriter(
                logFilePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
    }

    /**
     * Writes battle event to console and log file
     *
     * @param message battle event to record
     */
    public void log(String message) {
        if (message == null) {
            throw new IllegalArgumentException(
                    "Log message cannot be null.");
        }

        console.println(message);

        try {
            writer.write(message);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to write to battle log.", e);
        }
    }

    /**
     * Writes blank line to output destinations
     */
    public void logBlankLine() {
        console.println();

        try {
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to write to battle log.", e);
        }
    }

    /**
     * Closes battle log file
     */
    @Override
    public void close() {
        try {
            writer.close();
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to close battle log.", e);
        }
    }
}