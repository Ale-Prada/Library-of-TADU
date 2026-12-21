import library.Book;
import library.CatalogExporter;
import library.Library;
import library.Main;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LibraryTest {
    private static int tests = 0;

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        tests++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) throws Exception {
        Library library = new Library();
        Book first = library.add("Book A", "Author A");
        Book second = library.add("Book B", "Author B");
        check(first.id() != second.id() && library.list().size() == 2, "Adding books with unique IDs");
        check(first.isAvailable(), "Books are initially available");
        check(library.lend(first.id(), "Ana") && !library.list().get(0).isAvailable(), "Lending a book");
        check(!library.lend(first.id(), "Luis"), "Rejecting a duplicate loan");
        check(!library.remove(first.id()), "Cannot remove a book on loan");
        check(library.returnBook(first.id()) && library.list().get(0).isAvailable(), "Returning a book");
        check(!library.returnBook(first.id()), "Rejecting a duplicate return");
        check(library.remove(first.id()) && library.list().size() == 1, "Removing an available book");
        check(!library.lend(999, "Ana") && !library.returnBook(999) && !library.remove(999), "Handling a nonexistent ID");
        boolean invalid = false;
        try { library.add(" ", "Author"); } catch (IllegalArgumentException ex) { invalid = true; }
        check(invalid && library.list().size() == 1, "Rejecting an empty title");
        testTextExport();
        testExportFailureDoesNotDamageCatalog();
        testConfigurableExport();
        testInvalidFormatAndDestination();
        testPreviewAndCancellation();
        testOverwriteProtectionAndWriteFailure();
        System.out.println(tests + " tests passed.");
    }

    private static String runConsole(String input) throws Exception {
        java.io.InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
            return captured.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    private static void testOverwriteProtectionAndWriteFailure() throws Exception {
        Path directory = Files.createTempDirectory("library-export-overwrite");
        Path target = directory.resolve("existing.txt");
        try {
            Library catalog = new Library();
            Book book = catalog.add("Current book", "Current author");
            catalog.lend(book.id(), "Borrower");
            Files.writeString(target, "keep this file", StandardCharsets.UTF_8);

            CatalogExporter.ExportResult declined = CatalogExporter.exportWithConfirmation(
                    catalog.list(), target, ExportFormat.TEXT, new CatalogExporter.Confirmation() {
                        @Override
                        public boolean confirmExport(ExportPreview preview) { return true; }
                        @Override
                        public boolean confirmOverwrite(ExportPreview preview) { return false; }
                    });
            check(declined == CatalogExporter.ExportResult.OVERWRITE_DECLINED
                            && Files.readString(target, StandardCharsets.UTF_8).equals("keep this file"),
                    "Declining overwrite preserves existing file contents");

            CatalogExporter.ExportResult confirmed = CatalogExporter.exportWithConfirmation(
                    catalog.list(), target, ExportFormat.TEXT, new CatalogExporter.Confirmation() {
                        @Override
                        public boolean confirmExport(ExportPreview preview) { return true; }
                        @Override
                        public boolean confirmOverwrite(ExportPreview preview) { return true; }
                    });
            check(confirmed == CatalogExporter.ExportResult.EXPORTED
                            && Files.readString(target, StandardCharsets.UTF_8)
                                    .equals(CatalogExporter.serialize(catalog.list(), ExportFormat.TEXT)),
                    "Confirmed overwrite writes the current catalog snapshot");

            boolean writeFailed = false;
            try {
                CatalogExporter.exportWithConfirmation(catalog.list(), directory, ExportFormat.CSV,
                        new CatalogExporter.Confirmation() {
                            @Override
                            public boolean confirmExport(ExportPreview preview) { return true; }
                            @Override
                            public boolean confirmOverwrite(ExportPreview preview) { return true; }
                        });
            } catch (java.io.IOException ex) {
                writeFailed = true;
            }
            check(writeFailed && catalog.list().size() == 1,
                    "A write failure is reported while the catalog remains available");
            String console = runConsole("6\n1\n" + directory + "\ny\ny\n0\n");
            check(console.contains("Could not write the export. Check that the destination is a file inside an existing, writable folder")
                            && console.contains("1. List books"),
                    "The console explains a save failure and returns to the menu");
        } finally {
            Files.deleteIfExists(target);
            Files.deleteIfExists(directory);
        }
    }

    private static void testPreviewAndCancellation() throws Exception {
        Path directory = Files.createTempDirectory("library-export-preview");
        Path target = directory.resolve("preview.csv");
        try {
            Library catalog = new Library();
            catalog.add("Previewed", "Writer");
            final ExportPreview[] seenPreview = new ExportPreview[1];
            CatalogExporter.ExportResult result = CatalogExporter.exportWithConfirmation(
                    catalog.list(), target, ExportFormat.CSV, new CatalogExporter.Confirmation() {
                        @Override
                        public boolean confirmExport(ExportPreview preview) {
                            seenPreview[0] = preview;
                            return false;
                        }

                        @Override
                        public boolean confirmOverwrite(ExportPreview preview) {
                            throw new AssertionError("An overwrite prompt is not expected for a cancelled export.");
                        }
                    });
            check(seenPreview[0] != null
                            && seenPreview[0].format() == ExportFormat.CSV
                            && seenPreview[0].destination().equals(target.toAbsolutePath().normalize())
                            && seenPreview[0].bookCount() == 1,
                    "Preview includes format, normalized target, and book count");
            check(result == CatalogExporter.ExportResult.CANCELLED && !Files.exists(target),
                    "Cancelling a new export does not create a file");
        } finally {
            Files.deleteIfExists(target);
            Files.deleteIfExists(directory);
        }
    }

    private static void testInvalidFormatAndDestination() throws Exception {
        boolean invalidFormat = false;
        try {
            ExportFormat.fromChoice("9");
        } catch (IllegalArgumentException ex) {
            invalidFormat = true;
        }
        check(invalidFormat, "Rejecting an unsupported export format selection");

        Path directory = Files.createTempDirectory("library-invalid-export-target");
        try {
            Library catalog = new Library();
            catalog.add("Book", "Author");
            boolean writeFailed = false;
            try {
                CatalogExporter.export(catalog.list(), directory, ExportFormat.CSV);
            } catch (java.io.IOException ex) {
                writeFailed = true;
            }
            check(writeFailed, "Reporting a CSV write failure for a non-file destination");
        } finally {
            Files.deleteIfExists(directory);
        }
    }

    private static void testConfigurableExport() throws Exception {
        Path directory = Files.createTempDirectory("library-configurable-export");
        Path textFile = directory.resolve("selected-catalog.txt");
        Path csvFile = directory.resolve("selected-catalog.csv");
        try {
            Library catalog = new Library();
            Book book = catalog.add("The \"Quoted\", Book", "Writer, Jr.");
            catalog.lend(book.id(), "Alex \"A.\"");
            CatalogExporter.export(catalog.list(), textFile, ExportFormat.TEXT);
            CatalogExporter.export(catalog.list(), csvFile, ExportFormat.CSV);

            String text = Files.readString(textFile, StandardCharsets.UTF_8);
            check(Files.exists(textFile) && text.contains("1 | The \"Quoted\", Book | Writer, Jr. | Lent to Alex \"A.\""),
                    "Writing text export to the selected destination");
            String csv = Files.readString(csvFile, StandardCharsets.UTF_8);
            String expectedCsv = "\"ID\",\"Title\",\"Author\",\"Status\"\n"
                    + "\"1\",\"The \"\"Quoted\"\", Book\",\"Writer, Jr.\",\"Lent to Alex \"\"A.\"\"\"\n";
            check(Files.exists(csvFile) && csv.equals(expectedCsv),
                    "Writing escaped CSV fields and loan status to the selected destination");
        } finally {
            Files.deleteIfExists(textFile);
            Files.deleteIfExists(csvFile);
            Files.deleteIfExists(directory);
        }
    }

    private static void testExportFailureDoesNotDamageCatalog() throws Exception {
        Path directory = Files.createTempDirectory("library-export-failure");
        try {
            Library catalog = new Library();
            catalog.add("Still here", "A. Writer");
            boolean failed = false;
            try {
                CatalogExporter.exportText(catalog.list(), directory);
            } catch (java.io.IOException ex) {
                failed = true;
            }
            check(failed, "Reporting an invalid export destination");
            check(catalog.list().size() == 1 && catalog.add("Usable", "After failure") != null,
                    "Keeping the catalog usable after an export failure");
        } finally {
            Files.deleteIfExists(directory);
        }
    }

    private static void testTextExport() throws Exception {
        Path directory = Files.createTempDirectory("library-export-tests");
        Path exportFile = directory.resolve("catalog.txt");
        try {
            Library catalog = new Library();
            Book available = catalog.add("Book One", "Author One");
            Book lent = catalog.add("Book Two", "Author Two");
            catalog.lend(lent.id(), "Jordan");
            CatalogExporter.exportText(catalog.list(), exportFile);
            String expected = "ID | Title | Author | Status\n"
                    + "1 | Book One | Author One | Available\n"
                    + "2 | Book Two | Author Two | Lent to Jordan\n";
            check(Files.readString(exportFile, StandardCharsets.UTF_8).equals(expected),
                    "Exporting available and lent books as UTF-8 text");

            Library emptyCatalog = new Library();
            CatalogExporter.exportText(emptyCatalog.list(), exportFile);
            check(Files.readString(exportFile, StandardCharsets.UTF_8).equals("ID | Title | Author | Status\n"),
                    "Exporting an empty catalog with its header");
        } finally {
            Files.deleteIfExists(exportFile);
            Files.deleteIfExists(directory);
        }
    }
}
