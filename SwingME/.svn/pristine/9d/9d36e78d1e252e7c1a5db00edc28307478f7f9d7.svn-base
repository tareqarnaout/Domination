package javax.microedition.media.player;

import android.content.res.AssetFileDescriptor;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import net.yura.android.AndroidMeApp;
import net.yura.mobile.logging.Logger;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.media.Control;
import javax.microedition.media.MediaException;
import javax.microedition.media.PlayerListener;

public class AudioPlayer extends BasicPlayer implements MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {

    private static final List<MediaPlayer> playing = new ArrayList<>();

    private final MediaPlayer player;

    public AudioPlayer(String locator) throws MediaException, IOException {

        player = new MediaPlayer();

        if (locator.startsWith("file:///android_asset/")) {
            String name = locator.substring("file:///android_asset/".length());
            AssetFileDescriptor afd = AndroidMeApp.getContext().getAssets().openFd(name);
            player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
        }
        else {
            //mediaplayer.setDataSource(context, Uri.parse("android.resource://urpackagename/res/raw/urmp3name");
            //player.setDataSource(locator); // need to ONLY pass the path
            throw new MediaException("can not handle: " + locator);
        }

        player.setOnCompletionListener(this);
        player.setOnErrorListener(this);
    }

    /**
     * This is called when NOT looped and when we reach the end of the sound
     */
    @Override
    public void onCompletion(MediaPlayer mp) {
        playing.remove(player);
        sendListenerEvent(PlayerListener.END_OF_MEDIA, null);
    }

    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {

        try {
            String whatString = findConstantsByValueAndPrefix(MediaPlayer.class, "MEDIA_ERROR_", what);
            String extraString = findConstantsByValueAndPrefix(MediaPlayer.class, "MEDIA_ERROR_", extra);
            if (extraString == null) {
                extraString = findConstantsByValueAndPrefix(AudioTrack.class, "ERROR_", extra);
            }
            System.out.println("AudioPlayer onError what " + whatString + " (" + what + ") extra " + extraString + " (" + extra + ")");
        }
        catch (Throwable ex) {
            System.out.println("unable to print error string" + ex);
        }

        sendListenerEvent(PlayerListener.ERROR, what + " " + extra);
        return false;
    }

    public static void onPause() {
        try {
            for (MediaPlayer mp : playing) {
                mp.pause();
            }
        }
        catch (Exception ex) {
            Logger.warn("unable to pause: " + playing, ex);
        }
    }

    public static void onResume() {
        try {
            for (MediaPlayer mp : playing) {
                mp.start();
            }
        }
        catch (Exception ex) {
            Logger.warn("unable to resume: " + playing, ex);
        }
    }

    @Override
    public void setLoopCount(int count) throws IllegalArgumentException, IllegalStateException {
        super.setLoopCount(count);

        player.setLooping(count == -1);
        // TODO support looping other numbers
    }

    @Override
    protected void doRealize() throws MediaException {

    }

    @Override
    protected void doPrefetch() throws MediaException {
        try {
            player.prepare();
        }
        catch (IOException ex) {
            MediaException mex = new MediaException("unable to prepare: " + player);
            mex.initCause(ex);
            throw mex;
        }
    }

    @Override
    protected void doStart() throws MediaException {
        player.start();
        playing.add(player);
    }

    @Override
    protected void doStop() throws MediaException {
        player.pause();
        playing.remove(player);
    }

    @Override
    protected void doDeallocate() {
        player.stop();
    }

    @Override
    protected void doClose() {
        player.release();
    }

    @Override
    protected long doSetMediaTime(long now) throws MediaException {
        player.seekTo((int) (now / 1000L));
        return player.getCurrentPosition() * 1000L;
    }

    @Override
    protected long doGetMediaTime() {
        return player.getCurrentPosition() * 1000L;
    }

    @Override
    protected long doGetDuration() {
        return player.getDuration() * 1000L;
    }

    @Override
    protected Control[] doGetControls() {
        return new Control[0];
    }

    @Override
    protected Control doGetControl(String type) {
        return null;
    }

    @Override
    public String getContentType() {
        // getTrackInfo returns a empty array, so this does not work
        //return player.getTrackInfo()[0].getFormat().getString(MediaFormat.KEY_MIME);
        return null;
    }

    public static String findConstantsByValueAndPrefix(Class<?> clazz, String prefix, int value) {
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            try {
                if (Modifier.isStatic(field.getModifiers())
                        && Modifier.isFinal(field.getModifiers())
                        && field.getType() == int.class
                        && field.getName().startsWith(prefix)) {

                    field.setAccessible(true);
                    if (field.getInt(null) == value) {
                        return field.getName();
                    }
                }
            }
            catch (Exception e) { }
        }

        return null;
    }
}
