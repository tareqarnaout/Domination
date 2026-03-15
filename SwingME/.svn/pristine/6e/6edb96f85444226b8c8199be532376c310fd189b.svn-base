package javax.microedition.midlet;

import net.yura.ios.iOSNotifications;
import net.yura.ios.WebViewController;
import net.yura.ios.iOSUtil;
import net.yura.mobile.logging.Logger;
import net.yura.mobile.util.Url;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URLConnection;
import java.util.Map;
import javax.microedition.io.ConnectionNotFoundException;
import javax.microedition.lcdui.Display;
import apple.c.Globals;
import apple.coregraphics.c.CoreGraphics;
import apple.foundation.NSArray;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSError;
import apple.foundation.NSURL;
import apple.foundation.NSURLComponents;
import apple.messageui.MFMailComposeViewController;
import apple.messageui.protocol.MFMailComposeViewControllerDelegate;
import apple.uikit.UIActivityViewController;
import apple.uikit.UIApplication;
import apple.uikit.UINavigationController;
import apple.uikit.UIPasteboard;
import apple.uikit.UIPopoverPresentationController;
import apple.uikit.UIView;
import apple.uikit.UIViewController;
import apple.uikit.enums.UIApplicationState;

public abstract class MIDlet {

    // standard protocols
    public static final String PROTOCOL_HTTP = "http://";
    public static final String PROTOCOL_HTTPS = "https://";
    public static final String PROTOCOL_SMS = "sms:";
    public static final String PROTOCOL_PHONE = "tel:";
    public static final String PROTOCOL_EMAIL = "email:";

    // swingme features
    public static final String PROTOCOL_NOTIFY = "notify:";
    public static final String PROTOCOL_CLIPBOARD = "clipboard:";
    public static final String PROTOCOL_WAKELOCK = "wakelock:";

    // native ios
    public static final String PROTOCOL_NATIVE = "native:";
    public static final String PROTOCOL_NATIVE_FOR_RESULT = "nativeForResult:";

    public static MIDlet DEFAULT_MIDLET;

    private static String platformLastUrl;
    private static long platformLastTime;

    protected MIDlet() {
        DEFAULT_MIDLET = this;
    }

    protected abstract void startApp() throws MIDletStateChangeException;

    protected abstract void pauseApp();

    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;

    // To be overload by children
    public void onResult(int requestCode, int resultCode, Object result) {

    }

    /**
     * kind of almost the same as pauseApp but is NOT called when the user quits the app themselves
     * TODO maybe could be removed one day and functionality merged with pauseApp
     * @see #pauseApp()
     */
    public void saveState() {

    }

    /**
     * not part of J2ME, there is no J2ME way of doing this
     * This is a callback from calling MIDlet.platformRequest("notify://getToken")
     */
    public void pushNotificationsToken(String system, String token) { }
    public void openNotification(Map params) { }

    public final void notifyDestroyed() {
        Globals.exit(0);

        new Thread() {
            public void run() {
                try {
                    // Allow time for threads to gracefully die...
                    sleep(2000);
                    System.exit(0);
                } catch (Throwable e) {
                    //Logger.warn(null, e);
                    e.printStackTrace(); // TODO
                }
            }
        }.start();
    }

    /**
     * called whenever we want to un-pause, so can be called many times
     *
     * @throws MIDletStateChangeException is thrown if the MIDlet cannot start now but might be able to start at a later time.
     */
    public final void doStartApp() {
        try {
            this.startApp();
        }
        catch (Throwable ex) {
            Logger.warn("error in startApp", ex);
        }
    }

    public final void doPauseApp() {
        try {
            this.pauseApp();
        }
        catch (Throwable ex) {
            Logger.warn("error in pauseApp", ex);
        }
    }

    public final void doDestroyApp() {
        try {
            this.destroyApp(true);
        }
        catch (Throwable th) {
            Logger.warn("error in destroyApp(true)", th);
        }
    }

    /**
     * @return true if the MIDlet suite MUST first exit before the content can be fetched. (always FALSE)
     */
    public boolean platformRequest(String url) throws ConnectionNotFoundException {

        try {
            NSURL nsUrl = NSURL.URLWithString(url);
            //NSURLComponents nsurlComponents = NSURLComponents.componentsWithString(url);

            boolean isProtoNative = url.startsWith(PROTOCOL_NATIVE);
            boolean isProtoNativeForRes = url.startsWith(PROTOCOL_NATIVE_FOR_RESULT);

            if (isProtoNative) {
                Class<?> myClass = Class.forName(nsUrl.host());
                UIViewController viewController = ((UIViewController)myClass.getMethod("alloc").invoke(null)).init();

                if (nsUrl.query() != null) {
                    Map<String, String> options = Url.toHashtable(nsUrl.query());
                    for (Map.Entry<String, String> entry : options.entrySet()) {
                        setProperty(viewController, entry.getKey(), entry.getValue());
                    }
                }

                UINavigationController rootViewController = (UINavigationController) iOSUtil.getKeyUIWindow().rootViewController();
                rootViewController.pushViewControllerAnimated(viewController, true);
            }
            else if (isProtoNativeForRes) {
                // TODO launch native stuff
                throw new UnsupportedOperationException();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY + "//requestAuthorization")) {
                iOSNotifications.requestNotificationAuthorization();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY + "//getToken")) {
                iOSUtil.callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        iOSNotifications.getToken();
                    }
                });
            }
            else if (url.startsWith(PROTOCOL_NOTIFY)) {
                Map<String, String> options = Url.toHashtable(nsUrl.query());
                String title = options.remove("title");
                String num = options.remove("num");
                String message = options.remove("message");
                String icon = options.remove("icon"); // iOS does not allow other icons, so we ignore this param
                String onlyBackgroundString = options.remove("onlyBackground");

                boolean onlyBackground = onlyBackgroundString == null ? false : Boolean.parseBoolean(onlyBackgroundString);
                int number = num == null ? 0 : Integer.parseInt(num);

                // applicationState() must be called from UI thread
                iOSUtil.callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!onlyBackground || UIApplication.sharedApplication().applicationState() != UIApplicationState.Active) {
                            iOSNotifications.showNotification(title, message, number, options);
                        }
                    }
                });
            }
            else if (url.equals(PROTOCOL_CLIPBOARD + "//get")) {
                UIPasteboard clipboard = UIPasteboard.generalPasteboard();
                String text = clipboard.string();

            	if (text == null) {
            		System.clearProperty("clipboard.text");
            	}
            	else {
            		System.setProperty("clipboard.text", text); // so far we only support Strings
            	}
            }
            else if (url.startsWith(PROTOCOL_CLIPBOARD + "//put/")) {
                UIPasteboard clipboard = UIPasteboard.generalPasteboard();
            	String text = url.substring("clipboard://put/".length());

            	if (!"".equals(text)) {
                    clipboard.setString(text);
            	}
            }
            else if (url.equals(PROTOCOL_WAKELOCK + "//true")) {
                iOSUtil.callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        UIApplication.sharedApplication().setIdleTimerDisabled(true);
                    }
                });
            }
            else if (url.equals(PROTOCOL_WAKELOCK + "//false")) {
                iOSUtil.callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        UIApplication.sharedApplication().setIdleTimerDisabled(false);
                    }
                });
            }
            else if (url.startsWith(iOSUtil.PROTOCOL_ASSET)) {

                WebViewController webViewController = WebViewController.alloc().init();
                webViewController.setURL(url);

                UINavigationController rootViewController = (UINavigationController) iOSUtil.getKeyUIWindow().rootViewController();
                //presentViewControllerAnimatedCompletion
                rootViewController.pushViewControllerAnimated(webViewController, true);
            }
            else if (url.startsWith("mailto:") && containsQueryParameter(url, "attachment")) {

                // swingme Url does not support mailto
                NSURLComponents urlComponents = NSURLComponents.componentsWithString(url);
                String email = urlComponents.path();
                // we do not use NSURLComponents.queryItems here as that will not decode + and " "
                // https://www.djackson.org/why-we-do-not-use-urlcomponents/
                Map<String, String> query = Url.toHashtable(urlComponents.query());

                UINavigationController rootViewController = (UINavigationController) iOSUtil.getKeyUIWindow().rootViewController();

                // TODO this is not good enough, sometimes it returns true even when the apple Mail app is not installed and can not send this way (e.g. iPhone mini)
                if (canSendMail()) {
                    MFMailComposeViewController mailViewController = MFMailComposeViewController.alloc().init();

                    mailViewController.setMailComposeDelegate(new MFMailComposeViewControllerDelegate() {
                        @Override
                        public void mailComposeControllerDidFinishWithResultError(MFMailComposeViewController controller, long result, NSError error) {
                            controller.dismissViewControllerAnimatedCompletion(true, null);
                        }
                    });

                    if (email != null && !"".equals(email)) {
                        mailViewController.setToRecipients(iOSUtil.arrayWithObjects(email));
                    }

                    for (Map.Entry<String, String> queryItem : query.entrySet()) {
                        String key = queryItem.getKey();
                        String value = queryItem.getValue();
                        if ("subject".equals(key)) {
                            mailViewController.setSubject(value);
                        }
                        else if ("body".equals(key)) {
                            mailViewController.setMessageBodyIsHTML(value, false);
                        }
                        else if ("to".equals(key)) {
                            String[] tos = value.split(",");
                            if (email != null && !"".equals(email)) {
                                mailViewController.setToRecipients((NSArray<String>)NSArray.arrayWithObjects(email, (Object[]) tos));
                            }
                            else {
                                mailViewController.setToRecipients(iOSUtil.arrayWithObjects(tos));
                            }
                        }
                        else if ("cc".equals(key)) {
                            String[] ccs = value.split(",");
                            mailViewController.setCcRecipients(iOSUtil.arrayWithObjects(ccs));
                        }
                        else if ("bcc".equals(key)) {
                            String[] bccs = value.split(",");
                            mailViewController.setBccRecipients(iOSUtil.arrayWithObjects(bccs));
                        }
                        else if ("attachment".equals(key)) {
                            File file = new File(value);
                            //String mimeType = Files.probeContentType(file.toPath()); // only MOE 1.9
                            String mimeType = URLConnection.guessContentTypeFromName(file.getName());
                            if (mimeType == null) {
                                mimeType = "application/octet-stream";
                            }
                            NSData data = NSData.dataWithContentsOfFile(value);
                            mailViewController.addAttachmentDataMimeTypeFileName(data, mimeType, file.getName());
                        }
                        else {
                            System.out.println("WARN unknown mailto component: " + queryItem);
                        }
                    }

                    rootViewController.presentViewControllerAnimatedCompletion(mailViewController, true, null);
                }
                else {
                    // no idea how to make this work
                    //UIDocumentInteractionController docController = UIDocumentInteractionController.interactionControllerWithURL(attachment);
                    //boolean worked = docController.presentOptionsMenuFromRectInViewAnimated(CoreGraphics.CGRectMake(150, 150, 320, 568), iOSUtil.getKeyUIWindow(), true);

                    // TODO this works well, but we can also add other info into it like subject, etc.
                    NSURL attachment = NSURL.fileURLWithPath(query.get("attachment"));
                    UIActivityViewController activityViewController = UIActivityViewController.alloc().initWithActivityItemsApplicationActivities(NSArray.arrayWithObject(attachment), null);

                    // This is NEEDED for iPad! or else it will crash!
                    UIPopoverPresentationController popoverPresentationController = activityViewController.popoverPresentationController();
                    if (popoverPresentationController != null) {
                        UIView view = Display.getDisplay(this).getCurrent().getView();
                        popoverPresentationController.setSourceView(view);
                        // because this view is fullscreen, it is not good enough and will confuse the iOS constraints system
                        // so instead we give it an area that will for sure always be both onscreen and have space near it
                        popoverPresentationController.setSourceRect(CoreGraphics.CGRectMake(0, 0, 50, 50));
                    }

                    rootViewController.presentViewControllerAnimatedCompletion(activityViewController, true, null);
                }
            }
            else {
                // on emulator this returns false correctly, but on real device this can return true, but then fail when open is called.
                // e.g. mailto: url returns false on emulator, but true on device with no Mail app installed, resulting in open failing.
                if (!url.startsWith(PROTOCOL_HTTP) && !url.startsWith(PROTOCOL_HTTPS) && !UIApplication.sharedApplication().canOpenURL(nsUrl)) {
                    throw new Exception("canOpenURL false for url: " + nsUrl);
                }

                try {
                    UIApplication.sharedApplication().openURLOptionsCompletionHandler(nsUrl, (NSDictionary<String, Object>) NSDictionary.dictionary(), new UIApplication.Block_openURLOptionsCompletionHandler() {
                        // called async!!! so only when the current event returns control of the event thread!
                        @Override
                        public void call_openURLOptionsCompletionHandler(boolean success) {
                            // TODO we want to make the platformRequest method throw an error if this returns false
                            System.out.println("openURLOptionsCompletionHandler " + success);
                        }
                    });
                }
                catch (Throwable ex) {
                    UIApplication.sharedApplication().openURL(nsUrl);
                }
            }
        }
        catch (Throwable e) {
            //#debug debug
            //Logger.warn("error handling " + url, e);
            e.printStackTrace(System.out); // TODO

            ConnectionNotFoundException connEx = new ConnectionNotFoundException(url);
            connEx.initCause(e);

            throw connEx;
        }

        return false;
    }

    private static void setProperty(Object viewController, String key, String value) throws Exception {
        Class<?> objClass = viewController.getClass();
        Method setter = objClass.getMethod("set" + key.substring(0, 1).toUpperCase() + key.substring(1), String.class);
        setter.invoke(viewController, value);
    }

    private static boolean canSendMail() {
        try {
            return MFMailComposeViewController.canSendMail();
        }
        catch (Throwable e) {
            // /Users/noisyfox/Documents/project/moe/moe/natj/natj/src/main/native/natj/ObjCRuntime.mm:1480 WARNING: Binding class refers to class MFMailComposeViewController, but it can not be found. Fallback to indirect super class.
            // https://github.com/multi-os-engine/multi-os-engine/issues/153
            // Make sure you have MessageUI.framework added or switch to MOE 1.9 as this is fixed there
            System.err.println("Make sure you have MessageUI.framework added to your xcode project! " + e);
            return false;
        }
    }

    private boolean containsQueryParameter(String urlString, String param) {
        Url url = new Url(urlString);
        return !"".equals(url.getQueryParameter(param));
    }

    public String getAppProperty(String key) {
        return (String)iOSUtil.MAIN_BUNDLE.objectForInfoDictionaryKey(key);
    }

    /**
     * @return 0 if the permission is denied; 1 if the permission is allowed; -1 if the status is unknown
     */
    public int checkPermission(String string) {
        return 0;
    }
}
