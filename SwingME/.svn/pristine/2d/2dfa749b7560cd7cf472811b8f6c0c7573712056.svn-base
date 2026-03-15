package javax.microedition.media.player;

import android.media.MediaPlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @see AudioPlayer
 */
public class AudioPlayerTest {

    @Test
    public void findConstantsByValueAndPrefix() {

        String error = AudioPlayer.findConstantsByValueAndPrefix(MediaPlayer.class, "MEDIA_ERROR_", 1);
        assertEquals("MEDIA_ERROR_UNKNOWN", error);

        String error2 = AudioPlayer.findConstantsByValueAndPrefix(MediaPlayer.class, "MEDIA_ERROR_", -19);
        assertEquals(null, error2);
    }
}