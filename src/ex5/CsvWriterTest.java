package ex5;

import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class CsvWriterTest {

	private static final String[][] LINES = new String[][] {
			new String[] {},
			new String[] { "only one field" },
			new String[] { "two", "fields" },
			new String[] { "", "contents", "several words included" },
			new String[] { ",", "embedded , commas, included",
					"trailing comma," },
			new String[] { "\"", "embedded \" quotes",
					"multiple \"\"\" quotes\"\"" },
			new String[] { "mixed commas, and \"quotes\"", "simple field" } };

	@Test
	public void testWriter() {
		CsvWriter writer = new CsvWriter();
		writer.write(LINES);
	}

	// Added after refactoring: the expected output used to exist only as a comment,
	// because the writer was hard-wired to System.out. Now it can be checked.
	@Test
	public void testWriterOutput() {
		StringWriter out = new StringWriter();
		new CsvWriter(out).write(LINES);

		String nl = System.lineSeparator();
		String expected = "" + nl
				+ "only one field" + nl
				+ "two,fields" + nl
				+ ",contents,several words included" + nl
				+ "\",\",\"embedded , commas, included\",\"trailing comma,\"" + nl
				+ "\"\"\"\",\"embedded \"\" quotes\",\"multiple \"\"\"\"\"\" quotes\"\"\"\"\"" + nl
				+ "\"mixed commas, and \"\"quotes\"\"\",simple field" + nl;
		assertEquals(expected, out.toString());
	}

	// Added after refactoring: a line break inside a field must be quoted too (bug fix).
	@Test
	public void testFieldWithLineBreakIsQuoted() {
		assertEquals("\"two\nlines\"", new CsvFormat().formatField("two\nlines"));
	}
}
