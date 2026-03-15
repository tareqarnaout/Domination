package javax.microedition.media;

import net.yura.ios.iOSUtil;
import net.yura.mobile.util.SystemUtil;
import org.moe.natj.general.ptr.Ptr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import apple.avfaudio.AVAudioPlayer;
import apple.avfaudio.AVAudioSession;
import apple.avfaudio.protocol.AVAudioPlayerDelegate;
import apple.foundation.NSData;
import apple.foundation.NSError;
import apple.foundation.NSURL;
import apple.uniformtypeidentifiers.UTType;

public class AudioPlayer implements Player, AVAudioPlayerDelegate {

    public static final AVAudioSession audioSession = AVAudioSession.sharedInstance();

    /**
     * we need to keep a reference to all players that are playing or iOS gets confused
     * when the references of players still playing get collected and crashes
     * https://stackoverflow.com/a/50530407
     */
    private static Set<AudioPlayer> allSounds = ConcurrentHashMap.newKeySet();

    //AVPlayer player works equally well with local and remote media files
    //AVAudioPlayer Apple recommends that you use this class for audio playback unless you are playing audio captured from a network stream
    final AVAudioPlayer player;
    final List<PlayerListener> listeners = new ArrayList<>();

    private final static double SECONDS_MICROSECOND = 1_000_000D;
/*
    public static void configureAudioSession() {
        try {
            // Set the audio session category and mode.
            // is "options: [.mixWithOthers]" needed??
            boolean success = iOSUtil.doTry((err) -> audioSession.setCategoryError(AVFAudio.AVAudioSessionCategoryAmbient(), err));
            if (!success) {
                throw new Exception("result false, failed to set Category");
            }
            // WARNING! blocking operation, should be done in background thread
            // active may only be needed for "Playback" Category, docs are not very clear
            // if we do need to call this, do we need to call it when app comes back from background?
            //boolean success2 = iOSUtil.doTry((err) -> audioSession.setActiveError(true, err));
            //if (!success2) {
            //    throw new Exception("result false, failed to set Active");
            //}
        }
        catch (Exception ex) {
            System.out.println("Failed to set the audio session configuration: " + ex);
        }
    }
*/
    public AudioPlayer(InputStream ins, String mimeType) throws IOException, MediaException {

        UTType type = UTType.typeWithMIMEType(mimeType);
        if (type == null) {
            throw new MediaException("unknown media type: " + mimeType);
        }

        //byte[] bytes = libcore.io.Streams.readFully(ins);
        byte[] bytes;
        try {
            bytes = SystemUtil.getData(ins, -1);
        }
        finally {
            ins.close();
        }

        NSData data = iOSUtil.toNSData(bytes, 0, bytes.length);

        Ptr<NSError> outError = PtrFactory.newObjectReference(NSError.class);
        player = AVAudioPlayer.alloc().initWithDataFileTypeHintError(data, type.identifier(), outError);
        if (outError.get() != null) {
            throw new IOException("AVAudioPlayer Error: " + outError.get());
        }
        player.setDelegate(this);
    }

    public AudioPlayer(String locator) throws IOException {
        NSURL nsUrl = iOSUtil.toNSURL(locator);

        Ptr<NSError> outError = PtrFactory.newObjectReference(NSError.class);
        player = AVAudioPlayer.alloc().initWithContentsOfURLError(nsUrl, outError);
        if (outError.get() != null) {
            throw new IOException("AVAudioPlayer Error: " + outError.get());
        }
        player.setDelegate(this);
    }

    public void audioPlayerDecodeErrorDidOccurError(AVAudioPlayer player, NSError error) {
        firePlayerUpdate(PlayerListener.ERROR, error);
    }

    public void audioPlayerDidFinishPlayingSuccessfully(AVAudioPlayer player, boolean flag) {
        firePlayerUpdate(PlayerListener.END_OF_MEDIA, null);
    }

    /**
     * @see javax.microedition.media.player.AudioPlayer#sendListenerEvent(String, Object)
     */
    private void firePlayerUpdate(String event, Object eventData) {
        // TODO on android this is run on UI thread, should we also do that here?
        // TODO what if the listener calls removePlayerListener, we will get a ConcurrentModificationException
        for (PlayerListener listener : listeners) {
            try {
                listener.playerUpdate(this, event, eventData);
            }
            catch (Exception ex) {
                Logger.getLogger(AudioPlayer.class.getName()).log(Level.WARNING, "error firing PlayerListener " + listener, ex);
            }
        }
    }

    @Override
    public Control getControl(String controlType) {
        // TODO control things like volume
        return null;
    }

    @Override
    public Control[] getControls() {
        return new Control[0];
    }

    @Override
    public void addPlayerListener(PlayerListener playerListener) {
        listeners.add(playerListener);
    }

    @Override
    public void removePlayerListener(PlayerListener playerListener) {
        listeners.remove(playerListener);
    }

    @Override
    public void deallocate() {
        //player.dealloc(); not this
    }

    @Override
    public String getContentType() {
        //player.format();
        //player.url();
        return null; // TODO
    }

    @Override
    public long getDuration() {
        return (long) (player.duration() * SECONDS_MICROSECOND);
    }

    @Override
    public long getMediaTime() {
        return (long) (player.currentTime() * SECONDS_MICROSECOND);
    }

    /**
     * UNREALIZED -> REALIZED -> PREFETCHED -> STARTED
     */
    @Override
    public int getState() {
        return player.isPlaying() ? STARTED : REALIZED;
    }

    @Override
    public void prefetch() throws MediaException {
        // this is not NEEDED, but in case we want to prefetch, we can give that option
        player.prepareToPlay();
    }

    @Override
    public void realize() throws MediaException {
        // not needed
    }

    @Override
    public void setLoopCount(int count) {
        player.setNumberOfLoops(count);
    }

    @Override
    public long setMediaTime(long now) throws MediaException {
        player.setCurrentTime(now / SECONDS_MICROSECOND);
        return (long) (player.currentTime() * SECONDS_MICROSECOND);
    }

    @Override
    public void start() throws MediaException {

        //boolean isOtherAudioPlaying = AVAudioSession.sharedInstance().isOtherAudioPlaying();
        // if user is watching video or playing music, then do not play sound
        // tested with youtube video in browser and spotify music
        if (audioSession.secondaryAudioShouldBeSilencedHint()) {
            return;
        }

        boolean success = player.play();
        if (success) {
            allSounds.add(this);
            firePlayerUpdate(PlayerListener.STARTED, getMediaTime());
        }
        else {
            throw new MediaException("unable to start playback! " + this);
        }
    }

    @Override
    public void stop() throws MediaException {
        player.pause();
        firePlayerUpdate(PlayerListener.STOPPED, getMediaTime());
    }

    @Override
    public void close() {
        // TODO some places say this needs to be called on iOSUtil.callOnMainThread
        player.stop();
        allSounds.remove(AudioPlayer.this);
        firePlayerUpdate(PlayerListener.CLOSED, null);
    }

    @Override
    public String toString() {
        return super.toString() + " " + player + " " + player.url();
    }

    public static void pauseAll() {
        AudioPlayer[] sounds = allSounds.toArray(new AudioPlayer[0]);
        for (AudioPlayer sound : sounds) {
            try {
                sound.player.pause();
            }
            catch (Exception ex) {
                Logger.getLogger(AudioPlayer.class.getName()).log(Level.WARNING, "unable to pause " + sound, ex);
            }
        }
    }

    public static void unpauseAll() {
        AudioPlayer[] sounds = allSounds.toArray(new AudioPlayer[0]);
        for (AudioPlayer sound : sounds) {
            try {
                sound.player.play();
            }
            catch (Exception ex) {
                Logger.getLogger(AudioPlayer.class.getName()).log(Level.WARNING, "unable to unpause " + sound, ex);
            }
        }
    }
}
