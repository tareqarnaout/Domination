package javax.microedition.media;

public interface Player extends Controllable {
	static int	CLOSED = 0;
	static int  UNREALIZED = 100;
	static int	REALIZED = 200;
    static int  PREFETCHED = 300;
	static int	STARTED = 400;
	static long	TIME_UNKNOWN = -1l;

	void	addPlayerListener(PlayerListener playerListener);
	void	close() ;
	void	deallocate() ;
	String	getContentType() ;

	/**
	 * @return The duration in microseconds or TIME_UNKNOWN.
	 */
	long	getDuration() ;

	/**
	 * @return The current media time in microseconds or TIME_UNKNOWN.
	 */
	long	getMediaTime();
	int	    getState() ;
	void	prefetch() throws MediaException;
	void	realize() throws MediaException;
	void	removePlayerListener(PlayerListener playerListener);

	/**
	 * @param count - indicates the number of times the content will be played. 1 is the default. 0 is invalid. -1 indicates looping indefintely.
	 */
	void	setLoopCount(int count);

	/**
	 * @param now - The new media time in microseconds.
	 */
	long	setMediaTime(long now) throws MediaException;
	void	start() throws MediaException;
	void	stop() throws MediaException;
}
