package javax.microedition.media;

public interface PlayerListener {
	static String	CLOSED  = "closed";
	static String	DEVICE_AVAILABLE = "deviceAvailable";
	static String	DEVICE_UNAVAILABLE  = "deviceUnavailable";
	static String	DURATION_UPDATED = "durationUpdated";

	/**
	 * When looping: An END_OF_MEDIA event will be posted every time the Player reaches the end of media.
	 */
	static String	END_OF_MEDIA = "endOfMedia";
	/**
	 * it is common for eventData to be a String with a numerical error code.
	 * on Android its a string with 2 ints separated by a space
	 */
	static String	ERROR = "error";
	static String	STARTED = "started";
	static String	STOPPED = "stopped";
	static String	VOLUME_CHANGED = "volumeChanged";

	void playerUpdate(Player player, String event, Object eventData);
}
