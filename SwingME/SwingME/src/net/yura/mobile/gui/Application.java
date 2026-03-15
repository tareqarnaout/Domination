/*
 *  This file is part of 'yura.net Swing ME'.
 *
 *  'yura.net Swing ME' is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  'yura.net Swing ME' is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with 'yura.net Swing ME'. If not, see <http://www.gnu.org/licenses/>.
 */
package net.yura.mobile.gui;

import java.io.InputStream;
import java.util.Hashtable;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Image;
import javax.microedition.midlet.MIDlet;
import javax.microedition.midlet.MIDletStateChangeException;
import net.yura.mobile.logging.DesktopLogger;
import net.yura.mobile.logging.Logger;
import net.yura.mobile.util.QueueProcessorThread;
import net.yura.mobile.util.Url;

/**
 * @author Yura Mamyrin
 * @see org.jdesktop.application.Application
 */
public abstract class Application extends MIDlet {

    public static final int PLATFORM_NOT_DEFINED = 0;
    public static final int PLATFORM_NOKIA_S40 = 1;
    public static final int PLATFORM_NOKIA_S60 = 2;
    public static final int PLATFORM_SONY_ERICSSON = 3;
    public static final int PLATFORM_SAMSUNG = 4;
    public static final int PLATFORM_MOTOROLA = 5;
    public static final int PLATFORM_SIEMENS = 6;
    public static final int PLATFORM_LG = 7;
    public static final int PLATFORM_ME4SE = 8;
    public static final int PLATFORM_WTK = 9;
    public static final int PLATFORM_ANDROID = 10;
    public static final int PLATFORM_BLACKBERRY = 11;
    public static final int PLATFORM_IOS = 12;

    private static int platform = detectPlatform();

    //#mdebug info
    static {
        // on me4se we do not care about the popup as we have the console anyway
        if (getPlatform() != PLATFORM_ME4SE) {
            Logger.setLogger( new DesktopLogger(Logger.WARN) );
        }
    }
    //#enddebug

    private DesktopPane rootpane;
    private Hashtable platformReqParams;

    public Application() {

            // Changing thread priority should only be done in platforms
            // were actually improve performance.
            QueueProcessorThread.CHANGE_PRIORITY =
                    Application.getPlatform() != Application.PLATFORM_IOS &&
                    Application.getPlatform() != Application.PLATFORM_ME4SE &&
                    Application.getPlatform() != Application.PLATFORM_ANDROID &&
                    Application.getPlatform() != Application.PLATFORM_BLACKBERRY;

            rootpane = makeNewRootPane();

            // now we set this as the main display
            Display.getDisplay(this).setCurrent(rootpane);

            // this repaint will mean the paint will be called
            // this will then kick of the run method of this class
            // and that will in tern call initialise of the midlet
            rootpane.repaint();
    }

    /**
     * @see org.jdesktop.application.Application#getInstance()
     */
    public static Application getInstance() {
        DesktopPane dp = DesktopPane.getDesktopPane();
        // dp can be null if the app is in the process of shutting down.
        return dp == null ? null : dp.application;
    }

    /**
     * This method should only be used to config the splash screen
     * nothing else can be set up here as things like getHeight wont work
     *
     * Responsible for initializations that must occur before the GUI is constructed by {@link #initialize(DesktopPane)}.
     *
     * @see org.jdesktop.application.Application#initialize(java.lang.String[])
     *
     * @return THIS METHOD WILL MAKE A NEW ROOTPANE
     */
    protected DesktopPane makeNewRootPane() {
        return new DesktopPane(this, 0xFF000000, null);
    }

    /**
     * this will set up everything needed to start the app like the size and stuff
     *
     * Responsible for starting the application; for creating and showing the initial GUI.
     *
     * @see org.jdesktop.application.Application#startup()
     */
    protected abstract void initialize(DesktopPane rootpane);

    /**
     * On android this method is NEVER called by the system, only for user initiated exit {@link Application#exit()}
     *
     * @param unconditional - If true when this method is called, the MIDlet must cleanup and release all resources. If false the MIDlet may throw
     * @see org.jdesktop.application.Application#exit(java.util.EventObject)
     * @see org.jdesktop.application.Application#shutdown()
     */
    protected void destroyApp(boolean unconditional) throws MIDletStateChangeException {
            //Logger.info("[Application] EXIT! destroyApp("+unconditional+") SHUTTING DOWN! setting application/desktopPane to null");

            rootpane.kill();
    }

    /**
     * Gracefully shutdown the application, calls destroyApp(true)
     *
     * @see java.lang.System#exit(int) System.exit
     * @see org.jdesktop.application.Application#exit()
     */
    public static void exit() {
        try {
            Application application = getInstance();
            application.destroyApp(false);
            application.notifyDestroyed();
        }
        catch (Exception ex) {
            // as you called this yourself, you should not be throwing here
            Logger.warn(null, ex);
            throw new RuntimeException();
        }
    }

    /**
     * frame.setState(Frame.ICONIFIED);
     * frame.setExtendedState(JFrame.ICONIFIED);
     * @see java.awt.Frame#ICONIFIED
     */
    public static void hide() {
        Display.getDisplay(getInstance()).setCurrent(null);
    }

    /**
     * called when app is paused
     */
    protected void pauseApp() {
            //Logger.debug("pauseApp");
    }

    /**
     * called when comes out of pause
     */
    protected void startApp() {
            //Logger.debug("startApp");
    }

    public static void call(String number) {
        try {
            // TODO remove spaces from number
            getInstance().platformRequest("tel:" + number);
        }
        catch (Exception e) {
            //#debug warn
            Logger.warn("can not call: " + number, e);
        }
    }

    /**
     * WARNING! This method will log a warning if it fails as well as return false
     * @return true for success
     */
    public static boolean openURL(String url) {
        try {
            Application application = getInstance();
            // midlet is null if the app is shutting down
            if (application != null) {
                application.platformRequest(url);
                return true;
            }
        }
        catch (Exception e) {
            //#debug warn
            Logger.warn("can not open url: " + url, e);
        }
        return false;
    }

    public static void vibration(int duration) {
        try {
            Display.getDisplay(getInstance()).vibrate(duration);
        }
        catch (Exception e) {
            //#debug warn
            Logger.warn("can not vibration", e);
        }
    }

    /**
     * @see org.jdesktop.application.Application#isMacOSX()
     */
    public static int getPlatform() {
        return platform;
    }

    private static int detectPlatform() {

        // detecting BLACKBERRY
        if (hasClass("net.rim.device.api.ui.UiApplication")) {
            return PLATFORM_BLACKBERRY;
        }

        // detecting ME4SE
        if (hasClass("org.me4se.MIDletRunner")) {
            return PLATFORM_ME4SE;
        }

        // detect ios before android as it has a few android classes in it
        if (hasClass("apple.uikit.UIView")) {
            return PLATFORM_IOS;
        }

        // detecting Android BEFORE Nokia platform as Nokia X is both android+nokia
        if (hasClass("android.app.Activity")) { // or android.content.Context ?
            return PLATFORM_ANDROID;
        }

        String currentPlatform = System.getProperty("microedition.platform");
        if (currentPlatform == null) {
            currentPlatform = ""; // Avoid null pointer exceptions
        }

        // detecting NOKIA
        if (currentPlatform.indexOf("Nokia") >= 0) {
            // detecting S40 vs S60
            if (hasClass("com.nokia.mid.impl.isa.ui.gdi.Pixmap")) {
                return PLATFORM_NOKIA_S40;
            }
            return PLATFORM_NOKIA_S60;
        }

        // detecting SONY ERICSSON
        if (currentPlatform.indexOf("SonyEricsson") >= 0 ||
            System.getProperty("com.sonyericsson.java.platform") != null) {
            return PLATFORM_SONY_ERICSSON;
        }

        // detecting SAMSUNG
        if (hasClass("com.samsung.util.Vibration")) {
            return PLATFORM_SAMSUNG;
        }

        // detecting MOTOROLA
        if (hasClass("com.motorola.multimedia.Vibrator") ||
            hasClass("com.motorola.graphics.j3d.Effect3D") ||
            hasClass("com.motorola.multimedia.Lighting") ||
            hasClass("com.motorola.multimedia.FunLight") ||
            hasClass("com.motorola.phonebook.PhoneBookRecord")) {
            return PLATFORM_MOTOROLA;
        }

        // detecting SIEMENS
        if (hasClass("com.siemens.mp.io.File")) {
            return PLATFORM_SIEMENS;
        }

        // detecting LG
        if (hasClass("mmpp.media.MediaPlayer") ||
            hasClass("mmpp.phone.Phone") ||
            hasClass("mmpp.lang.MathFP") ||
            hasClass("mmpp.media.BackLight")) {
                return PLATFORM_LG;
        }

        // detecting WTK
        if (currentPlatform.indexOf("wtk") >= 0) {
            return PLATFORM_WTK;
        }

        return PLATFORM_NOT_DEFINED;
    }

    // Utility method. Finds if a class is available to the class Loader
    private static boolean hasClass(String className) {
        try {
            Class.forName(className);
            return true;
        }
        catch (Throwable ex) {
            return false;
        }
    }

    //,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,
    //==== Resources ===========================================================
    //°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°

    /**
     * name MUST start with a "/"
     * @see java.lang.Class#getResourceAsStream(java.lang.String) Class.getResourceAsStream
     */
    public static Image createImage(String name) {
        try {
            InputStream is = getInstance().getResourceAsStreamImpl(name);
            if (is != null) {
                return Image.createImage(is);
            }
        }
        catch (Throwable th) {
            //#debug warn
            Logger.warn("cant createImage " + name, th);
        }

        try {
            return Image.createImage(name);
        }
        catch (Exception ex) {
            //#debug info
            Logger.info("unable to createImage " + name, ex);
            return null;
        }
    }

    /**
     * name MUST start with a "/"
     * @see java.lang.Class#getResourceAsStream(java.lang.String) Class.getResourceAsStream
     */
    public static InputStream getResourceAsStream(String name) {
        Application application = getInstance();

        if (application == null) {
            Logger.warn("application is null inside getResourceAsStream!!! this should never happen");
        }
        else {
            InputStream is = application.getResourceAsStreamImpl(name);
            if (is != null) {
                return is;
            }
        }
        return Application.class.getResourceAsStream(name);
    }

    public static String resdir;
    static {
        try {
            // when running as a me4se applet, this can throw a SecurityException
            String rd = System.getProperty("resdir");
            if (rd != null) {
                resdir = rd;
            }
        }
        catch (Throwable th) { }
    }

    /**
     * To be overwritten by sub-classes for specific implementation.
     * This default implementation looks for a system property "resdir"
     * and if it finds it, tries to load the resource from that folder
     */
    protected InputStream getResourceAsStreamImpl(String name) {
        if (resdir != null) {
            InputStream is = Application.class.getResourceAsStream(resdir + name);
            if (is != null) {
                return is;
            }
        }
        return null;
    }

    //,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,
    //==== platform Requests ===================================================
    //°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°º¤ø,¸¸,ø¤º°``°

    // This will only be called on Android.
    public void platformRequestForResult(String url, Object arg, int requestCode) {
        Url u = new Url(url);
        u.addQueryParameter("requestCode", String.valueOf(requestCode));
        platformRequest(u.toString(), arg);
    }

    // This will only be called on Android.
    public void platformRequest(String url, Object arg) {
        try {
            if (platformReqParams == null) {
                platformReqParams = new Hashtable();
            }

            if (arg != null) {
                platformReqParams.put(url, arg);
            }

            platformRequest(url);
        }
        catch (Exception e) {
            Logger.warn("cant make request " + url + " " + arg, e);
            throw new RuntimeException(e.toString());
        }
    }

    // This will only be called on Android. By the "Android" side
    public Object retrievePlatformRequestParam(String url) {
        Object res = platformReqParams.remove(url);
        return res;
    }

    public void onResult(int requestCode, int resultCode, Object obj) { }

}
