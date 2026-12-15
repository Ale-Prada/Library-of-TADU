import library.Book;
import library.Library;

public class LibraryTest {
    private static int tests = 0;

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        tests++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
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
        System.out.println(tests + " tests passed.");
    }
}
