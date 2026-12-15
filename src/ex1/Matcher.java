package ex1;

public class Matcher {

	public boolean match(int[] expected, int[] actual, int clipLimit, int delta) {
		if (actual.length != expected.length)
			return false;

		int[] clipped = clip(actual, clipLimit);
		return allWithinDelta(expected, clipped, delta);
	}

	/** Returns a copy of values with every entry above limit replaced by limit. The input is not modified. */
	private static int[] clip(int[] values, int limit) {
		int[] clipped = new int[values.length];
		for (int i = 0; i < values.length; i++)
			clipped[i] = Math.min(values[i], limit);
		return clipped;
	}

	private static boolean allWithinDelta(int[] expected, int[] actual, int delta) {
		for (int i = 0; i < expected.length; i++)
			if (Math.abs(expected[i] - actual[i]) > delta)
				return false;
		return true;
	}
}
