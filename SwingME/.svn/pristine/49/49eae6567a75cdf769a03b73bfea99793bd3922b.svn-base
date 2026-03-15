package net.yura.android.push;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import javax.microedition.midlet.MIDlet;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import androidx.annotation.NonNull;

public class FCMIntentService extends FirebaseMessagingService {

    /**
     * This gets called from inside the FirebaseMessagingService, so we dont want to throw into there.
     */
    @Override
    public void onNewToken(@NonNull String registrationId) {
        try {
            FCMServerUtilities.logger.info("Device registered: FCM regId = " + registrationId);
            PushRegistrar.setRegisteredOnServer(null);

            MIDlet.DEFAULT_MIDLET.pushNotificationsToken(FCMServerUtilities.SYSTEM_NAME, registrationId);
        }
        catch (Exception ex) {
            FCMServerUtilities.logger.log(Level.WARNING, "failed to handle onNewToken " + registrationId, ex);
        }
    }

    /**
     * @see MiniLobbyClient#notify(net.yura.lobby.model.Game, boolean)
     */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage){
        String from = remoteMessage.getFrom();
        Map<String, String> data = remoteMessage.getData();

        Map<String, Object> extras = new HashMap(data);

        String msg = (String) extras.remove("message");
        String message = msg == null ? "Received message" : msg;
        FCMServerUtilities.logger.info(from + ": " + message);

        // notifies user
        MIDlet.showNotification(getAppName(this), message, getAppIcon(this), -1, extras);
    }

    @Override
    public void onDeletedMessages() {
        String message = "Received deleted messages notification ";
        FCMServerUtilities.logger.info(message);
        // notifies user
        MIDlet.showNotification(getAppName(this), message, getAppIcon(this), -1, Collections.EMPTY_MAP);
    }

    @Override
    public void onSendError(@NonNull String s, @NonNull Exception ex) {
        FCMServerUtilities.logger.info("Received error: " + s + " " + ex);
    }

    @Override
    public void onMessageSent(@NonNull String s) {
        FCMServerUtilities.logger.info("onMessageSent: "+s);
    }



    public static String getAppName(Context context) {
        PackageManager pm = context.getPackageManager();
        ApplicationInfo ai = context.getApplicationInfo();
        // ai.loadLabel(pm).toString();
        return pm.getApplicationLabel(ai).toString();
    }

    public static int getAppIcon(Context context) {
        ApplicationInfo ai = context.getApplicationInfo();
        return ai.icon;
    }
}
