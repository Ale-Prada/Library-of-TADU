package library;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Business logic for the catalog and loans. */
public class Library {
    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private int nextId = 1;

    public Book add(String title, String author) {
        Book book = new Book(nextId, validate(title), validate(author), null);
        books.put(nextId++, book);
        return book;
    }

    public List<Book> list() {
        return new ArrayList<>(books.values());
    }

    public boolean lend(int id, String borrower) {
        Book book = books.get(id);
        if (book == null || !book.isAvailable()) return false;
        books.put(id, new Book(id, book.title(), book.author(), validate(borrower)));
        return true;
    }

    public boolean returnBook(int id) {
        Book book = books.get(id);
        if (book == null || book.isAvailable()) return false;
        books.put(id, new Book(id, book.title(), book.author(), null));
        return true;
    }

    public boolean remove(int id) {
        Book book = books.get(id);
        if (book == null || !book.isAvailable()) return false;
        books.remove(id);
        return true;
    }

    private static String validate(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text cannot be empty.");
        }
        return text.strip();
    }
}
