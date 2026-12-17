package library;

/** Catalog export formats available in the console. */
public enum ExportFormat {
    TEXT("Plain text", CatalogExporter.DEFAULT_TEXT_FILENAME),
    CSV("CSV", "library-export.csv");

    private final String displayName;
    private final String defaultFilename;

    ExportFormat(String displayName, String defaultFilename) {
        this.displayName = displayName;
        this.defaultFilename = defaultFilename;
    }

    public String displayName() {
        return displayName;
    }

    public String defaultFilename() {
        return defaultFilename;
    }

    public static ExportFormat fromChoice(String choice) {
        return switch (choice.strip()) {
            case "1" -> TEXT;
            case "2" -> CSV;
            default -> throw new IllegalArgumentException("Choose 1 for plain text or 2 for CSV.");
        };
    }
}
