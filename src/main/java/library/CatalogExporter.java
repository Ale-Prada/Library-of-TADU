package library;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;

/** Writes catalog snapshots to disk. */
public final class CatalogExporter {
    public static final String DEFAULT_TEXT_FILENAME = "library-export.txt";

    private CatalogExporter() { }

    /** Writes a UTF-8 snapshot, replacing an earlier export if present. */
    public static void export(List<Book> books, Path destination, ExportFormat format) throws IOException {
        Files.writeString(destination, serialize(books, format), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    /** Writes a snapshot only after confirmation and protects existing files from accidental replacement. */
    public static ExportResult exportWithConfirmation(List<Book> books, Path destination, ExportFormat format,
                                                       Confirmation confirmation) throws IOException {
        Objects.requireNonNull(books, "books");
        Objects.requireNonNull(confirmation, "confirmation");
        String content = serialize(books, format);
        ExportPreview preview = new ExportPreview(format, destination, books.size());
        if (!confirmation.confirmExport(preview)) return ExportResult.CANCELLED;

        boolean destinationExists = Files.exists(preview.destination());
        if (destinationExists && !confirmation.confirmOverwrite(preview)) return ExportResult.OVERWRITE_DECLINED;

        if (destinationExists) {
            Files.writeString(preview.destination(), content, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } else {
            // CREATE_NEW makes the no-overwrite guarantee safe even if another process creates the path
            // after the existence check and before the write.
            Files.writeString(preview.destination(), content, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        }
        return ExportResult.EXPORTED;
    }

    /** Keeps the simple text-export entry point for callers that need the initial default. */
    public static void exportText(List<Book> books, Path destination) throws IOException {
        export(books, destination, ExportFormat.TEXT);
    }

    public static String serialize(List<Book> books, ExportFormat format) {
        return switch (format) {
            case TEXT -> serializeText(books);
            case CSV -> serializeCsv(books);
        };
    }

    private static String serializeText(List<Book> books) {
        StringBuilder content = new StringBuilder("ID | Title | Author | Status\n");
        for (Book book : books) {
            content.append(book.id()).append(" | ")
                    .append(book.title()).append(" | ")
                    .append(book.author()).append(" | ")
                    .append(status(book))
                    .append('\n');
        }
        return content.toString();
    }

    private static String serializeCsv(List<Book> books) {
        StringBuilder content = new StringBuilder("\"ID\",\"Title\",\"Author\",\"Status\"\n");
        for (Book book : books) {
            content.append(csv(String.valueOf(book.id()))).append(',')
                    .append(csv(book.title())).append(',')
                    .append(csv(book.author())).append(',')
                    .append(csv(status(book))).append('\n');
        }
        return content.toString();
    }

    private static String status(Book book) {
        return book.isAvailable() ? "Available" : "Lent to " + book.borrower();
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public enum ExportResult {
        EXPORTED,
        CANCELLED,
        OVERWRITE_DECLINED
    }

    public interface Confirmation {
        boolean confirmExport(ExportPreview preview);
        boolean confirmOverwrite(ExportPreview preview);
    }
}
