package library;

import java.nio.file.Path;
import java.util.Objects;

/** Details shown to the user before a catalog export is written. */
public record ExportPreview(ExportFormat format, Path destination, int bookCount) {
    public ExportPreview {
        Objects.requireNonNull(format, "format");
        Objects.requireNonNull(destination, "destination");
        destination = destination.toAbsolutePath().normalize();
        if (bookCount < 0) throw new IllegalArgumentException("Book count cannot be negative.");
    }
}
