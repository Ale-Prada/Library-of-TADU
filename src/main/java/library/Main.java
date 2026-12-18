package library;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/** Console interface. */
public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        library.add("Don Quixote", "Miguel de Cervantes");
        library.add("The Metamorphosis", "Franz Kafka");
        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== Library-FP v1.0 ===");
                System.out.println("1. List books\n2. Add a book\n3. Lend a book\n4. Return a book\n5. Remove a book\n6. Export catalog\n0. Exit");
                System.out.print("Option: ");
                if (!input.hasNextLine()) return;
                String option = input.nextLine().strip();
                try {
                    switch (option) {
                        case "1" -> {
                            if (library.list().isEmpty()) System.out.println("The catalog is empty.");
                            for (Book book : library.list()) {
                                String status = book.isAvailable() ? "Available" : "Lent to " + book.borrower();
                                System.out.printf("%d | %s | %s | %s%n", book.id(), book.title(), book.author(), status);
                            }
                        }
                        case "2" -> {
                            String title = read(input, "Title: ");
                            String author = read(input, "Author: ");
                            Book book = library.add(title, author);
                            System.out.println("Book added. ID: " + book.id());
                        }
                        case "3" -> {
                            int id = Integer.parseInt(read(input, "ID: "));
                            String borrower = read(input, "Borrower's name: ");
                            System.out.println(library.lend(id, borrower) ? "Loan recorded." : "Book not found or unavailable.");
                        }
                        case "4" -> {
                            int id = Integer.parseInt(read(input, "ID: "));
                            System.out.println(library.returnBook(id) ? "Return recorded." : "Book not found or not on loan.");
                        }
                        case "5" -> {
                            int id = Integer.parseInt(read(input, "ID: "));
                            System.out.println(library.remove(id) ? "Book removed." : "Book not found or currently on loan.");
                        }
                        case "6" -> exportCatalog(input, library);
                        case "0" -> { System.out.println("Goodbye."); return; }
                        default -> System.out.println("Invalid option.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid input: " + ex.getMessage());
                } catch (java.util.NoSuchElementException ex) {
                    return;
                }
            }
        }
    }

    private static void exportCatalog(Scanner input, Library library) {
        System.out.println("Export format:\n1. Plain text\n2. CSV");
        ExportFormat format;
        try {
            format = ExportFormat.fromChoice(read(input, "Choose a format: "));
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid format. " + ex.getMessage());
            return;
        }

        String requestedPath = read(input, "Output file name/path (blank for " + format.defaultFilename() + "): ").strip();
        try {
            Path destination = Path.of(requestedPath.isEmpty() ? format.defaultFilename() : requestedPath);
            CatalogExporter.ExportResult result = CatalogExporter.exportWithConfirmation(
                    library.list(), destination, format, new CatalogExporter.Confirmation() {
                        @Override
                        public boolean confirmExport(ExportPreview preview) {
                            System.out.println("Export preview:");
                            System.out.println("Format: " + preview.format().displayName());
                            System.out.println("Destination: " + preview.destination());
                            System.out.println("Books: " + preview.bookCount());
                            return confirmed(read(input, "Write this export? [y/N]: "));
                        }

                        @Override
                        public boolean confirmOverwrite(ExportPreview preview) {
                            System.out.println("The destination already exists: " + preview.destination());
                            return confirmed(read(input, "Overwrite this file? [y/N]: "));
                        }
                    });
            switch (result) {
                case EXPORTED -> System.out.println("Catalog exported to " + destination.toAbsolutePath().normalize());
                case CANCELLED -> System.out.println("Export cancelled. No files were changed.");
                case OVERWRITE_DECLINED -> System.out.println("Overwrite declined. The existing file was not changed.");
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid file path. Enter a valid file name or path and try again.");
        } catch (IOException | SecurityException ex) {
            System.out.println("Could not write the export. Check that the destination is a file inside an existing, writable folder, then try again.");
        }
    }

    private static boolean confirmed(String answer) {
        return answer.strip().equalsIgnoreCase("y") || answer.strip().equalsIgnoreCase("yes");
    }

    private static String read(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine();
    }
}
