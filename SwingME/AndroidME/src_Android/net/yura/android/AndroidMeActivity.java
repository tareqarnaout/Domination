package net.yura.android;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.midlet.MIDlet;
import net.yura.mobile.logging.Logger;
import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import javax.microedition.media.player.AudioPlayer;

public class AndroidMeActivity extends Activity implements OnItemClickListener {

    private View defaultView;
    private View waitingView;
    private long backgroundTime;

    public static Activity DEFAULT_ACTIVITY;

    // this needs to be static as AndroidMeActivity can close and a new instance can start and we still want to have a WakeLock
    private static PowerManager.WakeLock wl;

    /**
     * @see net.yura.ios.iOSNotifications#checkNotificationAuthorization()
     */
    public void updateNotificationState() {
        try {
            String NOTIFICATION_AUTHORIZATION_STATUS = "notificationSetting";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !getSystemService(NotificationManager.class).areNotificationsEnabled()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                    System.setProperty(NOTIFICATION_AUTHORIZATION_STATUS, "ask");
                }
                else {
                    System.setProperty(NOTIFICATION_AUTHORIZATION_STATUS, "off");
                }
            }
            else {
                System.setProperty(NOTIFICATION_AUTHORIZATION_STATUS, "on");
            }
        }
        catch (Throwable th) {
            Logger.warn("updateNotificationState error", th);
        }
    }

    @Override
    final protected void onCreate(Bundle icicle) {
        super.onCreate(icicle);

        // can ONLY be done here as shouldShowRequestPermissionRationale ONLY exists in the public API on Activity
        updateNotificationState();

        Logger.info("[AndroidMeActivity] onCreate " + (DEFAULT_ACTIVITY != null ? "(already running -> finish())" : "(starting -> onSingleCreate())"));

        if (DEFAULT_ACTIVITY != null) {
            // This can only run as single instance!!
            // Forward the intent that started us, and then die.
            ((AndroidMeActivity)DEFAULT_ACTIVITY).onNewIntent(getIntent());
            super.finish();
            return;
        }

        DEFAULT_ACTIVITY = this;

        onSingleCreate();
    }

    protected void onSingleCreate() {
        showWaitingView();

        List<String[]> jadMidlets = AndroidMeApp.getJadMidlets();

        if (jadMidlets.size() == 1) {
            startMIDlet();
        }
        else if (jadMidlets.size() > 1) {
            ListView listView = new ListView(AndroidMeActivity.this);
            listView.setOnItemClickListener(AndroidMeActivity.this);

            String[] listValues = new String[jadMidlets.size()];
            for (int i = 0; i < jadMidlets.size(); i++) {
                listValues[i] = jadMidlets.get(i)[0];
            }

            listView.setAdapter(new ArrayAdapter<String>(AndroidMeActivity.this, android.R.layout.simple_list_item_1, listValues));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
                listView.setFitsSystemWindows(true);
            }
            showContentView(listView);
        }
        else {
            throw new RuntimeException("No jad file found! please provide a jad file with a Midlet in the android assets folder");
        }

//        PrintStream log = new PrintStream(new LogOutputStream("AndroidMe"));
//        System.setErr(log);
//        System.setOut(log);

        // this section is ALSO needed to allow edge-to-edge drawing on android API-35+
        // make the navigation bar BLACK (the default seems to be white on some phones, e.g Samsung Galaxy S9)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // it seems this flag is ALSO needed for when we swap from normal to fullscreen mode
            // otherwise the very first time we go into fullscreen we will get a black bar at the bottom
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setNavigationBarColor(Color.BLACK);
        }

        handleIntent(getIntent());
    }

    public void startMIDlet() {
        try {
            MIDlet midlet = AndroidMeApp.getMIDlet();
            Display display = Display.getDisplay(midlet);
            if (display.hiddenDisplay != null) {
                display.setCurrent(display.hiddenDisplay);
            }
            midlet.doStartApp();
        }
        catch (Exception ex) {
            throw new RuntimeException("unable to start MIDlet", ex);
        }
    }

    private void handleIntent(Intent intent) {
        String packageName = AndroidMeApp.getContext().getPackageName();
        Bundle extras = intent.getExtras();
        MIDlet app = AndroidMeApp.getMIDlet();

        if (extras != null && app != null) {

            Set<String> keys = extras.keySet();
            Map<String, Object> params = new HashMap();

            String extraKeyStart = packageName + ".";
            for (String key : keys) {
                if (key.startsWith(extraKeyStart)) {
                    Object value = extras.get(key);
                    params.put(key.substring(extraKeyStart.length()), value);
                }
            }

            if (!params.isEmpty()) {
                // use cross-platform method for opening a notification
                app.openNotification(params);

                // as we have handled this open game request, clear it
                for (String key : params.keySet()) {
                    intent.removeExtra(extraKeyStart + key);
                }
            }
        }
    }

    /**
     * This is called if we are already open, but user has clicked on a game notification
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private boolean foreground;

    public boolean isForeground() {
        return foreground;
    }

    public void setWakeLock(final boolean wakelock) {
    	// we want to run this on the main thread to make it safe to call from any thread
    	AndroidMeApp.getIntance().invokeLater(new Runnable() {
    	    @Override
    	    public void run() {
                try {
                    if (wl != null) {
                        if (foreground) wl.release();
                        wl = null;
                    }
                    if (wakelock) {
                        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                        wl = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "DoNotDimScreen");
                        if (foreground) wl.acquire();
                    }
                }
                catch (Exception e) {
                    Logger.warn("error with setWakeLock", e);
                }
    	    }
	});
    }

    public long getInBackgroundTime() {
        return (backgroundTime <= 0) ? 0 : (System.currentTimeMillis() - backgroundTime);
    }

    private void showContentView(final View view) {
    	runOnUiThread(new Runnable() {
            public void run() {
                if (defaultView != view) {
                    setContentView(view);
                }
            }
        });
        this.defaultView = view;
    }

    private long start = System.currentTimeMillis();
    @Override
    public void setContentView(View view) {

    	//#debug debug
    	Logger.debug("[AndroidMeActivity] setContentView view: "+AndroidRemoteTest.toString(view) +" "+ (System.currentTimeMillis() - start) );

    	super.setContentView(view);

        //#debug debug
    	Logger.debug("[AndroidMeActivity] setContentView Decor: "+AndroidRemoteTest.toString( getWindow().getDecorView() ) );
    }

    private void showWaitingView() {
        if (waitingView == null) {
            TextView textView = new TextView(this);
            textView.setLayoutParams(new LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.FILL_PARENT));
            textView.setDrawingCacheBackgroundColor(0xFF000000);
            textView.setBackgroundColor(0xFF000000);
            textView.setText("SwingME loading...");

            waitingView = textView;
        }

        showContentView(waitingView);
    }

    private void waitForDefaultView() {
        while (defaultView.getWidth() == 0) {
            try {
                System.out.println("Waiting for view...");
                Thread.sleep(100);
            } catch (Exception ex) {
                Logger.warn(null, ex);
            }
        }
    }

    private void startMIDlet(final String midletClassName) {
        showWaitingView();

        new Thread() {
            public void run() {
                try {
                    waitForDefaultView();

                    // Needs to run on the UI thread, otherwise some of the API's will not start
                    AndroidMeApp.getIntance().invokeLater(new Runnable() {
                        public void run() {
                            AndroidMeApp.createMIDlet(midletClassName);
                            startMIDlet();
                        }
                    });

                } catch (Throwable ex) {
                    Logger.warn("error starting " + midletClassName, ex);
                }
            }
        }.start();
    }

//    private void closeMIDlet() {
//        try {
//            if (midlet != null) {
//                midlet.doDestroyApp(true);
//            }
//        }
//        catch (Throwable ex) {
//        }
//
//        midlet = null;
//    }
//
//    //Override
//    public void finish() {
//        // Ignore multiple calls to finish()
//        if (!closed) {
//            closed = true;
//            closeMIDlet();
//            super.finish();
//        }
//    }

    //Override
    protected void onStart() {
        super.onStart();
        backgroundTime = 0L;

        hardKeyboardHidden = getResources().getConfiguration().hardKeyboardHidden;

    }

    @Override
    protected void onResume() {
        super.onResume();

        // Eliminates colour banding
        Window window = getWindow();

        if (Build.VERSION.SDK_INT > 4) {
            window.setFormat(PixelFormat.RGBX_8888);
        }
        else {
            // on the 1.6 emulator if you use RGBX_8888 it gives a white blank screen when starting the app
            window.setFormat(PixelFormat.RGBA_8888);
        }

        Logger.info("[AndroidMeActivity] onResume");
        foreground = true;

        if (wl!=null) {
            wl.acquire();
        }

        AudioPlayer.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();

        Logger.info("[AndroidMeActivity] onPause (isFinishing=" + isFinishing()+")");
        foreground = false;

        AudioPlayer.onPause();

        if (wl!=null) {
            try {
                wl.release();
            }
            catch (Exception ex) {
                Logger.warn("exception in WakeLock release", ex);
            }
        }

        MIDlet midlet = AndroidMeApp.getMIDlet();
        if (midlet != null) {
            try {
                midlet.doPauseApp();
            }
            catch (Exception ex) {
                Logger.warn("exception in pauseApp", ex);
            }
        }
    }

    //Override
    protected void onStop() {
        super.onStop();
        backgroundTime = System.currentTimeMillis();
    }

    //Override
    protected void onDestroy() {
        super.onDestroy();

        Logger.info("[AndroidMeActivity] onDestroy (isFinishing=" + isFinishing()+")");

        if (DEFAULT_ACTIVITY == this) {
//            closeMIDlet();

            MIDlet midlet = AndroidMeApp.getMIDlet();
            if (midlet!=null) {
                Display.getDisplay( midlet ).killUI();
            }

            DEFAULT_ACTIVITY = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MIDlet midlet = AndroidMeApp.getMIDlet();
        if (midlet!=null) {
            Displayable current = Display.getDisplay( midlet ).getCurrent();
            if (current != null) {
                return ((Canvas)current).onCreateOptionsMenu(menu);
            }
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MIDlet midlet = AndroidMeApp.getMIDlet();
        if (midlet!=null) {
            Displayable current = Display.getDisplay( midlet ).getCurrent();
            if (current != null) {
                return ((Canvas)current).onPrepareOptionsMenu(menu);
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        MIDlet midlet = AndroidMeApp.getMIDlet();
        if (midlet!=null) {
            Displayable current = Display.getDisplay( midlet ).getCurrent();
            if (current != null) {
                return ((Canvas)current).onOptionsItemSelected(item);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    public int getScreenHeight() {
        return this.defaultView.getHeight();
    }

    public int getScreenWidth() {
        return this.defaultView.getWidth();
    }

    //Override
    public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
        if (position >= 0) {
            List<String[]> jadMidlets = AndroidMeApp.getJadMidlets();
            String midletClassName = jadMidlets.get(position)[2];

            startMIDlet(midletClassName);
        }
    }

    //Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        try {
            super.onActivityResult(requestCode, resultCode, data);
            Object result = null;
            if(data != null && data.getExtras() != null) {
                result = data.getExtras().get("data");
            }

            MIDlet midlet = AndroidMeApp.getMIDlet();
            midlet.onResult(requestCode, resultCode, result);
        } catch (Throwable e) {
            //#debug info
            Logger.warn("error handling " + requestCode + " " + resultCode + " " + data, e);
        }
    }

    // Added in API level 23
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        try {
            boolean granted = (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
            Logger.info("onRequestPermissionsResult " + requestCode + " " + Arrays.asList(permissions) + " " + granted);
            // not really much we can do here, so we dont really care
            // in android docs it says:
            // Explain to the user that the feature is unavailable because the feature requires a permission that the user has denied.
        }
        catch (Throwable th) {
            Logger.warn("onRequestPermissionsResult error", th);
        }
    }

    private int hardKeyboardHidden;

    /**
     * @see javax.microedition.lcdui.Canvas.CanvasView#onCreateInputConnection(android.view.inputmethod.EditorInfo)
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        try {
	        // Checks the orientation of the screen
	        //if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
	        //}
	        //else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT){
	        //}

	        // Checks whether a hardware keyboard is available
	        // this is part of the HTC Hack

	        if ("HTC".equals(Build.MANUFACTURER)) {
		        if ( hardKeyboardHidden != newConfig.hardKeyboardHidden ) {
		        	hardKeyboardHidden = newConfig.hardKeyboardHidden;
		        	((Canvas)Display.getDisplay(AndroidMeApp.getMIDlet()).getCurrent()).restartInput();
		        }
	        }
        }
        catch(Throwable th) {
        	//#debug debug
        	Logger.warn("error with config change " + newConfig, th);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        MIDlet myMain = AndroidMeApp.getMIDlet();
        if (myMain != null) {
            try {
                myMain.saveState();
            }
            catch (Exception ex) {
                Logger.warn("save state error", ex);
            }
        }
    }
}
