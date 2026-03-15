package javax.microedition.lcdui;

import net.yura.ios.AppController;
import net.yura.ios.iOSUtil;
import org.moe.natj.objc.SEL;
import java.util.Hashtable;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.microedition.midlet.MIDlet;
import apple.audiotoolbox.c.AudioToolbox;
import apple.audiotoolbox.enums.Enums;
import apple.foundation.NSOperationQueue;
import apple.uikit.UIApplication;

public class Display {

    public static final int COLOR_BACKGROUND = 0;
    public static final int COLOR_FOREGROUND = 1;
    public static final int COLOR_BORDER     = 2;
    public static final int COLOR_HIGHLIGHTED_BACKGROUND     = 3;
    public static final int COLOR_HIGHLIGHTED_FOREGROUND     = 4;
    public static final int COLOR_HIGHLIGHTED_BORDER         = 5;


    public static final int LIST_ELEMENT             = 0;
    public static final int ALERT                    = 1;
    public static final int CHOICE_GROUP_ELEMENT     = 2;

    private static final Hashtable<MIDlet, Display> DISPLAYS = new Hashtable<MIDlet, Display>( 1 );

    public static Display getDisplay(MIDlet midlet) {
        Display display = DISPLAYS.get(midlet);
        if( display == null )
        {
            display = new Display(midlet);
            DISPLAYS.put(midlet, display);
        }
        return display;
    }

    private AppController appController;

    private Displayable current;

    private MIDlet midlet;

    private Display(MIDlet midlet) {
        this.midlet = midlet;
    }

    public Displayable getCurrent() {
        return this.current;
    }

    public int getColor( int colorSpecifier ) {
        // TODO :is there any way to look this up
        int color;
        switch( colorSpecifier ) {
        case COLOR_BACKGROUND:
            color = 0x000000;
            break;
        case COLOR_FOREGROUND:
            color = 0xFFFFFF;
            break;
        case COLOR_BORDER:
            color = 0x888888;
            break;
        case COLOR_HIGHLIGHTED_BACKGROUND:
            color = 0xff8600;
            break;
        case COLOR_HIGHLIGHTED_FOREGROUND:
            color = 0x000000;
            break;
        case COLOR_HIGHLIGHTED_BORDER:
            color = 0xAAAAAA;
            break;
        default:
            color = 0xFF0000;
            break;
        }
        return color;
    }

    public int getBestImageWidth( int imageType ) {
        return 48;
    }

    public int getBestImageHeight( int imageType ) {
        return 48;
    }

    public MIDlet getMIDlet()
    {
        return this.midlet;
    }

    public void setController(AppController appController) {
        this.appController = appController;

        // if we ALREADY have a canvas, e.g. we created it in the midlet constrctor
        if (current instanceof Canvas) {
            current.initDisplayable(appController);
        }
    }

    public void setCurrent(final Displayable newCurrent) {

        if (newCurrent == null) {
            // https://stackoverflow.com/questions/5360846/suspend-the-application
            UIApplication.sharedApplication().performSelector(new SEL("suspend"));
            return;
        }

        // Hide Keyboard, any time a new Displayable is set
        if (!(newCurrent instanceof TextBox) && current instanceof Canvas) {
            ((Canvas) current).getView().closeTextEntry();
        }

        if (newCurrent != current) {

            // if we call setCurrent early (midlet constructor) and the controller is not set yet
            // but its ok, when we set the controller in setController we will call initDisplayable
            if (appController != null) {
                newCurrent.initDisplayable(appController);
            }

            // TextBox is special... we don't really have any UI
            if (newCurrent instanceof TextBox) {
                return;
            }

            current = newCurrent;
        }
    }

    /**
     * This is a standard J2ME method
     * @see apple.c.Globals#dispatch_main()
     */
    public void callSerially(Runnable runner) {
        // (in Swift) DispatchQueue.main.async
        // this is the c method, but we will use objective-c instead as its a higher level API
        //apple.c.Globals.dispatch_async(apple.c.Globals.dispatch_get_main_queue(), new apple.c.Globals.Block_dispatch_async() {
        //    @Override
        //    public void call_dispatch_async() {
        //        runner.run();
        //    }
        //});

        // do not use lambda "Runnable::run" that gives the "Lookup not found error"
        iOSUtil.MAIN_QUEUE.addOperationWithBlock(new NSOperationQueue.Block_addOperationWithBlock() {
            @Override
            public void call_addOperationWithBlock() {
                // we do not want to throw into the iOS main thread as that will crash the whole app
                try {
                    runner.run();
                }
                catch (Exception ex) {
                    Logger.getLogger(Display.class.getName()).log(Level.WARNING, "Exception in iOS main thread!", ex);
                }
            }
        });
    }

    /**
     * https://stackoverflow.com/questions/26455880/how-to-make-iphone-vibrate-using-swift
     *
     * @return true if the vibrator can be controlled by the application and this display is in the foreground, false otherwise
     */
    public boolean vibrate(int duration) {
        // TODO take duration into account
        AudioToolbox.AudioServicesPlaySystemSound(Enums.kSystemSoundID_Vibrate);
        return true;
    }

    public void flashBacklight(int duration) {
        // TODO make this do something
    }

    public int numAlphaLevels() {
        return 256;
    }

    public int numColors() {
        return 16_777_216;
    }
}
