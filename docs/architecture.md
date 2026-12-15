# Library-FP architecture

The program is divided into three classes to separate the interface, data, and business logic.

| Class | Responsibility |
|---|---|
| `Main` | Reads options and displays results in the console. |
| `Book` | Represents the ID, title, author, and borrower as a record. |
| `Library` | Maintains the catalog and handles adding, lending, returning, and removing books. |

`Main` calls methods on `Library`; this class uses a `LinkedHashMap<Integer, Book>` to store books and preserve insertion order. A book is available when `borrower` is `null`. When a book is lent or returned, a new record is created with the updated status. IDs are sequential and are not reused during a run.

Data is stored in memory. This version does not implement search, categories, return deadlines, or disk persistence. These are possible improvements, not mandatory requirements: each student should devise three original improvements for Challenge 1.2.
