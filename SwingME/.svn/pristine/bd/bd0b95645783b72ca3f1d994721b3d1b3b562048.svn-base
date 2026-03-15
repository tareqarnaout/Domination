package javax.microedition.amms;

import net.yura.ios.iOSImageEncoder;

public class GlobalManager {
    public static MediaProcessor createMediaProcessor(String string) {
        if ("image/raw".equals(string)) {
            return new iOSImageEncoder();
        }
        throw new RuntimeException();
    }
}
