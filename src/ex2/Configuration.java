package ex2;

import java.util.Properties;

public class Configuration {
	private static final String INTERVAL = "interval";
	private static final String DURATION = "duration";
	private static final String DEPARTURE = "departure";

	private int interval;
	private int duration;
	private int departure;

	public int getInterval() {
		return interval;
	}

	public int getDuration() {
		return duration;
	}

	public int getDeparture() {
		return departure;
	}

	/**
	 * Reads and validates all values first and assigns them only when every check
	 * has passed, so a failed load leaves the object unchanged.
	 */
	public void load(Properties props) throws ConfigurationException {
		int newInterval = readPositiveInt(props, INTERVAL);
		int newDuration = readPositiveInt(props, DURATION);
		int newDeparture = readPositiveInt(props, DEPARTURE);

		requireMultipleOf(newInterval, DURATION, newDuration);
		requireMultipleOf(newInterval, DEPARTURE, newDeparture);

		interval = newInterval;
		duration = newDuration;
		departure = newDeparture;
	}

	private static int readPositiveInt(Properties props, String key) throws ConfigurationException {
		String raw = props.getProperty(key);
		if (raw == null)
			throw new ConfigurationException("missing " + key);

		int value;
		try {
			value = Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			throw new ConfigurationException(key + " is not an integer: " + raw, e);
		}

		if (value <= 0)
			throw new ConfigurationException(key + " > 0");
		return value;
	}

	private static void requireMultipleOf(int interval, String key, int value) throws ConfigurationException {
		if (value % interval != 0)
			throw new ConfigurationException(key + " % " + INTERVAL);
	}
}
