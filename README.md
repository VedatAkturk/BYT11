# Assignment 11 – Refactoring

Vedat Akturk

For each exercise: the code smells I found and the refactoring techniques I used.
All tests pass after refactoring (26 tests: 16 original + 10 new for the fixed bugs).

## Exercise 1 – Matcher

**Code smells**
- Long method: `match()` does three jobs (clip, length check, compare).
- Comments used to explain blocks of code.
- Side effect: `match()` changed the caller's array.

**Refactoring**
- Extract Method: `clip()` and `allWithinDelta()`.
- Separate Query from Modifier: `clip()` returns a new array.
- Moved the length check to the start.

**Bug fixed:** The input array is no longer changed.

## Exercise 2 – Configuration

**Code smells**
- Duplicated code: the same read-and-check block appears three times.
- Long method: `load()`.
- Public fields: anyone can set invalid values.

**Refactoring**
- Extract Method: `readPositiveInt()` and `requireMultipleOf()`.
- Encapsulate Field: private fields with getters.
- Constants for the property names.

**Bug fixed:** Non-numeric values now throw `ConfigurationException`, and a failed load no longer leaves the object half-updated.

## Exercise 3 – Expression

**Code smells**
- Switch statement on a type code (the `char op`).
- Temporary field: constants don't use `left`/`right`, operators don't use `constant`.
- Primitive obsession: the operator is a plain `char`.

**Refactoring**
- Replace Type Code with Subclasses: `Constant` and `BinaryExpression`.
- Replace Conditional with Polymorphism: each subclass has its own `evaluate()`.
- `Operator` enum instead of `char`; factory methods `constant()` and `binary()`.

**Bug fixed:** An unknown operator is rejected when the expression is created.

## Exercise 4 – Person

**Code smells**
- Duplicated code: three clients build the same "Last, First Middle" text.
- Feature envy: clients only use Person's fields.
- Shotgun surgery: one format change needs edits in four classes.

**Refactoring**
- Move Method: `fullName()` and `lastNameFirst()` moved into `Person`.
- Encapsulate Field: private fields with getters.
- Clients now call Person's methods.

## Exercise 5 – CsvWriter

**Code smells**
- Divergent change: CSV rules and output (`System.out`) are in one class.
- Output is hard-wired to `System.out`, so the test could not check it.

**Refactoring**
- Extract Class: `CsvFormat` holds the CSV rules.
- `CsvWriter` can write to any `Writer` (`System.out` is still the default).
- Simpler code with `String.replace()` and string joining.

**Bug fixed:** Fields with line breaks are now quoted. The test now checks the output.

## Exercise 6 – TicTacToe

**Code smells**
- Duplicated code: `winner()` repeats the same check for rows, columns and diagonals.
- Magic numbers: `9`, `3`, `-1` and `'-'` have no names.
- Public mutable field: `board` can be changed from outside.

**Refactoring**
- Replaced repeated checks with a table of winning lines.
- Extract Method: `findWinningMove()`, `firstEmptySquare()`, `isEmpty()`.
- Constants `EMPTY`, `NO_MOVE`, `SQUARES`; `board` is private and immutable.

**Bug fixed:** Wrong board size or a move on a taken square is now rejected.
