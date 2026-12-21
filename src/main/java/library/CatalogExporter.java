package library;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** Writes catalog snapshots to disk. */
public final class CatalogExporter {
    public static final String DEFAULT_TEXT_FILENAME = "library-export.txt";

    private CatalogExporter() { }

    /** Writes a UTF-8 plain-text snapshot, replacing an earlier export if present. */
    public static void exportText(List<Book> books, Path destination) throws IOException {
        StringBuilder content = new StringBuilder("ID | Title | Author | Status\n");
        for (Book book : books) {
            content.append(book.id()).append(" | ")
                    .append(book.title()).append(" | ")
                    .append(book.author()).append(" | ")
                    .append(book.isAvailable() ? "Available" : "Lent to " + book.borrower())
                    .append('\n');
        }
        Files.writeString(destination, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }
}
