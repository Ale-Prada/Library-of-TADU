# Library-FP tests

Run the automated tests described in the main README. No additional dependencies are required.

## Initial manual test cases

| ID | Action | Expected result |
|---|---|---|
| T01 | Start the application and list books | Two sample books are available. |
| T02 | Add a book with a title and author | A new book with a unique ID appears. |
| T03 | Lend an available book | The borrower's name is displayed. |
| T04 | Try to lend that book again | The operation is rejected. |
| T05 | Try to remove a book on loan | The operation is rejected. |
| T06 | Return a book | It becomes available again. |
| T07 | Remove an available book | It disappears from the catalog. |
| T08 | Enter a nonexistent ID or text instead of an ID | An error message appears and the application continues. |
| T09 | Enter an empty title | The book is not added. |
| T10 | Exit and restart | The initial catalog is restored (there is no persistence). |
<<<<<<< HEAD
=======
| T11 | Export a catalog with available and lent books | `library-export.txt` contains the header, book details, and availability/borrower status in UTF-8. |
| T12 | Export an empty catalog | The file contains its header and no book rows. |
| T13 | Export when the working directory cannot be written | A helpful error appears; the application remains usable. |
| T14 | Export in CSV format | The file has a quoted header and correctly escaped fields. |
| T15 | Enter an unknown format or invalid destination | The input is rejected or a useful save error appears; the application returns to the menu. |
>>>>>>> 474f603 (docs: add text and CSV export examples (#4))

For each new milestone, add test cases and record expected results, actual results, and PASS/FAIL.
