package ex4;

public class Person {
	private final String last;
	private final String first;
	private final String middle; // may be null

	public Person(String last, String first, String middle) {
		this.last = last;
		this.first = first;
		this.middle = middle;
	}

	public String getLast() {
		return last;
	}

	public String getFirst() {
		return first;
	}

	public String getMiddle() {
		return middle;
	}

	public boolean hasMiddle() {
		return middle != null;
	}

	/** "First Middle Last", e.g. "Jenny J Jones" or "Bob Smith". */
	public String fullName() {
		return hasMiddle() ? first + " " + middle + " " + last : first + " " + last;
	}

	/** "Last, First Middle", e.g. "Jones, Jenny J" or "Smith, Bob". */
	public String lastNameFirst() {
		return hasMiddle() ? last + ", " + first + " " + middle : last + ", " + first;
	}
}
