package javax.microedition.media;

import java.io.IOException;
import javax.microedition.media.player.AudioPlayer;
import javax.microedition.media.player.CameraPlayer;
import javax.microedition.media.protocol.DataSource;

public class Manager {

    public static final String MIDI_DEVICE_LOCATOR = "device://midi";
    public static final String TONE_DEVICE_LOCATOR = "device://tone";

    public static Player createPlayer(java.io.InputStream ins, String type) throws IOException, MediaException {
        throw new MediaException("unable to create player for: " + type);
    }

    public static Player createPlayer(DataSource source) throws IOException, MediaException {
        throw new MediaException("unable to create player for: " + source);
    }

    public static Player createPlayer(String locator) throws IOException, MediaException {
        Player player;
        if (locator == null) {
            player = null;
        }
        else if (locator.startsWith("capture://video")) {
            player = new CameraPlayer();
        }
        else if (TONE_DEVICE_LOCATOR.equals(locator)) {
            player = new TonePlayer();
        }
        else if (locator.startsWith("file:/")) {
            // we can NOT play 'au' files on android :-(
            // error (1, -2147483648)
            // java.io.IOException: Prepare failed.: status=0x1
            player = new AudioPlayer(locator);
        }
        else {
            throw new MediaException("unable to create player for: " + locator);
        }

        return player;
    }

    public static void playTone(int note, int duration, int volume) throws MediaException {
        // do nothing
    }

    public static String[] getSupportedContentTypes(String protocol) {
        String[] res;
        if (protocol == null || "capture".equals(protocol)) {
            res = new String[] {"video"};
        }
        else {
            res = new String[0];
        }
        return res;
    }

    public static String[] getSupportedProtocols(String contentType) {
        String[] res;
        if (contentType == null || "video".equals(contentType)) {
            res = new String[] {"capture"};
        }
        else {
            res = new String[0];
        }
        return res;
    }
}
