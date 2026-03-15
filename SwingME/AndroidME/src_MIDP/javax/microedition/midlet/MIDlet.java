package javax.microedition.midlet;

import java.io.File;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.microedition.io.ConnectionNotFoundException;
import javax.microedition.lcdui.Display;
import net.yura.android.AndroidMeActivity;
import net.yura.android.AndroidMeApp;
import net.yura.android.LoadingDialog;
import net.yura.android.WebViewActivity;
import net.yura.android.push.FCMServerUtilities;
import net.yura.android.push.PushRegistrar;
import net.yura.mobile.logging.Logger;
import net.yura.mobile.util.Url;
import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.MailTo;
import android.net.Uri;
import android.os.Build;
import android.telephony.CellLocation;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.telephony.gsm.GsmCellLocation;
import android.text.ClipboardManager;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

public abstract class MIDlet {

    public static final String PROTOCOL_HTTP = "http://";
    public static final String PROTOCOL_HTTPS = "https://";
    public static final String PROTOCOL_SMS = "sms:";
    public static final String PROTOCOL_PHONE = "tel:";
    public static final String PROTOCOL_EMAIL = "email:";

    public static final String PROTOCOL_NOTIFY = "notify:";

    public static final String PROTOCOL_NATIVE = "nativeNoResult:";
    public static final String PROTOCOL_NATIVE_FOR_RESULT = "native:";

    public static MIDlet DEFAULT_MIDLET;
    public static Properties DEFAULT_APPLICATION_PROPERTIES;

    private static String platformLastUrl;
    private static long platformLastTime;


    private Properties applicationProperties = DEFAULT_APPLICATION_PROPERTIES;

    protected MIDlet() {
        DEFAULT_MIDLET = this;
        PhoneListener.init();
    }

    protected abstract void startApp() throws MIDletStateChangeException;

    protected abstract void pauseApp();

    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;

    // To be overload by children
    public void onResult(int requestCode, int resultCode, Object result) {

    }

    /**
     * not part of J2ME, there is no J2ME way of doing this
     * This is a callback from calling MIDlet.platformRequest("notify://getToken")
     */
    public void pushNotificationsToken(String system, String token) { }
    public void openNotification(Map params) { }

    /**
     * kind of almost the same as pauseApp but is NOT called when the user quits the app themselves
     * TODO maybe could be removed one day and functionality merged with pauseApp
     * @see #pauseApp()
     */
    public void saveState() {

    }

    public final void notifyDestroyed() {
        AndroidMeActivity.DEFAULT_ACTIVITY.finish();

        new Thread() {
            public void run() {
                try {
                    // Allow time for threads to gracefully die...
                    sleep(2000);
                    System.exit(0);
                } catch (Throwable e) {
                    Logger.warn(null, e);
                }
            }
        }.start();
    }

    public final void doStartApp() throws MIDletStateChangeException {
        this.startApp();
    }

    public final void doPauseApp() {
        this.pauseApp();
    }

    public final void doDestroyApp(boolean unconditional) throws MIDletStateChangeException {
        this.destroyApp(unconditional);
    }

    /**
     * @return true if the MIDlet suite MUST first exit before the content can be fetched.
     */
    public boolean platformRequest(String url) throws ConnectionNotFoundException {

        try {
            final Uri content = Uri.parse(url);
            boolean isProtoNative = url.startsWith(PROTOCOL_NATIVE);
            boolean isProtoNativeForResult = url.startsWith(PROTOCOL_NATIVE_FOR_RESULT);
            Activity activity = AndroidMeActivity.DEFAULT_ACTIVITY;

            // we can NOT use real android Activity for this, as Android does not respect the order the activity is started
            // so if we call show and then hide in quick succession, then it may end up calling hide first
            if (url.startsWith("nativeNoResult://net.yura.android.LoadingDialog")) {
                String loadingMessage = content.getQueryParameter(LoadingDialog.PARAM_MESSAGE);
                boolean cancellable = Boolean.parseBoolean(content.getQueryParameter(LoadingDialog.PARAM_CANCELLABLE));
                String command = content.getQueryParameter(LoadingDialog.PARAM_COMMAND);
                if (command == null || "".equals(command) || "setup".equals(command)) {
                    LoadingDialog.setupAndShow(loadingMessage, cancellable);
                }
                else {
                    LoadingDialog.hide();
                }
            }
            else if (isProtoNative || isProtoNativeForResult) {

                if (isProtoNativeForResult) {
                    hideSoftKeyboard();
                }

                long now = System.currentTimeMillis();

                // HACK: Android: platformRequest() is normally called, when a
                // button is pressed. If the button is quickly pressed more than
                // once, it will launch the same activity more than once. To
                // minimize this, we don't launch the same url more than once
                // for a short period of time
                if (platformLastUrl == null || !platformLastUrl.equals(url) || (now - platformLastTime) > 1000) {
                    platformLastUrl = url;
                    platformLastTime = now;

                    if (activity == null) {
                        // TODO this can happen if the app is shutting down
                        throw new IllegalStateException("AndroidME default activity is null");
                    }

                    Class cls = Class.forName(content.getHost());
                    Intent i = new Intent(activity, cls);
                    i.setData(content);

                    if ("true".equalsIgnoreCase(content.getQueryParameter("isSingleton"))) {
                        i.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    }

                    String reqStr = content.getQueryParameter("requestCode");
                    int reqCode = reqStr == null ? 0 : Integer.parseInt(reqStr);

                    if (isProtoNative) {
                        activity.startActivity(i);
                    }
                    else {
                        activity.startActivityForResult(i, reqCode);
                    }
                }
            }
            else if (url.equals(PROTOCOL_NOTIFY + "//requestAuthorization")) {
                createNotificationChannelAndRequestPermissions();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY + "//getToken")) {
                FCMServerUtilities.setup();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY + "//setRegisteredOnServer/")) {
                String token = url.substring((PROTOCOL_NOTIFY + "//setRegisteredOnServer/").length());
                PushRegistrar.setRegisteredOnServer(("".equals(token) || "null".equals(token)) ? null : token);
            }
            else if (url.startsWith(PROTOCOL_NOTIFY)) {
                // there is a bug on android older versions so we use our Url to decode.
                Map<String, String> options = Url.toHashtable(content.getEncodedQuery());
                String title = options.remove("title");
                String num = options.remove("num");
                String message = options.remove("message");
                String icon = options.remove("icon");
                String onlyBackground = options.remove("onlyBackground");
                showNotification(title, num, message, icon, onlyBackground, options);
            }
            else if (url.equals("clipboard://get")) {

            	ClipboardManager clipboardManager = (ClipboardManager) AndroidMeApp.getIntance().getSystemService(Context.CLIPBOARD_SERVICE);
            	Object obj = clipboardManager.getText();
            	if (obj==null) {
            		System.clearProperty("clipboard.text");
            	}
            	else {
            		System.setProperty("clipboard.text", obj.toString()); // so far we only support Strings
            	}
            }
            else if (url.startsWith("clipboard://put/")) {
            	ClipboardManager clipboardManager = (ClipboardManager) AndroidMeApp.getIntance().getSystemService(Context.CLIPBOARD_SERVICE);

            	// this makes us link to SwingME where we do not really want to, as me4se would need to too
            	//net.yura.mobile.gui.Midlet midlet = net.yura.mobile.gui.Midlet.getMidlet();
            	//Object obj = midlet.retrievePlatformRequestParam(url);
            	//if (obj instanceof String) {
            	//	clipboardManager.setText( (String)obj );
            	//}

            	String text = url.substring( "clipboard://put/".length() );
            	if (!"".equals(text)) {
            		clipboardManager.setText( text );
            	}
            }
            else if (url.equals("wakelock://true")) {
            	((AndroidMeActivity)AndroidMeActivity.DEFAULT_ACTIVITY).setWakeLock(true);
            }
            else if (url.equals("wakelock://false")) {
            	((AndroidMeActivity)AndroidMeActivity.DEFAULT_ACTIVITY).setWakeLock(false);
            }
            else if (url.startsWith("file:///android_asset/")) {

                Intent i = new Intent(activity, WebViewActivity.class);
                //i.setClassName("com.android.browser", "com.android.browser.BrowserActivity"); // does not work
                i.setData(content);
                activity.startActivity(i);
            }
            else if (url.startsWith("mailto:") && containsQueryParameter(url, "attachment")) {

                // use swingme to correctly parse the query as android has bugs
                Map<String, String> query = Url.toHashtable(content.getEncodedQuery());
                // use android to correctly parse the recipient, as swingme does not support that
                MailTo mailto = MailTo.parse(url);

                Intent shareIntent = new Intent(Intent.ACTION_SEND); // (for one attachment) ACTION_SEND_MULTIPLE (for multiple attachments)

                if (mailto.getTo() != null) {
                    shareIntent.putExtra(Intent.EXTRA_EMAIL, mailto.getTo().split(","));
                }
                if (mailto.getCc() != null) {
                    shareIntent.putExtra(Intent.EXTRA_CC, mailto.getCc().split(","));
                }
                if (query.get("subject") != null) {
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, query.get("subject"));
                }
                if (query.get("body") != null) {
                    shareIntent.putExtra(Intent.EXTRA_TEXT, query.get("body"));
                }

                File attachment = new File(query.get("attachment"));
                File privateDir = activity.getFilesDir().getParentFile();

                final Uri attachmentUri;
                if (attachment.toString().startsWith(privateDir.toString())) {
                    String authority = query.get("authority");
                    if (authority == null) {
                        throw new IllegalArgumentException("need to give 'authority' for FileProvider for sending private files");
                    }
                    Class<?> fileProvider = Class.forName("androidx.core.content.FileProvider");
                    java.lang.reflect.Method getUriForFile = fileProvider.getMethod("getUriForFile", new Class[] {Context.class, String.class, File.class});
                    attachmentUri = (Uri) getUriForFile.invoke(null, new Object[] {activity, authority, attachment});
                }
                else {
                    attachmentUri = Uri.fromFile(attachment);
                }

                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_STREAM, attachmentUri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                activity.startActivity(Intent.createChooser(shareIntent, "Choose an app"));
            }
            else if (url.startsWith("toast://show")) {
                // there is a bug on android older versions so we use our Url to decode.
                Url myurl = new Url( url );
                showToast(myurl.getQueryParameter("message"),"SHORT".equals(myurl.getQueryParameter("duration"))?Toast.LENGTH_SHORT:Toast.LENGTH_LONG);
            }
            else if (url.startsWith("geo:")) {
            	// eg (with the brackets and everything else past the = URL encoded): geo://lat,long?q=lat,long(description)
            	Intent intent = new Intent(Intent.ACTION_VIEW, content);
            	intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            	try {
            		AndroidMeActivity.DEFAULT_ACTIVITY.startActivity(intent);
            	}
            	catch (ActivityNotFoundException anf) {
            		// there's nothing on the phone that knows how to process a geo: URI.
            		url = "http://maps.google.com/" + url.substring(url.indexOf("?q="));
            		Intent browserIntent = new Intent(Intent.ACTION_VIEW, content);
            		browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
               		AndroidMeActivity.DEFAULT_ACTIVITY.startActivity(browserIntent);
            	}

            }
            else if (url.startsWith("grasshopper")) {
                // i think this was used by the booking system J2ME app
                try {
                    String params = url.substring(url.indexOf('?')+1);
                    String[] s1 = params.split("\\&");
                    String appName="Unknown android app",appVersion="Unknown version",locale="";
                    for (int c=0;c<s1.length;c++) {
                        String[] s2 = s1[c].split("\\=");
                        if ("name".equals(s2[0])) {
                            appName = s2[1];
                        }
                        else if ("version".equals(s2[0])) {
                            appVersion = s2[1];
                        }
                        else if ("locale".equals(s2[0])) {
                            locale = s2[1];
                        }
                        else {
                            System.out.println("unknown grasshopper param: "+s1[c]);
                        }
                    }
                    try {
                        Class<?> simpleBug = Class.forName("net.yura.grasshopper.SimpleBug");
                        java.lang.reflect.Method initLogFile = simpleBug.getMethod("initLogFile", new Class[] {String.class,String.class,String.class});
                        initLogFile.invoke( null, new Object[] {appName, appVersion, locale} );
                        System.out.println("Grasshopper loaded");
                    }
                    catch(Throwable th) {
                        System.out.println("Grasshopper not loaded");
                    }
                }
                catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            else {
                String action = url.startsWith(PROTOCOL_PHONE) ? Intent.ACTION_DIAL : (url.startsWith("mailto:") ? Intent.ACTION_SENDTO : Intent.ACTION_DEFAULT);
                Intent intent = new Intent(action, content);
                try {
                    activity.startActivity(intent);
                }
                catch (Exception ex) {
                    // sometimes normal URLs just dont open on android for android crazy reasons
                    if (url.startsWith(PROTOCOL_HTTP) || url.startsWith(PROTOCOL_HTTPS)) {
                        backupOpenURL(activity, content);
                    }
                    else {
                        throw ex;
                    }
                }
            }
        }
        catch (Throwable e) {
            //#debug debug
            Logger.info("error handling " + url, e);

            ConnectionNotFoundException connEx = new ConnectionNotFoundException(url);
            connEx.initCause(e);

            throw connEx;
        }

        return false;
    }

    private static void backupOpenURL(Context mContext, Uri uri) {
        // This is also how the Android framework itself detects browsers.
        // https://cs.android.com/android/platform/superproject/+/master:packages/modules/Permission/PermissionController/src/com/android/permissioncontroller/role/model/BrowserRoleBehavior.java;l=47-50?q=BrowserRoleBehavior&ss=android%2Fplatform%2Fsuperproject
        Intent browserIntent = new Intent()
                .setAction(Intent.ACTION_VIEW)
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .setData(Uri.fromParts("http", "", null));

        List<ResolveInfo> possibleBrowsers = mContext.getPackageManager().queryIntentActivities(browserIntent, PackageManager.MATCH_DEFAULT_ONLY);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M && possibleBrowsers.isEmpty()) {
            possibleBrowsers = mContext.getPackageManager().queryIntentActivities(browserIntent, PackageManager.MATCH_ALL);
        }

        Intent openUrlIntent = new Intent(Intent.ACTION_VIEW, uri);
        if (!possibleBrowsers.isEmpty()) {
            openUrlIntent.setPackage(possibleBrowsers.get(0).activityInfo.packageName);
        }
        mContext.startActivity(openUrlIntent);
    }

    private boolean containsQueryParameter(String urlString, String param) {
        Url url = new Url(urlString);
        return !"".equals(url.getQueryParameter(param));
    }

    public String getAppProperty(String key) {
        return this.applicationProperties.getProperty(key);
    }

    public int checkPermission(String string) {
        return 0;
    }

    /**
     * @see NotificationChannel#DEFAULT_CHANNEL_ID
     */
    public static final String CHANNEL_ID = "default-notification-channel";

    /**
     * This triggers a popup that asks the user if they want to enable notifications
     */
    private void createNotificationChannelAndRequestPermissions() {
        try {
            // Create the NotificationChannel, but only on API 26+ because
            // the NotificationChannel class is new and not in the support library
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                CharSequence name = "Notification Channel";
                String description = "Default Notification Channel";
                int importance = NotificationManager.IMPORTANCE_DEFAULT;
                NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
                channel.setDescription(description);
                // Register the channel with the system; you can't change the importance
                // or other notification behaviors after this
                NotificationManager notificationManager = AndroidMeApp.getContext().getSystemService(NotificationManager.class);
                notificationManager.createNotificationChannel(channel);
            }
        }
        catch (Throwable th) {
            Logger.warn("failed to create NotificationChannel: " + CHANNEL_ID, th);
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                NotificationManager notificationManager = AndroidMeApp.getContext().getSystemService(NotificationManager.class);
                if (!notificationManager.areNotificationsEnabled()) {
                    AndroidMeActivity.DEFAULT_ACTIVITY.requestPermissions(
                            new String[] { Manifest.permission.POST_NOTIFICATIONS },
                            123 // random number, as we dont care about result
                    );
                }
            }
        }
        catch (Throwable th) {
            Logger.warn("failed to enable Notifications: " + CHANNEL_ID, th);
        }
    }

    private void showNotification(String title,String num,String message,String icon,String onlyBackground, Map<String, ? extends Object> options) {
        if (    onlyBackground==null ||
                !onlyBackground.equals("true") ||
                AndroidMeActivity.DEFAULT_ACTIVITY==null ||
                !((AndroidMeActivity)AndroidMeActivity.DEFAULT_ACTIVITY).isForeground() ) {

            Context ctx = AndroidMeApp.getContext();
            // 0 is not a valid resource ID, getIdentifier will return 0 if it can not find the icon
            int iconId = icon == null ? 0 : ctx.getResources().getIdentifier(icon, "drawable", ctx.getPackageName());

            int number = -1;
            try {
                number = Integer.parseInt(num);
            }
            catch (Throwable e) { } // Ignore wrong or missing message number

            showNotification(title, message, iconId, number, options);
        }
    }

    public static void showNotification(String title, String message, int icon, int number, Map<String, ? extends Object> extras) {
        System.out.println(">>>> showNotification:" +
                " title = " + title +
                " message = " + message +
                " icon = " + icon +
                " number = " + number +
                " extras = " + extras);

        Context context = AndroidMeApp.getContext();

        // 0 is not a valid resource ID, android REQUIRES an icon for Notifications, 0 is NOT valid
        if (icon == 0) {
            Logger.info("WARNING! NO valid icon provided, defaulting to app icon for Notification!");
            // if no icon is provided, then we default to the app icon
            icon = context.getApplicationInfo().icon;
        }

        Intent notifyIntent = new Intent(context, AndroidMeApp.getMainActivityClass());
        // set intent so it does not start a new activity
        notifyIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        String packageName = AndroidMeApp.getContext().getPackageName();
        for (Map.Entry<String, ? extends Object> entry : extras.entrySet()) {
            String key = entry.getKey();

            if (key.startsWith(packageName)) {
                throw new IllegalArgumentException("packageName is added by this method, do not put packageName at start of key: " + key);
            }

            // stupid android crap because it can't handle any string as a key for an extra
            String androidExtraName = packageName + "." + key;

            Object value = entry.getValue();
            if (value instanceof String) {
                notifyIntent.putExtra(androidExtraName, (String)value);
            }
            else if (value instanceof Integer) {
                notifyIntent.putExtra(androidExtraName, (int) (Integer) value);
            }
            else if (value instanceof Double) {
                notifyIntent.putExtra(androidExtraName, (double) (Double) value);
            }
            else if (value instanceof Long) {
                notifyIntent.putExtra(androidExtraName, (long) (Long) value);
            }
            else if (value instanceof Float) {
                notifyIntent.putExtra(androidExtraName, (float) (Float) value);
            }
            else {
                Logger.warn("unsupported type "+value.getClass()+" "+key+" "+value);
            }
        }

        PendingIntent intent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            intent = PendingIntent.getActivity(context, 0, notifyIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }
        else {
            intent = PendingIntent.getActivity(context, 0, notifyIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        }

        Notification notification;
        // Use new API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder = new Notification.Builder(context, CHANNEL_ID);
            }
            else {
                builder = new Notification.Builder(context);
            }

            builder.setContentIntent(intent)
                    .setSmallIcon(icon)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setAutoCancel(true)
                    .setWhen(System.currentTimeMillis());

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                builder.setShowWhen(true);
            }

            if (number > 0) {
                builder.setNumber(number);
            }

            notification = builder.build();
        }
        else {

            notification = new Notification(icon, message, System.currentTimeMillis());
            notification.iconLevel = 3;
            //notification.vibrate = new long[] {100,100,200,300};
            notification.defaults = Notification.DEFAULT_ALL;
            notification.ledOnMS = 100;
            notification.ledOffMS = 100;
            notification.flags |= Notification.FLAG_AUTO_CANCEL;
            if (number > 0) {
                notification.number = number;
            }

            try {
                Method deprecatedMethod = notification.getClass().getMethod("setLatestEventInfo", Context.class, CharSequence.class, CharSequence.class, PendingIntent.class);
                deprecatedMethod.invoke(notification, context, title, message, intent);
            } catch (Exception e) {
                Logger.warn("setLatestEventInfo error", e);
            }
        }

        NotificationManager notifManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notifManager.notify(0, notification);
    }

    public static void showToast(final String message, final int duration) {
        final Activity activity = AndroidMeActivity.DEFAULT_ACTIVITY;
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(activity, message, duration).show();
            }
        });
    }

    private static class PhoneListener extends PhoneStateListener {

        private static PhoneListener instance;
        static void init() {
            if (instance == null) {
                try {
                    instance = new PhoneListener();

                    // Register our Telephony Listener, so we can have Cell ID's updates
                    TelephonyManager tm = instance.getTelephonyManager();
                    try {
                        tm.listen(instance, PhoneListener.LISTEN_CELL_LOCATION);
                    }
                    catch (SecurityException sex) { }

                    tm.listen(instance, PhoneListener.LISTEN_SIGNAL_STRENGTH);

                    // Request Cell Location
                    CellLocation.requestLocationUpdate();
                }
                catch (Throwable e) {
                    Logger.warn(null, e);
                }
            }
        }

        private TelephonyManager getTelephonyManager() {
            return (TelephonyManager) AndroidMeApp.getContext().getSystemService(Context.TELEPHONY_SERVICE);
        }


        private static void setProperty(String prop, String value) {
            if (value == null) {
                System.out.println("CellLocation: " + prop + " not found...");
                value = "";
            }

            System.setProperty(prop, value);
        }

        @Override
        public void onCellLocationChanged(CellLocation location) {
            super.onCellLocationChanged(location);

            try {

            	if (location instanceof GsmCellLocation) {
            		GsmCellLocation gsmLocation = (GsmCellLocation) location;
	                setProperty("CellID", "" + gsmLocation.getCid());
	                setProperty("LAC", "" + gsmLocation.getLac());
            	}
            	else {
            		System.out.println("[MIDlet] unknown location object "+location);
            	}

                TelephonyManager tm = getTelephonyManager();
                setProperty("CMCC", tm.getNetworkCountryIso());
                setProperty("MCC", tm.getSimCountryIso());
                if (AndroidMeActivity.DEFAULT_ACTIVITY.checkCallingOrSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
                    setProperty("IMSI", tm.getSubscriberId());
                }

                // Network Operator = MMC + MNC
                String op = tm.getNetworkOperator();
                if (op != null && op.length() > 4) {
                    setProperty("MMC", op.substring(0, 3));
                    setProperty("MNC", op.substring(3));
                }
            }
            catch (Throwable e) {
                Logger.warn("error in cell changed " + location, e);
            }
        }

       @Override
       public void onSignalStrengthChanged(int asu) {
           super.onSignalStrengthChanged(asu);

           System.setProperty("NETWORKSIGNAL", "" + asu);
       }
    }

    private void hideSoftKeyboard() {
        try {
            View view = Display.getDisplay(this).getCurrent().getView();
            Context ctx = view.getContext();
            InputMethodManager im = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            im.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        catch (Throwable e) {
            //#debug info
            Logger.warn(null, e);
        }
    }
}
