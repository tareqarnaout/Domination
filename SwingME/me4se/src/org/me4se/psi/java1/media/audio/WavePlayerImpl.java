package org.me4se.psi.java1.media.audio;

import java.net.URI;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.microedition.media.PlayerListener;
import javax.microedition.midlet.ApplicationManager;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import org.me4se.impl.BasicMMPlayer;
import org.me4se.psi.java1.gcf.file.FileConnectionImpl;

public class WavePlayerImpl extends BasicMMPlayer implements LineListener {

        private static final Logger LOGGER = Logger.getLogger(WavePlayerImpl.class.getName());

        private static boolean useDefaultMixer;
        private static final Set clipTooLong = new HashSet();
    
	public WavePlayerImpl() {
		super(true);
	}
	
	Clip clip;
	
	AudioInputStream audioInputStream;
	AudioFormat audioFormat;
	DataLine.Info info;
	
        private AudioInputStream getAudioInputStream() throws Exception {
            if (audioInputStream == null) {
                String url = dataSource.getLocator();
                try {
                    // deprecated URL constructor has no validation, so will allow dubious urls with mixed encodings
                    audioInputStream = AudioSystem.getAudioInputStream(new URL(url));
                }
                catch (Exception ex) {
                    LOGGER.log(Level.INFO, "Failed to load with url: " + url, ex);
                    try {
                        // only for actual file urls, try to get with file API
                        if (url.startsWith("file:/")) {
                            //audioInputStream = AudioSystem.getAudioInputStream(new File(new URL(dataSource.getLocator()).getPath()));
                            audioInputStream = AudioSystem.getAudioInputStream(FileConnectionImpl.urlToFile(url));
                        }
                        else {
                            audioInputStream = AudioSystem.getAudioInputStream(new URI(url).toURL());
                        }
                    }
                    catch (Exception ex2) {
                        LOGGER.log(Level.WARNING, "Failed to load with file, falling back to loading all data.", ex2);
                        //audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(source.getInputStream(), 1024));
                        audioInputStream = AudioSystem.getAudioInputStream(dataSource.getInputStream());
                    }
                }
            }

            return audioInputStream;
        }
	
	public void realizeImpl() throws Exception {
                getAudioInputStream();
		audioFormat = audioInputStream.getFormat();
		LOGGER.fine("AudioFormat = " + audioFormat.toString());
		info = new DataLine.Info(Clip.class, audioInputStream.getFormat(), ((int) audioInputStream.getFrameLength() * audioFormat.getFrameSize()));		
		if(audioFormat.getFrameRate() != AudioSystem.NOT_SPECIFIED){
			duration = (long) (audioInputStream.getFrameLength() * 1000000 / audioFormat.getFrameRate());
		//	System.out.println("Audio clip duration: "+duration/1000+" ms");
		}
	}

	public void startImpl() throws Exception {
		LOGGER.fine("Start called for clip: "+clip);

		if (clip == null) {
                        getAudioInputStream();

                        if (AudioSystem.isLineSupported(info)) {
                            clip = (Clip) AudioSystem.getLine(info);
                        }
                        else {
                            if (useDefaultMixer) {
                                clip = AudioSystem.getClip(null);
                            }
                            else {
                                try {
                                    clip = AudioSystem.getClip();
                                }
                                catch(Exception ex) { // java.lang.IllegalArgumentException: No line matching interface Clip supporting format PCM_SIGNED unknown sample rate, 16 bit, stereo, 4 bytes/frame, big-endian is supported.
                                    LOGGER.log(Level.INFO, "failed to getClip()", ex);
                                    // not sure what the solution to this error is, but one thing we can try is useDefaultMixer
                                    useDefaultMixer = true;
                                    // this can also throw:
                                    // java.lang.IllegalArgumentException: Mixer not supported: null 
                                    clip = AudioSystem.getClip(null);
                                }

                                // on Linux java 1.8 PulseAudioClip is nasty and does not work, 
                                // does not allow loading audiostream with unknown length,
                                // and has deadlocks when playing more then one song at the same time
                                if (!useDefaultMixer && "org.classpath.icedtea.pulseaudio.PulseAudioClip".equals(clip.getClass().getName())) {
                                    try {
                                        clip.close();
                                    }
                                    catch (Throwable th) {}
                                    useDefaultMixer = true;
                                    clip = AudioSystem.getClip(null);
                                }
                            }
                        }

                        if (AudioSystem.isLineSupported(new DataLine.Info(SourceDataLine.class, audioInputStream.getFormat(), AudioSystem.NOT_SPECIFIED))) {
                            // we can only attempt to call clip.open once, if it fails, we need to re-create the audioInputStream
                            // thats why we use lots of if-checks, and not try-catches
                            clip.open(audioInputStream);
                        }
                        else {
                            String filename = dataSource.getLocator();
                            int ch = audioFormat.getChannels();
                            float rate = audioFormat.getSampleRate();
                            AudioFormat af = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, rate, 16, ch, ch * 2, rate, false);
                            if (AudioSystem.isConversionSupported(af, audioFormat)) {
                                try {
                                    audioInputStream = AudioSystem.getAudioInputStream(af, audioInputStream);
                                    if (clipTooLong.contains(filename)) {
                                        audioInputStream = new AudioInputStream(audioInputStream, af, 1000000);
                                    }
                                    clip.open(audioInputStream);
                                }
                                catch (LineUnavailableException ex) {
                                    LOGGER.info("CLIP TOO LONG, TRYING SHORTER CLIP " + filename + " " + ex);
                                    if (filename != null) {
                                        clipTooLong.add(filename);
                                    }
                                    // as we have already tried to play the audio stream, its messed up,
                                    // so we need to reset it and try again
                                    audioInputStream.close();
                                    audioInputStream = null;
                                    getAudioInputStream();
                                    // make it shorter and try again
                                    audioInputStream = AudioSystem.getAudioInputStream(af, audioInputStream);
                                    audioInputStream = new AudioInputStream(audioInputStream, af, 1000000);
                                    clip.open(audioInputStream);
                                }
                            }
                            else {
                                LOGGER.info("WARN: standard open and conversion failed, trying fallback for " + dataSource.getLocator());
                                // fallback for odd au files like 'attack.au' or 'won-against-all-troops-medieval.au' maybe 'Victory2.au'
                                clip.open(audioInputStream);
                            }
                        }

                        // setup manual looping
			clip.addLineListener(this);
		}
                // automatic looping, but we want to notify listeners on each end, so we do manual looping, line above
                //clip.loop(loopCount);
                
                if (desiredTime != -1) {
                        clip.setMicrosecondPosition(desiredTime);
                }
                // then when it just comes to an end naturally,
                // next time we want to start again at the start
                desiredTime = 0;
                
                clip.start();

                //state = STARTED;
                //startListenerNotification(PlayerListener.STARTED, null);
	}

	public void stopImpl() throws Exception {
            LOGGER.fine("stopImpl: " + clip);
            
		if(clip != null){
			desiredTime = clip.getMicrosecondPosition();
			if(desiredTime >= clip.getMicrosecondLength()){
				desiredTime = 0;
			}
			clip.stop();
		}
	}
        
        public void closeImpl() {
            LOGGER.info("closeImpl: " + clip);
            if (clip != null) {
                clip.close();
                clip = null;
            }
            if (audioInputStream != null) {
                try {
                    audioInputStream.close();
                }
                catch(Exception ex) {
                    ex.printStackTrace();
                }
                audioInputStream = null;
            }
        }

	public void update(LineEvent event) {
		LOGGER.fine("Event: "+event +";  clip: "+clip);

		LineEvent.Type type = event.getType();

		if (type.equals(LineEvent.Type.STOP) && state == STARTED) {
			if(clip != null && (loopCount > 1 || loopCount == -1)){
				notifyListeners(PlayerListener.END_OF_MEDIA, null);
				clip.setMicrosecondPosition(0);
				clip.start();
				if(loopCount > 1){
					loopCount--;
				}
			}
			else{
				//if(state == STARTED){
					state = PREFETCHED;
				//}
                                ApplicationManager.getInstance().activePlayers.removeElement(this);
				notifyListeners(PlayerListener.END_OF_MEDIA, null);
				//if(clip != null){
				//	clip.close();
				//	clip = null;
				//}
			}
			
		}
/*		else if(type.equals(LineEvent.Type.START)){
			if(state != STARTED){
				state = STARTED;
			}
			notifyListeners(PlayerListener.STARTED, null);
		}*/
	}
	

    public long getMediaTime() {
        return clip == null ? desiredTime: clip.getMicrosecondPosition();
    }


    public String getContentType() {
    	return dataSource.getContentType();
    }


    /* TBD 
    public Control[] getControls() {
        System.out.println("BasicMMPlayer.getControls()");
        return new Control[]{nullControl};
    }

    public Control getControl(String s) {
        System.out.println("BasicMMPlayer.getControl("+s+")");
        return nullControl;
    }
	*/
}
