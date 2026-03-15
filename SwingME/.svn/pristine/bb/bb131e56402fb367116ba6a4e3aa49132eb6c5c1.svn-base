package net.yura.android;

import net.yura.mobile.logging.Logger;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.view.WindowManager;

/**
 * really simple util to show and hide a loading screen
 */
public class LoadingDialog implements Runnable {

    public static final String PARAM_MESSAGE = "message";
    public static final String PARAM_CANCELLABLE = "cancellable";
    public static final String PARAM_COMMAND = "command";

    private static ProgressDialog dialog;

    private String action;
    private String loadingMessage;
    private boolean cancellable;

    private LoadingDialog() {
    }

    public static void setupAndShow(String loadingMessage, boolean cancellable) {
        LoadingDialog setupTask = new LoadingDialog();
        setupTask.loadingMessage = loadingMessage;
        setupTask.cancellable = cancellable;
        setupTask.runAction("setup", 0);
    }

    public static void hide() {
        new LoadingDialog().runAction("hide", 0);
    }

//    public void show(String loadingMessage) {
//        this.loadingMessage = loadingMessage;
//        runAction("setup", 0);
//    }

//    public void hide() {
//        runAction("hide", 250);
//    }

    public void run() {
        // NOTE: Because this runs with a delay, by the time we run, it is
        // possible that we no longer have a valid activity. If this happens,
        // we may get a "BadTokenException: Unable to add window"
        // see http://code.google.com/p/android/issues/detail?id=3953
        // We just ignore this, by wrapping on a try/catch

        try {
            if ("setup".equals(action)) {
                if (AndroidMeActivity.DEFAULT_ACTIVITY == null) return;

                setWindowTouchable(false);
                
                if (dialog == null) {
                    dialog = new ProgressDialog(AndroidMeActivity.DEFAULT_ACTIVITY);
                    dialog.setIndeterminate(true);
                    dialog.setOnDismissListener(new ProgressDialog.OnDismissListener() {
			@Override
			public void onDismiss(DialogInterface di) {
			    setWindowTouchable(true);
			}
                    });
                }

                dialog.setCancelable(cancellable);
                dialog.setMessage(loadingMessage);
                
                runAction("show", 250);
            }
            else if ("show".equals(action)) {
                if (dialog!=null) {
                    // TODO this can cause out of memory errors
                    dialog.show();
                }
            }
            else {
                if (dialog != null) {
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    else {
                        setWindowTouchable(true);
                    }
                    dialog = null;
                }
                else {
                    System.out.println("WARN!! [LoadingDialog] action called, but no dialog to do anything with!! " + action);
                }
            }
        }
        catch (Throwable e) {
            //#debug debug
            Logger.warn("error with " + loadingMessage, e);
        }
    }

    private void runAction(String action, int delay) {
        this.action = action;
        AndroidMeApp.getIntance().invokeLater(this, delay);
    }

    private static void setWindowTouchable(boolean touchable) {
        try {
            int mask = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            int flag = touchable ? 0 : mask;
            Activity activity = AndroidMeActivity.DEFAULT_ACTIVITY;
            // while loading was happening the user may have switched app and the activity killed
            if (activity != null) {
                activity.getWindow().setFlags(flag, mask);
            }
        } catch (Throwable e) {
           //#debug debug
            Logger.warn("cant set " + touchable, e);
        }
    }
}
