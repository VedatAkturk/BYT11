package ex5;

import java.io.PrintWriter;
import java.io.Writer;

/** Writes CSV lines to a destination. The formatting rules live in CsvFormat. */
public class CsvWriter {
	private final PrintWriter out;
	private final CsvFormat format = new CsvFormat();

	/** Writes to standard output, as the original class did. */
	public CsvWriter() {
		this(new PrintWriter(System.out, true));
	}

	public CsvWriter(Writer out) {
		this(new PrintWriter(out, true));
	}

	private CsvWriter(PrintWriter out) {
		this.out = out;
	}

	public void write(String[][] lines) {
		for (String[] fields : lines)
			out.println(format.formatLine(fields));
		out.flush();
	}
}
