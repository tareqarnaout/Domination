package javax.microedition.media;

import java.io.IOException;

public class Manager {

    public static final String MIDI_DEVICE_LOCATOR = "device://midi";
    public static final String TONE_DEVICE_LOCATOR = "device://tone";

    /**
     * Wave audio files: audio/x-wav
     * AU audio files: audio/basic
     * MP3 audio files: audio/mpeg
     * MIDI files: audio/midi
     * Tone sequences: audio/x-tone-seq
     */
    public static Player createPlayer(java.io.InputStream ins, String type) throws IOException, MediaException {
        return new AudioPlayer(ins, type);
    }

    public static Player createPlayer(String locator) throws IOException, MediaException {
        Player player;
        if (locator == null) {
            player = null;
        }
        else if (locator.startsWith("capture://video")) {
            //player = new CameraPlayer();
            throw new RuntimeException("not implemented");
        }
        else if (TONE_DEVICE_LOCATOR.equals(locator)) {
            player = new TonePlayer();
        }
        else if (locator.startsWith("file://")) {
            player = new AudioPlayer(locator);
        }
        else {
            // TODO or "http://abc.wav"
            throw new MediaException("unsupported format: " + locator);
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
