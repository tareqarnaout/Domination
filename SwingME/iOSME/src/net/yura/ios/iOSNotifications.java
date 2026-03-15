package net.yura.ios;

import java.util.Map;
import javax.microedition.midlet.MIDlet;
import apple.foundation.NSError;
import apple.foundation.NSNumber;
import apple.foundation.NSURL;
import apple.uikit.UIApplication;
import apple.usernotifications.UNMutableNotificationContent;
import apple.usernotifications.UNNotification;
import apple.usernotifications.UNNotificationAttachment;
import apple.usernotifications.UNNotificationContent;
import apple.usernotifications.UNNotificationRequest;
import apple.usernotifications.UNNotificationResponse;
import apple.usernotifications.UNNotificationSettings;
import apple.usernotifications.UNTimeIntervalNotificationTrigger;
import apple.usernotifications.UNUserNotificationCenter;
import apple.usernotifications.enums.UNAuthorizationOptions;
import apple.usernotifications.enums.UNAuthorizationStatus;
import apple.usernotifications.enums.UNNotificationPresentationOptions;
import apple.usernotifications.enums.UNNotificationSetting;
import apple.usernotifications.protocol.UNUserNotificationCenterDelegate;

public class iOSNotifications implements UNUserNotificationCenterDelegate {

    public static final String NOTIFICATION_AUTHORIZATION_STATUS = "iosNotificationSetting";

    public static void init() {
        try {
            // if (NSProcessInfo.processInfo().isOperatingSystemAtLeastVersion(new NSOperatingSystemVersion(10, 0, 0))) {
            // this is needed to allow showing local notifications when the app is in foreground.
            UNUserNotificationCenter notificationCenter = UNUserNotificationCenter.currentNotificationCenter(); // iOS 10
            notificationCenter.setDelegate(new iOSNotifications());

            checkNotificationAuthorization();
        }
        catch (Throwable th) {
            // if anything goes wrong with starting the notification system, we do not want to kill the whole app
            th.printStackTrace();
        }
    }

    /**
     * this is needed to allow local notifications to display when the app is already open (in foreground)
     */
    @Override
    public void userNotificationCenterWillPresentNotificationWithCompletionHandler(UNUserNotificationCenter center, UNNotification notification, Block_userNotificationCenterWillPresentNotificationWithCompletionHandler completionHandler) {
        completionHandler.call_userNotificationCenterWillPresentNotificationWithCompletionHandler(UNNotificationPresentationOptions.Sound | UNNotificationPresentationOptions.Alert | UNNotificationPresentationOptions.Badge);
    }

    @Override
    public void userNotificationCenterDidReceiveNotificationResponseWithCompletionHandler(UNUserNotificationCenter center, UNNotificationResponse response, Block_userNotificationCenterDidReceiveNotificationResponseWithCompletionHandler completionHandler) {
        // Handle the actions for the notification

        UNNotificationContent content = response.notification().request().content();
        Map<?, ?> customParams = content.userInfo();

        System.out.println("notification with extras " + customParams);
        //String queryString = Url.toQueryString(new Hashtable(customParams));

        try {
            MIDlet.DEFAULT_MIDLET.openNotification(customParams);
        }
        catch (Exception ex) {
            ex.printStackTrace();
        }

        // user clicked on notification, we can clear the app icon badge
        try {
            UNUserNotificationCenter.currentNotificationCenter().setBadgeCountWithCompletionHandler(0, null);
        }
        catch (Throwable th) {
            UIApplication.sharedApplication().setApplicationIconBadgeNumber(0);
        }
    }

    /**
     * token can change at any time, so app needs to keep asking for it on launch or some other time
     * https://developer.apple.com/library/archive/documentation/NetworkingInternet/Conceptual/RemoteNotificationsPG/HandlingRemoteNotifications.html#//apple_ref/doc/uid/TP40008194-CH6-SW3
     * this method MUST be called on the main UI Thread
     */
    public static void getToken() {
        UIApplication app = UIApplication.sharedApplication();
        app.registerForRemoteNotifications();
    }

    public static void requestNotificationAuthorization() {
        UNUserNotificationCenter notificationCenter = UNUserNotificationCenter.currentNotificationCenter();
        notificationCenter.requestAuthorizationWithOptionsCompletionHandler(UNAuthorizationOptions.Alert | UNAuthorizationOptions.Sound | UNAuthorizationOptions.Badge,
                new UNUserNotificationCenter.Block_requestAuthorizationWithOptionsCompletionHandler() {
                    @Override
                    public void call_requestAuthorizationWithOptionsCompletionHandler(boolean granted, NSError error) {
                        System.out.println("notificationCenter.requestAuthorization " + granted + " " + error);

                        checkNotificationAuthorization(); // update system setting
                    }
                });
    }

    public static void showNotification(String title, String message, int num, Map<?,?> extras) {
        UNUserNotificationCenter notificationCenter = UNUserNotificationCenter.currentNotificationCenter();

        UNMutableNotificationContent content = UNMutableNotificationContent.alloc().init();
        content.setTitle(title);
        content.setBody(message);
        //content.setSound(UNNotificationSound.defaultSound());
        content.setBadge(NSNumber.numberWithLong(UIApplication.sharedApplication().applicationIconBadgeNumber() + num));

        content.setUserInfo(iOSUtil.toNSDictionary(extras));

        UNTimeIntervalNotificationTrigger trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeIntervalRepeats(0.1, false);

        String uuidString = "notificationIdentifier"; //UUID.randomUUID().toString();
        UNNotificationRequest request = UNNotificationRequest.requestWithIdentifierContentTrigger(uuidString, content, trigger);

        notificationCenter.addNotificationRequestWithCompletionHandler(request, new UNUserNotificationCenter.Block_addNotificationRequestWithCompletionHandler() {
            @Override
            public void call_addNotificationRequestWithCompletionHandler(NSError error) {
                if (error != null) {
                    System.out.println("error showing notification " + error);
                }
                else {
                    System.out.println("showing notification");
                }
            }
        });
    }

    public static void checkNotificationAuthorization() {

        UNUserNotificationCenter notificationCenter = UNUserNotificationCenter.currentNotificationCenter();
        notificationCenter.getNotificationSettingsWithCompletionHandler(new UNUserNotificationCenter.Block_getNotificationSettingsWithCompletionHandler() {
            @Override
            public void call_getNotificationSettingsWithCompletionHandler(UNNotificationSettings settings) {
                long status = settings.authorizationStatus();

                if (status == UNAuthorizationStatus.Denied) {
                    System.out.println("[iOSNotifications] notifications not allowed");

                    System.setProperty(NOTIFICATION_AUTHORIZATION_STATUS, "off");
                }
                else if (status == UNAuthorizationStatus.NotDetermined) {
                    // not determined, ask user for permission now
                    System.out.println("[iOSNotifications] not determined, ask user for permission now");

                    System.setProperty(NOTIFICATION_AUTHORIZATION_STATUS, "ask");
                }
                else {
                    if (settings.alertSetting() == UNNotificationSetting.Enabled) {
                        // Schedule an alert-only notification.
                        System.out.println("[iOSNotifications] Schedule an alert-only notification.");
                    }
                    else {
                        // Schedule a notification with a badge and sound.
                        System.out.println("[iOSNotifications] Schedule a notification with a badge and sound.");
                    }

                    System.setProperty(NOTIFICATION_AUTHORIZATION_STATUS, "on");
                }
            }
        });
    }
}
