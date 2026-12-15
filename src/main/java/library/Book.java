package library;

/** Immutable representation of a catalog book. */
public record Book(int id, String title, String author, String borrower) {
    public boolean isAvailable() {
        return borrower == null;
    }
}
