package ex2;

import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ConfigurationTest{

	@Test
	public void testGoodInput() throws IOException {
		String data = "interval = 10\nduration = 100\ndeparture = 200\n";

		Properties input = loadInput(data);

		Configuration props = new Configuration();
		try {
			props.load(input);
		} catch (ConfigurationException e) {
			assertTrue(false);
			return;
		}

		assertEquals(props.getInterval(), 10);
		assertEquals(props.getDuration(), 100);
		assertEquals(props.getDeparture(), 200);
	}
	@Test
	public void testNegativeValues() throws IOException {
		processBadInput("interval = -10\nduration = 100\ndeparture = 200\n");
		processBadInput("interval = 10\nduration = -100\ndeparture = 200\n");
		processBadInput("interval = 10\nduration = 100\ndeparture = -200\n");
	}
	@Test
	public void testInvalidDuration() throws IOException {
		processBadInput("interval = 10\nduration = 99\ndeparture = 200\n");
	}
	@Test
	public void testInvalidDeparture() throws IOException {
		processBadInput("interval = 10\nduration = 100\ndeparture = 199\n");
	}
	// Added after refactoring: before, a non-numeric value threw an unchecked NumberFormatException.
	@Test
	public void testNonNumericValue() throws IOException {
		processBadInput("interval = ten\nduration = 100\ndeparture = 200\n");
	}
	@Test
	public void testMissingValue() throws IOException {
		processBadInput("interval = 10\ndeparture = 200\n");
	}
	// Added after refactoring: before, a failed load left the object half-updated.
	@Test
	public void testFailedLoadLeavesObjectUnchanged() throws IOException {
		Configuration props = new Configuration();
		try {
			props.load(loadInput("interval = 10\nduration = 99\ndeparture = 200\n"));
		} catch (ConfigurationException expected) {
		}
		assertEquals(0, props.getInterval());
		assertEquals(0, props.getDuration());
		assertEquals(0, props.getDeparture());
	}

	private void processBadInput(String data) throws IOException {
		Properties input = loadInput(data);

		boolean failed = false;
		Configuration props = new Configuration();
		try {
			props.load(input);
		} catch (ConfigurationException e) {
			failed = true;
		}

		assertTrue(failed);
	}
	private Properties loadInput(String data) throws IOException {
		Properties input = new Properties();
		try (Reader reader = new StringReader(data)) {
			input.load(reader);
		}
		return input;
	}
}
