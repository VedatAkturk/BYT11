# Assignment 11 – Refactoring: code smells and refactoring techniques

Author: Vedat Akturk

All six exercises were refactored in small steps, with the JUnit suite run after each step. The original 16 tests still pass, unchanged in what they check. 10 tests were added to cover the bugs that were fixed and to make the CSV test check its output. Final result: **26 tests, all green** (JUnit 4.13.2, compiled at Java 18 as set in `pom.xml`).

Where a refactoring changed a public interface (ex2 fields → getters, ex3 constructors → factory methods), the tests were updated only in how they create or read objects. The expected values are the same.

---

## Exercise 1 – `Matcher`

### Code smells

| Smell | Where |
|---|---|
| **Long method** | `match()` does three separate jobs: clips values, compares lengths and compares entries. Comments are needed to mark where each job starts. |
| **Comments as a deodorant** | The comments `// Clip "too-large" values` etc. explain blocks that should be methods with those names. |
| **Hidden side effect (bug)** | Clipping wrote into the caller's `actual` array, so calling `match()` silently changed the caller's data. |
| **Wasted work** | Clipping ran before the length check, so arrays of different length were clipped for nothing. |
| **Dead code** | An empty explicit constructor that the compiler would generate anyway. |

### Refactoring techniques

- **Extract Method** – the clipping loop became `clip()` and the comparison loop became `allWithinDelta()`. `match()` now reads as three steps, and the comments are no longer needed.
- **Separate Query from Modifier / Remove side effect** – `clip()` returns a new array instead of changing the input. `match()` is now a pure query.
- **Substitute Algorithm** – the `if (x > limit) x = limit` test became `Math.min(x, limit)`.
- **Reorder statements** – the cheap length check runs first (guard clause).
- **Remove dead code** – the empty constructor was deleted.

**Bug fixed:** the input array is no longer modified. New test `testMatchDoesNotModifyInput` fails on the original code and passes on the refactored code.

---

## Exercise 2 – `Configuration`

### Code smells

| Smell | Where |
|---|---|
| **Duplicated code** | The same block (read property → check for null → parse → check > 0 → assign) is written three times. The "% interval" check is written twice. |
| **Long method** | `load()` is ~40 lines of repeated blocks. |
| **Data class / public fields** | `interval`, `duration` and `departure` are public, so any caller can set them to values that `load()` would reject. |
| **Magic strings** | Property names are repeated literals. |
| **Missing error handling (bug)** | A non-numeric value (e.g. `interval = ten`) threw an unchecked `NumberFormatException` instead of the declared `ConfigurationException`. |
| **Half-updated object (bug)** | Fields were assigned one by one, so if `duration` failed validation the object kept the new `interval` and the old `duration`. |

### Refactoring techniques

- **Extract Method** – the repeated block became `readPositiveInt(props, key)` and the repeated divisibility check became `requireMultipleOf(interval, key, value)`. `load()` is now 8 lines.
- **Encapsulate Field** – the fields are private with getters `getInterval()`, `getDuration()` and `getDeparture()`. Only `load()` can set them, so they are always valid.
- **Replace Magic Literal with Symbolic Constant** – `INTERVAL`, `DURATION`, `DEPARTURE`.
- **Split Temporary Variable** – the original reused `valueString` and `value` for three different properties; each value now has its own local variable.
- **Wrap exception** – `NumberFormatException` is caught and rethrown as `ConfigurationException` (with the cause kept).
- **Validate first, then commit** – all values are read and checked into locals and assigned only at the end, so a failed `load()` leaves the object unchanged.

**Small changes in behaviour:** values are trimmed before parsing, so trailing spaces no longer break parsing. Error messages now follow one pattern (`missing <key>`, `<key> > 0`, `<key> % interval`).

**Test changes:** field reads became getter calls. The deprecated `StringBufferInputStream` was replaced with `StringReader`. Added `testNonNumericValue`, `testMissingValue` and `testFailedLoadLeavesObjectUnchanged`.

---

## Exercise 3 – `Expression`

### Code smells

| Smell | Where |
|---|---|
| **Switch statement on a type code** | `evaluate()` switches on the `char op`, where `'c'` means "constant". Adding an operator means editing the switch, and any other operation on expressions (printing, simplifying…) would need its own copy of the switch. |
| **Temporary field** | A constant node never uses `left`/`right`, and an operator node never uses `constant`. Every object carries fields that are meaningless for it. |
| **Primitive obsession** | The operator is a bare `char`. An invalid one like `'%'` is accepted when the expression is built and only fails later, in `evaluate()`, with an `IllegalStateException` that has no message. |

### Refactoring techniques

- **Replace Type Code with Subclasses** – `Expression` is now abstract, with subclasses `Constant` (holds only `value`) and `BinaryExpression` (holds only the operator and the two operands). No field is unused any more.
- **Replace Conditional with Polymorphism** – each subclass implements its own `evaluate()`, so the switch disappears.
- **Replace Primitive with Object / Replace Type Code with Enum** – the `char` became an `Operator` enum, where each constant holds its symbol and its function (`IntBinaryOperator`). A new operator is one new line in the enum.
- **Replace Constructor with Factory Method** – `Expression.constant(int)` and `Expression.binary(char, Expression, Expression)`. They keep the test code short and hide the concrete subclasses.
- **Fail fast** – `Operator.fromSymbol()` rejects an unknown symbol with a clear `IllegalArgumentException` when the expression is built.

**Test changes:** `new Expression(...)` became `constant(...)` / `binary(...)`. Added `testUnknownOperator`.

---

## Exercise 4 – `Person` and its clients

### Code smells

| Smell | Where |
|---|---|
| **Duplicated code** | `Client2`, `Client3` and `Client4` each build the same "Last, First Middle" format in their own way. `Client1` builds "First Middle Last". |
| **Feature envy** | All four clients work with nothing but `Person`'s fields. The formatting logic belongs in `Person`. |
| **Shotgun surgery** | A change to how names are shown (e.g. a middle initial with a dot) needs edits in four classes. |
| **Data class / inappropriate intimacy** | `Person` has public, mutable fields and no behaviour. Every client has to know that `middle` may be `null` and handle it. |

### Refactoring techniques

- **Move Method** (via **Extract Method**) – the formatting moved into `Person` as `fullName()` ("Jenny J Jones") and `lastNameFirst()` ("Jones, Jenny J"). Each client is now one line that calls `Person`.
- **Encapsulate Field** – the fields are `private final` with getters. `Person` is immutable.
- **Encapsulate the null check** – `hasMiddle()` keeps the "middle may be null" rule inside `Person`. Clients no longer test for `null`.

The clients themselves were kept, as the test file says they stand for separate callers elsewhere in a system. **Tests:** unchanged.

---

## Exercise 5 – `CsvWriter`

### Code smells

| Smell | Where |
|---|---|
| **Divergent change** | The class changes for two unrelated reasons: the CSV rules (separator, when and how to quote) and the output destination (it is hard-wired to `System.out`). |
| **Hard-wired dependency → untestable** | Because output always goes to `System.out`, the original test could not check anything. The expected output existed only as a comment, so the test passed even if the output was wrong. |
| **Reinventing the library** | A manual char-by-char loop to double quotes, and a manual "first field, then comma + field" loop, where `String.replace` and `Collectors.joining` do the same. |
| **Incorrect CSV (bug)** | A field containing a line break was not quoted, which breaks the file into an extra row (RFC 4180 requires quoting). |

### Refactoring techniques

- **Extract Class** – the CSV rules moved to a new class `CsvFormat` (`formatLine`, `formatField`). `CsvWriter` only sends finished lines to its destination. Each class now has one reason to change.
- **Parameterize / Inject dependency** – new constructor `CsvWriter(Writer out)`. The no-argument constructor still writes to `System.out`, so existing callers behave the same.
- **Substitute Algorithm** – the loops became `String.replace("\"", "\"\"")` and a stream with `Collectors.joining(",")`.
- **Replace Magic Literal with Symbolic Constant** – `SEPARATOR` and `QUOTE`.

**Bug fixed:** fields containing `\n` or `\r` are now quoted.

**Test changes:** the original test is kept. Added `testWriterOutput`, which writes to a `StringWriter` and asserts the exact expected output from the original comment, and `testFieldWithLineBreakIsQuoted`.

---

## Exercise 6 – `TicTacToe`

### Code smells

| Smell | Where |
|---|---|
| **Duplicated code** | `winner()` repeats the same "three equal, non-empty squares" test for rows, columns and both diagonals. `suggestMove()` has two near-identical loops over empty squares. |
| **Long method** | `winner()` is a long chain of index arithmetic that is hard to check by eye. |
| **Magic numbers / literals** | `9`, `3`, `6`, `-1` and `'-'` are used everywhere with no names. |
| **Public mutable field / inappropriate intimacy** | `public StringBuffer board` lets any caller change the board directly, which breaks the idea that `makeMove()` returns a new game. |
| **Duplicated constructors** | Both constructors build the `StringBuffer`. The 3-argument constructor exists only for `makeMove()`. |
| **Missing validation** | A board of the wrong length fails later with `StringIndexOutOfBoundsException`. `makeMove()` on a taken square silently overwrites it. |

### Refactoring techniques

- **Substitute Algorithm (replace code with data)** – the eight winning lines are a table `LINES`. `winner()` loops over the table and calls one helper, `lineOwner()`.
- **Extract Method** – `findWinningMove()`, `firstEmptySquare()`, `isEmpty()` and `lineOwner()`. `suggestMove()` is now two lines that read like its description.
- **Replace Magic Number with Symbolic Constant** – `EMPTY`, `NO_MOVE`, `SQUARES`.
- **Encapsulate Field** + **immutable value** – `board` is a `private final String`, so a game cannot be changed after it is made.
- **Remove duplicated constructor** – the 3-argument constructor was removed. `makeMove()` builds the new board and calls the single constructor.
- **Introduce Assertion / fail fast** – the constructor rejects a board that is not 9 squares, and `makeMove()` rejects an occupied square.

**Tests:** the original tests are unchanged. Added `testBoardOfWrongSizeIsRejected`, `testMoveOnTakenSquareIsRejected` and `testMakeMoveDoesNotChangeOriginalGame`.

---

## Summary

| Ex. | Main smells | Main techniques | Bugs fixed |
|---|---|---|---|
| 1 | Long method, comments, side effect | Extract Method, Separate Query from Modifier | Caller's array was modified |
| 2 | Duplicated code, long method, public fields | Extract Method, Encapsulate Field, constants | Unchecked exception on bad number; half-updated object |
| 3 | Switch on type code, temporary field, primitive obsession | Replace Type Code with Subclasses, Replace Conditional with Polymorphism, enum | Invalid operator now fails at build time |
| 4 | Duplicated code, feature envy, shotgun surgery, data class | Move Method, Encapsulate Field | – |
| 5 | Divergent change, hard-wired output | Extract Class, inject `Writer`, Substitute Algorithm | Line breaks in fields not quoted |
| 6 | Duplicated code, magic numbers, public mutable field | Replace code with data, Extract Method, constants, Encapsulate Field | No input validation |

Test result: 16 original + 10 new tests = **26 tests, all passing**.
