package javax.microedition.media;

/**
 * @API MIDP-2.0
 * @API MMAPI-1.0
 */ 
public interface PlayerListener {

   /** 
     * @API JSR-135
     *
     * Posted when the <code>Player</code> enters into a buffering mode.
     * Applications may require this event to handle other tasks.
     * <p>
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media
     * time when the buffering is started.
     * <p>
     * Value <code>bufferingStarted</code> is assigned to 
     * <code>BUFFERING_STARTED</code>.
     */
    public static final String BUFFERING_STARTED = "bufferingStarted";
  
    /** 
     * @API JSR-135
     *
     * Posted when the <code>Player</code> leaves the buffering mode.
     * Applications may require this event to handle other tasks.
     * <p>
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media 
     * time when the buffering stopped.
     * <p>
     * Value <code>bufferingStopped</code> is assigned to 
     * <code>BUFFERING_STOPPED</code>.
     */
    public static final String BUFFERING_STOPPED = "bufferingStopped";


    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when a <code>Player</code> is closed. When this event is received,
     * the <code>eventData</code> parameter is null.
     * <p>
     * Value <code>closed</code> is assigned to <code>CLOSED</code>.
     */
    public static final String CLOSED = "closed";

    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when the system or another higher priority
     * application has released an exclusive device 
     * which is now available to the <code>Player</code>.
     * <p>
     * The <code>Player</code> will be in the <i>REALIZED</i> 
     * state when this event is received.  The application
     * may acquire the device with the 
     * <code>prefetch</code> or <code>start</code> method.
     * <p>
     * A <code>DEVICE_UNAVAILABLE</code> event must
     * preceed this event.
     * <p>
     * The <code>eventData</code> parameter is a <code>String</code>
     * specifying the name of the device.
     * <p>
     * Value <code>deviceAvailable</code> is assigned to 
     * <code>DEVICE_AVAILABLE</code>.
     */
    public static final String DEVICE_AVAILABLE = "deviceAvailable";
    
    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when the system or another higher priority
     * application has temporarily taken control of an
     * exclusive device which was 
     * previously available to the <code>Player</code>.  
     * <p>
     * The <code>Player</code> will be in the <i>REALIZED</i> 
     * state when this event is received.
     * <p>
     * This event must
     * be followed by either a <code>DEVICE_AVAILABLE</code>
     * event when the device becomes available again,
     * or an <code>ERROR</code> event if the device
     * becomes permanently unavailable.
     * <p>
     * The <code>eventData</code> parameter is a <code>String</code>
     * specifying the name of the device.
     * <p>
     * Value <code>deviceUnavailable</code> is assigned to 
     * <code>DEVICE_UNAVAILABLE</code>.
     */
    public static final String DEVICE_UNAVAILABLE = "deviceUnavailable";

    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when the duration of a <code>Player</code> is updated.
     * This happens for some media types where the duration cannot
     * be derived ahead of time.  It can only be derived after the
     * media is played for a period of time -- for example, when it 
     * reaches a key frame with duration info; or when it reaches 
     * the end of media.
     * <p>
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the duration 
     * of the media.
     * <p>
     * Value <code>durationUpdated</code> is assigned to 
     * <code>DURATION_UPDATED</code>.
     */
    public static final String DURATION_UPDATED = "durationUpdated";

    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when a <code>Player</code> has reached the
     * end of the media.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media 
     * time when the <code>Player</code> reached end of media and stopped.
     * <p>
     * Value <code>endOfMedia</code> is assigned to 
     * <code>END_OF_MEDIA</code>.
     */
    public static final String END_OF_MEDIA = "endOfMedia";

    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when an error had occurred.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>String</code> object specifying the error message.
     * <p>
     * Value <code>error</code> is assigned to <code>ERROR</code>.
     */
    public static final String ERROR = "error";

    
    /** 
     * @API JSR-135
     *
     * Posted when an error occurs during the recording.
     * The current recording will be discarded.  The 
     * application may set a new record location or
     * stream to start recording again.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>String</code> object specifying the error message.
     * <p>
     * Value <code>recordError</code> is assigned to
     * <code>RECORD_ERROR</code>.
     */
      public static final String RECORD_ERROR = "recordError";

    /** 
     * @API JSR-135
     *
     * Posted when recording is started.
     * <p>
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media
     * time when the recording is started.
     * <p>
     * Value <code>recordStarted</code> is assigned to 
     * <code>RECORD_STARTED</code>.
     */
    public static final String RECORD_STARTED = "recordStarted";
    
    /** 
     * @API JSR-135
     *
     * Posted when recording is stopped.
     * <p>
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media 
     * time when the recording stopped.
     * <p>
     * Value <code>recordStopped</code> is assigned to 
     * <code>RECORD_STOPPED</code>.
     */
    public static final String RECORD_STOPPED = "recordStopped";

    
    
    
    /** 
     * @API JSR-135 
     *
     * Posted when the size of the video is changed either because
     * the source video size or the display size is changed.  
     * When this event is received, the <code>eventData</code> parameter
     * will be a <a href="control/VideoControl.html">
     * <code>VideoControl</code></a>
     * object.  The new sizes
     * can be queried from the <code>VideoControl</code>.
     * <p>
     * Value <code>sizeChanged</code> is assigned to 
     * <code>SIZE_CHANGED</code>.
     */
    public static final String SIZE_CHANGED = "sizeChanged";

    
    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when a <code>Player</code> is started.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media
     * time when the <code>Player</code> is started.
     * <p>
     * Value <code>started</code> is assigned to <code>STARTED</code>.
     */
    public static final String STARTED = "started";
    
    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when a <code>Player</code> stops in response to the
     * <code>stop</code> method call.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media 
     * time when the <code>Player</code> stopped.
     * <p>
     * Value <code>stopped</code> is assigned to <code>STOPPED</code>.
     */
    public static final String STOPPED = "stopped";

    /** 
     * @API JSR-135
     *
     * Posted when a <code>Player</code> is stopped as responding to
     * the <code>setStopTime</code> call using the 
     * <code>StopTimeControl</code>.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <code>Long</code> object designating the media 
     * time when the <code>Player</code> is stopped.
     * <p>
     * Value <code>stoppedAtTime</code> is assigned to 
     * <code>STOPPED_AT_TIME</code>.
     */
    public static final String STOPPED_AT_TIME = "stoppedAtTime";
      

    
    /**
     * @API MIDP-2.0
     * @API MMAPI-1.0
     *
     * Posted when the volume of an audio device is changed.
     * When this event is received, the <code>eventData</code> parameter
     * will be a <a href="control/VolumeControl.html">
     * <code>VolumeControl</code></a>
     * object.  The new volume
     * can be queried from the <code>VolumeControl</code>.
     * <p>
     * Value <code>volumeChanged</code> is assigned to 
     * <code>VOLUME_CHANGED</code>.
     */
    public static final String VOLUME_CHANGED = "volumeChanged";

	
	/**
	 * @API MIDP-2.0
	 * @API MMAPI-1.0
	 */ 
	public abstract void playerUpdate(Player player, String event, Object eventData);

    

}
