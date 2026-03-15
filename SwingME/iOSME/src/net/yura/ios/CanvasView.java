package net.yura.ios;

import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.KeyEvent;
import net.yura.mobile.gui.components.TextComponent;
import net.yura.mobile.gui.components.Window;
import net.yura.mobile.logging.Logger;
import org.moe.natj.general.Pointer;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import apple.corefoundation.struct.CGPoint;
import apple.corefoundation.struct.CGRect;
import apple.corefoundation.struct.CGSize;
import apple.coregraphics.c.CoreGraphics;
import apple.foundation.NSEnumerator;
import apple.foundation.NSSet;
import apple.uikit.UIApplication;
import apple.uikit.UIBezierPath;
import apple.uikit.UIColor;
import apple.uikit.UIEvent;
import apple.uikit.UITouch;
import apple.uikit.UIView;
import apple.uikit.c.UIKit;
import apple.uikit.enums.UIKeyboardType;
import apple.uikit.enums.UITextAutocapitalizationType;
import apple.uikit.enums.UIViewContentMode;
import apple.uikit.protocol.UIKeyInput;
import apple.uikit.struct.UIEdgeInsets;

/**
 * from: https://discuss.multi-os-engine.org/t/cpu-usage-profiling/1326/2
 * How to profile iOS app:
 * <pre>{@code
 *         List<NSURL> l = (List<NSURL>) NSFileManager.defaultManager().
 *                 URLsForDirectoryInDomains(
 *                         NSSearchPathDirectory.DocumentDirectory,
 *                         NSSearchPathDomainMask.UserDomainMask);
 *         NSURL docDirURL = l.get(0); // Error handling is for cowards :)
 *         String fsPath = docDirURL.fileSystemRepresentation();
 *         System.out.println("Trace log path: " + fsPath);
 *         Debug.startMethodTracingSampling(fsPath + "/MOE-sampling.trace", 0, 100);
 *         new Timer().schedule(new TimerTask() {
 *             @Override
 *             public void run() {
 *                 Debug.stopMethodTracing();
 *             }
 *         }, 10000);
 * }</pre>
 */
public class CanvasView extends UIView implements UIKeyInput {

    public static native CanvasView alloc();

    @Override
    public native CanvasView init();

    @Override
    public native CanvasView initWithFrame(CGRect frame);

    protected CanvasView(Pointer peer) {
        super(peer);

        //setContentMode(UIViewContentMode.Redraw); // does not work here for some reason
        //setFocusable(true);
        //setFocusableInTouchMode(true);

        //UITextInteraction textInteraction = UITextInteraction.alloc().init();
        //textInteraction.setTextInput(this);
        //addInteraction(textInteraction);
    }

    private Canvas canvas;
    private final Graphics graphics = new Graphics();

    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
        setContentMode(UIViewContentMode.Redraw); // tells it to repaint if size changes
        setNeedsDisplay();
    }

    @Override
    public void drawRect(CGRect rect) {

        if (canvas == null) {
            UIColor.orangeColor().set();
            CGPoint cgPoint = new CGPoint(100, 100);
            UIBezierPath.bezierPathWithArcCenterRadiusStartAngleEndAngleClockwise(cgPoint, 10, 0, 2 * Math.PI, true).fill();
            return;
        }

        CGRect bounds = UIKit.UIEdgeInsetsInsetRect(bounds(), getSafeAreaInsets());
        CGPoint origin = bounds.origin();
        CGSize size = bounds.size();

        // Check for size changes...
        if (canvas.getWidth() != size.width() || canvas.getHeight() != size.height()) {
            // Notify Canvas clients
            canvas.fireSizeChanged(size.width(), size.height());
        }

        graphics.setContext(UIKit.UIGraphicsGetCurrentContext());
        graphics.translate((int)origin.x(), (int)origin.y());
        canvas.doPaint(graphics);
    }

    @Override
    public void safeAreaInsetsDidChange() {
        super.safeAreaInsetsDidChange();

        UIEdgeInsets insets = getSafeAreaInsets();
        System.setProperty("safeArea.left", String.valueOf((int)insets.left()));
        System.setProperty("safeArea.top", String.valueOf((int)insets.top()));
        System.setProperty("safeArea.right", String.valueOf((int)insets.right()));
        System.setProperty("safeArea.bottom", String.valueOf((int)insets.bottom()));
    }

    public void repaint(CGRect rect) {
        UIEdgeInsets insets = getSafeAreaInsets();
        CGPoint origin = rect.origin();
        CGSize size = rect.size();

        rect = CoreGraphics.CGRectMake(
                insets.left() + origin.x(),
                insets.top() + origin.y(),
                size.width(),
                size.height());

        setNeedsDisplayInRect(rect);
    }

    @Override
    public boolean isMultipleTouchEnabled() {
        return true;
    }

    /**
     * @see net.yura.mobile.gui.DesktopPane#PRESSED
     */
    private static final int POINTER_PRESSED = 1;
    /**
     * @see net.yura.mobile.gui.DesktopPane#DRAGGED
     */
    private static final int POINTER_DRAGGED = 0;
    /**
     * @see net.yura.mobile.gui.DesktopPane#RELEASED
     */
    private static final int POINTER_RELEASED = 2;

    private void fireMultitouchEvent(NSSet<? extends UITouch> touches, int type, double leftOffset, double topOffset) {
        try {
            int count = (int) touches.count();
            int[] xs = new int[count];
            int[] ys = new int[count];
            int[] types = new int[count];

            int c = 0;
            NSEnumerator<? extends UITouch> it = touches.objectEnumerator();
            UITouch touch = it.nextObject();
            while (touch != null) {
                CGPoint point = touch.locationInView(this);
                xs[c] = (int) (point.x() - leftOffset);
                ys[c] = (int) (point.y() - topOffset);
                types[c] = type;

                touch = it.nextObject();
                c++;
            }

            //System.out.println("fireMultitouchEvent " + Arrays.toString(types) + " " + Arrays.toString(xs) + " " + Arrays.toString(ys));

            canvas.multitouchEvent(types, xs, ys);
        }
        catch (Throwable th) {
            Logger.warn("error in multitouchEvent", th);
        }
    }

    @Override
    public void touchesBeganWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesBeganWithEvent(touches, event);

        UIEdgeInsets insets = getSafeAreaInsets();

        UITouch touch = touches.anyObject();
        touches = event.allTouches(); // this gives us ALL current touches, even ones that are not involved in this current event, (fingers that are being still)
        CGPoint point = touch.locationInView(this);

        //System.out.println("firePointerPressed(1) " + (int) point.x() + " (insets.left=" + insets.left() + ") " + (int) point.y() +" (insets.top="+insets.top()+")");
        canvas.firePointerPressed((int) (point.x() - insets.left()), (int) (point.y() - insets.top()));

        if (touches.count() > 1) {
            fireMultitouchEvent(touches, POINTER_PRESSED, insets.left(), insets.top());
        }
    }

    @Override
    public void touchesMovedWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesMovedWithEvent(touches, event);

        UIEdgeInsets insets = getSafeAreaInsets();

        UITouch touch = touches.anyObject();
        touches = event.allTouches();
        CGPoint point = touch.locationInView(this);

        //System.out.println("firePointerDragged(0) " + (int) point.x() + " " + (int) point.y());
        canvas.firePointerDragged((int) (point.x() - insets.left()), (int) (point.y() - insets.top()));

        if (touches.count() > 1) {
            fireMultitouchEvent(touches, POINTER_DRAGGED, insets.left(), insets.top());
        }
    }

    @Override
    public void touchesEndedWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesEndedWithEvent(touches, event);

        UIEdgeInsets insets = getSafeAreaInsets();

        UITouch touch = touches.anyObject();
        touches = event.allTouches();
        CGPoint point = touch.locationInView(this);

        if (touches.count() > 1) {
            fireMultitouchEvent(touches, POINTER_RELEASED, insets.left(), insets.top());
        }

        //System.out.println("firePointerReleased(2) " + (int) point.x() + " " + (int) point.y());
        canvas.firePointerReleased((int) (point.x() - insets.left()), (int) (point.y() - insets.top()));

        // we only want to hide the keyboard if the user has clicked on something that is not a text field
        if (textField != null && !textField.isFocusOwner()) {
            TextComponent.closeNativeEditor();
        }
    }

    private TextComponent textField;

    /**
     * this method is called when we try and set a TextBox as current
     * @see javax.microedition.lcdui.TextBox#initDisplayable(AppController)
     * @see net.yura.mobile.gui.components.TextComponent#openNativeEditor()
     * @see NativeTextEntry#init()
     */
    public void openTextEntry() {
        Window window = DesktopPane.getDesktopPane().getSelectedFrame();
        textField = (TextComponent)window.getFocusOwner();
        if (textField == null) {
            throw new IllegalStateException("no focused textbox in window " + window);
        }
        becomeFirstResponder();
    }

    /**
     * @see #hasText()
     * @see net.yura.mobile.gui.components.TextComponent#closeNativeEditor()
     * @see net.yura.mobile.gui.DesktopPane#windowChanged()
     */
    public void closeTextEntry() {
        // we may not be in the UI thread,
        // e.g. when a window in SwingME has been closed or opened from a background thread
        iOSUtil.callOnMainThread(new Runnable() {
            @Override
            public void run() {
                // we want to call all things related to this together and in the UI thread as
                // any calls to openTextEntry() is done in UI thread anyway
                resignFirstResponder(); // this sometimes calls CanvasView.hasText
                textField = null;
            }
        });
    }

    @Override
    public boolean canBecomeFirstResponder() {
        return textField != null;
    }

    @Override
    public boolean hasText() {
        try {
            return !"".equals(textField.getText());
        }
        catch (Throwable th) {
            Logger.warn("error is hasText", th);
            // we really dont want to crash the whole app, so lets just return false??
            return false;
        }
    }

    @Override
    public void deleteBackward() {
        canvas.fireKeyPressedReleased(KeyEvent.KEY_CLEAR);
    }

    @Override
    public void insertText(String text) {
        for (int c = 0; c < text.length(); c++) {
            //if (Character.isLowSurrogate(text.charAt(c))) {
            //    // the code point was returned at the High Surrogate
            //    continue;
            //}
            //int codePoint = text.codePointAt(c);

            canvas.fireKeyPressedReleased(text.charAt(c));
        }
    }

    @Override
    public long keyboardType() {
        try {
            return NativeTextEntry.keyboardTypeFor(textField.getConstraints());
        }
        catch (Throwable th) {
            Logger.warn("error is keyboardType", th);
            // return default value as per apple docs
            return UIKeyboardType.Default;
        }
    }

    @Override
    public long autocapitalizationType() {
        try {
            return NativeTextEntry.autocapitalizationTypeFor(textField.getConstraints());
        }
        catch (Throwable th) {
            Logger.warn("error is autocapitalizationType", th);
            // return default value as per apple docs
            return UITextAutocapitalizationType.Sentences;
        }
    }

    private UIEdgeInsets getSafeAreaInsets() {
        try {
            return safeAreaInsets(); // API-11 (first OS on the very first notch iPhone X)
        }
        catch (Throwable th) {
            // on old devices do we need space for the status bar?
            return new UIEdgeInsets(UIApplication.sharedApplication().statusBarFrame().size().height(), 0d, 0d, 0d);
        }
    }
}
