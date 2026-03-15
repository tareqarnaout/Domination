package net.yura.ios;

import net.yura.mobile.logging.Logger;
import org.moe.GCUtil;
import org.moe.natj.general.Pointer;
import org.moe.natj.general.ann.RegisterOnStartup;
import org.moe.natj.objc.SEL;
import org.moe.natj.objc.ann.Selector;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.midlet.MIDlet;
import apple.foundation.NSArray;
import apple.foundation.NSCoder;
import apple.foundation.NSDictionary;
import apple.foundation.NSNotification;
import apple.foundation.NSNotificationCenter;
import apple.foundation.NSProcessInfo;
import apple.foundation.NSValue;
import apple.foundation.struct.NSOperatingSystemVersion;
import apple.uikit.NSLayoutConstraint;
import apple.uikit.UIView;
import apple.uikit.UIViewController;
import apple.uikit.UIWindow;
import apple.uikit.c.UIKit;
import apple.uikit.enums.UIStatusBarStyle;
import apple.uikit.struct.UIEdgeInsets;

@RegisterOnStartup
public class AppController extends UIViewController {

    private static final NSOperatingSystemVersion IOS_11 = new NSOperatingSystemVersion(11, 0, 0);

    private UIView renderer;

    /**
     * this is only used on old versions of iOS, where setAdditionalSafeAreaInsets is not supported.
     */
    private NSLayoutConstraint bottomConstraint;

    public static native AppController alloc();

    @Override
    public native AppController init();

    protected AppController(Pointer peer) {
        super(peer);
    }

    /**
     * this method can be called at a random time, it should not rely on anything
     * it should just set up the views it needs (midlet may be null)
     */
    @Override
    public void loadView() {
        super.loadView();

        NSNotificationCenter notificationCenter = NSNotificationCenter.defaultCenter();
        // WARNING!!! these will fire even when this is NOT the current view controller, so can fire for things unrelated to this UIViewController
        notificationCenter.addObserverSelectorNameObject(this, new SEL("keyboardWillShow:"), UIKit.UIKeyboardWillShowNotification(), null);
        notificationCenter.addObserverSelectorNameObject(this, new SEL("keyboardWillHide:"), UIKit.UIKeyboardWillHideNotification(), null);
        notificationCenter.addObserverSelectorNameObject(this, new SEL("keyboardWillChange:"), UIKit.UIKeyboardWillChangeFrameNotification(), null);
/*
        // uncomment to enable force GC swipe from right to left along the top of the app gesture
        UISwipeGestureRecognizer swipeLeft = UISwipeGestureRecognizer.alloc().initWithTargetAction(this, new SEL("respondToSwipeGesture:"));
        swipeLeft.setDirection(UISwipeGestureRecognizerDirection.Left);
        view().addGestureRecognizer(swipeLeft);
        swipeLeft.setDelegate(new UIGestureRecognizerDelegate() {
            @Override
            public boolean gestureRecognizerShouldBegin(UIGestureRecognizer gestureRecognizer) {
                CGPoint locationInView = gestureRecognizer.locationInView(view());
                return locationInView.y() < 44; // DesktopPane.getDesktopPane().minimumTouchTarget
            }
        });
*/
    }

    /**
     * @see #dealloc()
     */
    @Selector("dealloc")
    private void mydealloc() {
        NSNotificationCenter.defaultCenter().removeObserver(this);
    }

    @Override
    public boolean prefersStatusBarHidden() {
        // we could also use isiOSAppOnMac, but that was added in iOS 14 as opposed to iOS 13
        // in ALL logs from the real world, either both are true or neither are true
        return Boolean.getBoolean("isMacCatalystApp");
    }

    private boolean isVisible() {
        // viewIfLoaded()
        return isViewLoaded() && view().window() != null;
    }

    @Selector("keyboardWillShow:")
    public void keyboardWillShow(NSNotification notification) {
        try {
            if (!isVisible()) {
                return;
            }

            double additionalSafeAreaBottom = getAdditionalSafeAreaBottom(notification);
            if (bottomConstraint == null) {
                setAdditionalSafeAreaInsets(new UIEdgeInsets(0, 0, additionalSafeAreaBottom, 0));
            }
            else {
                bottomConstraint.setConstant(additionalSafeAreaBottom);
            }
        }
        catch (Throwable th) {
            Logger.warn("unable to update additionalSafeAreaBottom " + notification, th);
        }
    }

    @Selector("keyboardWillHide:")
    public void keyboardWillHide(NSNotification notification) {
        try {
            if (!isVisible()) {
                return;
            }

            if (bottomConstraint == null) {
                setAdditionalSafeAreaInsets(UIKit.UIEdgeInsetsZero());
            } else {
                bottomConstraint.setConstant(0.0);
            }
        }
        catch (Throwable th) {
            Logger.warn("unable to update additionalSafeAreaBottom " + notification, th);
        }
    }

    @Selector("keyboardWillChange:")
    public void keyboardWillChange(NSNotification notification) {
        try {
            if (!isVisible()) {
                return;
            }

            double additionalSafeAreaBottom = getAdditionalSafeAreaBottom(notification);
            if (bottomConstraint == null) {
                setAdditionalSafeAreaInsets(new UIEdgeInsets(0, 0, additionalSafeAreaBottom, 0));
            } else {
                bottomConstraint.setConstant(additionalSafeAreaBottom);
            }
        }
        catch (Throwable th) {
            Logger.warn("unable to update additionalSafeAreaBottom " + notification, th);
        }
    }
/*
    @Selector("respondToSwipeGesture:")
    public void respondToSwipeGesture(UIGestureRecognizer recognizer) {
        System.out.println("########### Debug Swipe detected " + recognizer);
        GCUtil.gc();
        Display.getDisplay(MIDlet.DEFAULT_MIDLET).vibrate(1); // AudioToolbox.AudioServicesPlayAlertSound(Enums.kSystemSoundID_Vibrate);
    }
*/
    private double getAdditionalSafeAreaBottom(NSNotification notification) {
        double keyboardHeight = ((NSValue)notification.userInfo().get(UIKit.UIKeyboardFrameEndUserInfoKey())).CGRectValue().size().height();
        double bottomPadding;
        if (NSProcessInfo.processInfo().isOperatingSystemAtLeastVersion(IOS_11)) {
            UIWindow window = view().window();
            // unfortunately this can be null, when another UIViewController is open on screen
            // and the app wide keyboardWillChange is called
            if (window == null) {
                double current = bottomConstraint == null ? additionalSafeAreaInsets().bottom() : bottomConstraint.constant();
                Logger.warn("window is null, current additionalSafeAreaBottom: " + current);
                // for now lets just fallback to default app window
                window = iOSUtil.getKeyUIWindow();
            }
            bottomPadding = window.safeAreaInsets().bottom();
        }
        else {
            bottomPadding = 0;
        }
        return keyboardHeight - bottomPadding;
    }

    /**
     * Note that preferredStatusBarStyle will in fact get called on the child view controller if
     * you hide the navigation bar (set navigationBarHidden to YES), exactly as appropriate.
     */
    @Override
    public long preferredStatusBarStyle() {
        // BlackOpaque is Deprecated and does not work on new devices
        return UIStatusBarStyle.LightContent;
    }

    /**
     * @see CanvasView
     */
    public void setRendererView(UIView canvasView) {
        if (this.renderer == canvasView) {
            return;
        }

        if (this.renderer != null) {
            this.renderer.removeFromSuperview();
        }

        this.renderer = canvasView;
        view().addSubview(renderer);
        renderer.setTranslatesAutoresizingMaskIntoConstraints(false);

/*
        NSLayoutConstraint constraint;
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Left, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Left, 1.0, 0);
        view().addConstraint(constraint);
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Right, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Right, 1.0, 0);
        view().addConstraint(constraint);
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Top, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Top, 1.0, 0);
        view().addConstraint(constraint);
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Bottom, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Bottom, 1.0, 0);
        view().addConstraint(constraint);
*/

        try {
            // safeAreaLayoutGuide was added in iOS 11
            // TODO when running on M1 mac there is a bug: https://github.com/th3rdwave/react-native-safe-area-context/issues/210
            renderer.bottomAnchor().constraintEqualToAnchor(view().bottomAnchor()).setActive(true);
            renderer.topAnchor().constraintEqualToAnchor(view().topAnchor()).setActive(true);
            renderer.rightAnchor().constraintEqualToAnchor(view().rightAnchor()).setActive(true);
            renderer.leftAnchor().constraintEqualToAnchor(view().leftAnchor()).setActive(true);
        }
        catch (Throwable th) {
            /*

H: (Horizontal) //horizontal direction
V: (Vertical) //vertical direction
| (pipe) //superview
- (dash) //standard spacing (generally 8 points)
[] (brackets) //name of the object (uilabel, unbutton, uiview, etc.)
() (parentheses) //size of the object
== equal widths //can be omitted
-16- non standard spacing (16 points)
<= less than or equal to
>= greater than or equal to
@250 priority of the constraint //can have any value between 0 and 1000

             */
            // fallback for old iOS
            // code taken from MOE Planets sample: https://github.com/multi-os-engine/moe-samples-java/blob/moe-master/Planets/ios/src/main/java/org/moe/samples/planets/ios/PlanetsController.java
            NSDictionary views = UIKit._NSDictionaryOfVariableBindings("topGuide,renderer", topLayoutGuide(), renderer);
            NSArray constrs = NSLayoutConstraint.constraintsWithVisualFormatOptionsMetricsViews(
                    "|-0-[renderer]-0-|", 0, (NSDictionary<String, Object>) NSDictionary.dictionary(), views);
            view().addConstraints(constrs);
            constrs = NSLayoutConstraint.constraintsWithVisualFormatOptionsMetricsViews(
                    "V:|[topGuide]-0-[renderer]-0-|", 0, (NSDictionary<String, Object>) NSDictionary.dictionary(), views);
            view().addConstraints(constrs);
            bottomConstraint = (NSLayoutConstraint) constrs.get(constrs.size() - 1);
        }

        view().layoutSubviews();
    }

    @Override
    public void viewWillAppear(boolean animated) {
        super.viewWillAppear(animated);

        try {
            navigationController().setNavigationBarHiddenAnimated(true, animated);
        }
        catch (Throwable th) {
            // we seem to get crashes sometimes, so maybe this fallback will help
            navigationController().navigationBar().setHidden(true);
        }

        Display display = Display.getDisplay(MIDlet.DEFAULT_MIDLET);

        // only now do we know for SURE that we have BOTH the renderer AND the midlet
        display.setController(this);

        Displayable displayable = display.getCurrent();
        if (displayable instanceof Canvas) {
            ((Canvas)displayable).fireShowNotify();
        }
    }

    @Override
    public void viewDidDisappear(boolean animated) {

        Display display = Display.getDisplay(MIDlet.DEFAULT_MIDLET);
        Displayable displayable = display.getCurrent();
        if (displayable instanceof Canvas) {
            ((Canvas)displayable).fireHideNotify();
        }

        super.viewDidDisappear(animated);
    }

    /**
     * @see GCUtil#register()
     * @see GCUtil#gc()
     */
    @Override
    public void didReceiveMemoryWarning() {
        super.didReceiveMemoryWarning();

        System.gc();
        Thread.yield();
        GCUtil.gc();
    }

    @Override
    public void encodeRestorableStateWithCoder(NSCoder coder) {
        super.encodeRestorableStateWithCoder(coder);

        System.out.println("[SwingMEiOS] saveState");

        MIDlet midlet = MIDlet.DEFAULT_MIDLET;
        if (midlet != null) {
            try {
                midlet.saveState();
            }
            catch (Throwable ex) {
                Logger.warn("error in saveState", ex);
            }
        }
    }
}
