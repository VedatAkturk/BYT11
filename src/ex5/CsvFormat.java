package ex5;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * CSV formatting rules only (RFC 4180 style). Knows nothing about where the text goes.
 * Changes to the CSV dialect happen here; changes to the output destination happen in CsvWriter.
 */
public class CsvFormat {
	private static final String SEPARATOR = ",";
	private static final String QUOTE = "\"";

	public String formatLine(String[] fields) {
		return Arrays.stream(fields)
				.map(this::formatField)
				.collect(Collectors.joining(SEPARATOR));
	}

	public String formatField(String field) {
		return needsQuoting(field) ? quote(field) : field;
	}

	private boolean needsQuoting(String field) {
		return field.contains(SEPARATOR) || field.contains(QUOTE)
				|| field.contains("\n") || field.contains("\r");
	}

	private String quote(String field) {
		return QUOTE + field.replace(QUOTE, QUOTE + QUOTE) + QUOTE;
	}
}
