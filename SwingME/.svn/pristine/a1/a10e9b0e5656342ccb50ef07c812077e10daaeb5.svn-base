package javax.microedition.lcdui;

import net.yura.ios.AppController;
import net.yura.ios.CanvasView;
import net.yura.ios.iOSUtil;
import net.yura.mobile.logging.Logger;
import java.util.ArrayList;
import java.util.List;
import apple.coregraphics.c.CoreGraphics;
import apple.corefoundation.struct.CGRect;
import apple.foundation.NSOperationQueue;
import apple.foundation.NSThread;

public abstract class Canvas extends Displayable {

    public static final int UP = 1;
    public static final int DOWN = 6;
    public static final int LEFT = 2;
    public static final int RIGHT = 5;
    public static final int FIRE = 8;

    public static final int GAME_A = 9;
    public static final int GAME_B = 10;
    public static final int GAME_C = 11;
    public static final int GAME_D = 12;

    public static final int KEY_NUM0 = 48;
    public static final int KEY_NUM1 = 49;
    public static final int KEY_NUM2 = 50;
    public static final int KEY_NUM3 = 51;
    public static final int KEY_NUM4 = 52;
    public static final int KEY_NUM5 = 53;
    public static final int KEY_NUM6 = 54;
    public static final int KEY_NUM7 = 55;
    public static final int KEY_NUM8 = 56;
    public static final int KEY_NUM9 = 57;
    public static final int KEY_STAR = 42;
    public static final int KEY_POUND = 35;

    private CanvasView canvasView;
    private boolean showFPS = "true".equals(System.getProperty("debug"));

    protected Canvas() {

    }

    /**
     * This is always called in SwimgME apps with true
     * on old devices this used to hide the system soft keys
     * but now this method will always do nothing as soft keys are never used
     */
    public void setFullScreenMode(boolean ignored) { }

    public int getGameAction(int keyCode) {
        int res;
        switch (keyCode) {
            case -5:
            case -10:
            case '\n':
                res = Canvas.FIRE;
                break;
            case -1:
                res = Canvas.UP;
                break;
            case -2:
            case '\t': // this is the tab key, and same as code = 9
                res = Canvas.DOWN;
                break;
            case -3:
                res = Canvas.LEFT;
                break;
            case -4:
                res = Canvas.RIGHT;
                break;
            case '7':
                res = Canvas.GAME_A;
                break;
            case '9':
                res = Canvas.GAME_B;
                break;
            case '*':
                res = Canvas.GAME_C;
                break;
            case '#':
                res = Canvas.GAME_D;
                break;
            default:
                res = 0;
                break;
        }
        return res;
    }

    public int getKeyCode(int gameAction) {
        int res;
        switch (gameAction) {
            case Canvas.FIRE:
                res = -5;
                break;
            case Canvas.UP:
                res = -1;
                break;
            case Canvas.DOWN:
                res = -2;
                break;
            case Canvas.LEFT:
                res = -3;
                break;
            case Canvas.RIGHT:
                res = -4;
                break;
            case Canvas.GAME_A:
                res = '7';
                break;
            case Canvas.GAME_B:
                res = '9';
                break;
            case Canvas.GAME_C:
                res = '*';
                break;
            case Canvas.GAME_D:
                res = '#';
                break;
            default:
                res = 0;
                break;
        }
        return res;
    }

    private final NSOperationQueue.Block_addOperationWithBlock backgroundRepaint = new NSOperationQueue.Block_addOperationWithBlock() {
        @Override
        public void call_addOperationWithBlock() {
            synchronized (repaintsQueue) {
                if (fullRepaint) {
                    canvasView.setNeedsDisplay();
                    fullRepaint = false;
                }
                else {
                    for (CGRect rect : repaintsQueue) {
                        canvasView.repaint(rect);
                    }

                    //#mdebug debug
                    if (fpsRect != null) canvasView.repaint(fpsRect);
                    //#enddebug
                }
                repaintsQueue.clear();
            }
        }
    };

    // we want to keep an internal java list of repaints, if we send every repaint into native queue
    // the native queue will get clogged up with all the repaint calls and not do them on time.
    private boolean fullRepaint;
    private final List<CGRect> repaintsQueue = new ArrayList();

    public final void repaint(int x, int y, int w, int h) {
        CGRect rect = CoreGraphics.CGRectMake(x, y, w, h);
        // we can only ever call setNeedsDisplay from main thread or it does nothing
        if (NSThread.isMainThread_static() && !painting) {
            canvasView.repaint(rect);

            //#mdebug debug
            if (fpsRect != null) canvasView.repaint(fpsRect);
            //#enddebug
        }
        else {
            synchronized (repaintsQueue) {
                if (fullRepaint) return;

                if (repaintsQueue.isEmpty()) {
                    repaintsQueue.add(rect);
                    iOSUtil.MAIN_QUEUE.addOperationWithBlock(backgroundRepaint);
                }
                else {
                    repaintsQueue.add(rect);
                }
            }
        }
    }

    public final void repaint() {
        // we can only ever call setNeedsDisplay from main thread or it does nothing
        if (canvasView != null) {
            if (NSThread.isMainThread_static() && !painting) {
                canvasView.setNeedsDisplay();
            }
            else {
                synchronized (repaintsQueue) {
                    if (fullRepaint) return;

                    fullRepaint = true;
                    if (repaintsQueue.isEmpty()) {
                        iOSUtil.MAIN_QUEUE.addOperationWithBlock(backgroundRepaint);
                    }
                }
            }
        }
        else {
            System.out.println("WARN repaint called when canvasView is " + canvasView);
        }
    }

    public void fireKeyPressedReleased(int code) {
        try {
            keyPressed(code);
        }
        catch (Throwable th) {
            Logger.warn("error in keyPressed " + code, th);
        }
        try {
            keyReleased(code);
        }
        catch (Throwable th) {
            Logger.warn("error in keyReleased " +code, th);
        }
    }

    protected void keyPressed(int keyCode) {
    }

    protected void keyReleased(int keyCode) {

    }

    protected void keyRepeated(int keyCode) {

    }

    protected abstract void paint(Graphics g);

    private boolean painting;
    public final void doPaint(Graphics g) {
        try {
            painting = true;
            paint(g);

            //#mdebug debug
            if (showFPS) {
                showFramesPerSec(g);
            }
            //#enddebug
        }
        finally {
            painting = false;
        }
    }



    // -- debug code ---
    private long lastDrawTime;
    private int nFrames;
    private String fpsStr = "0.0fps";
    private CGRect fpsRect;

    private void showFramesPerSec(Graphics graphics) {
        nFrames++;
        long timeNow = System.currentTimeMillis();
        long timeDiff = timeNow - lastDrawTime;

        if (timeDiff > 1000) {
            long fps = nFrames * 10000 / timeDiff;
            fpsStr = (fps / 10) + "." + (fps % 10) + "fps";

            lastDrawTime = timeNow;
            nFrames = 0;
        }

        int x = 2;
        int y = 5;

        if (fpsRect == null) {
            Font font = graphics.getFont();
            int fontH = font.getHeight() + 4;
            int fontW = font.stringWidth("99.9fps") + 4;
            fpsRect = CoreGraphics.CGRectMake(x, y, fontW, fontH);
        }

        graphics.setColor(0xFF000000);
        graphics.fillRect(x, y, (int) fpsRect.size().width(), (int) fpsRect.size().height());
        graphics.setColor(0xFFFFFFFF);
        graphics.drawString(fpsStr, x + 1, y + 1, 0);
    }

    public boolean hasPointerEvents() {
        return true;
    }

    protected void pointerPressed(int x, int y) {

    }

    protected void pointerReleased(int x, int y) {

    }

    protected void pointerDragged(int x, int y) {

    }

    public void firePointerPressed(int x, int y) {
        pointerPressed(x, y);
    }

    public void firePointerReleased(int x, int y) {
        pointerReleased(x, y);
    }

    public void firePointerDragged(int x, int y) {
        pointerDragged(x, y);
    }

    // Multi-touch. Not available in MIDP
    public void multitouchEvent(int[] type, int[] x, int[] y) {

    }

    @Override
    public void initDisplayable(AppController controller) {
        if (canvasView == null) {
            canvasView = CanvasView.alloc().initWithFrame(controller.view().bounds());
            canvasView.setCanvas(this);
        }
        controller.setRendererView(canvasView);
    }

    @Override
    public CanvasView getView() {
        return canvasView;
    }

    protected void hideNotify() {}

    protected void showNotify() {}

    public final void fireHideNotify() {
        try {
            hideNotify();
        }
        catch (Throwable th) {
            Logger.warn("error in hideNotify", th);
        }
    }

    public final void fireShowNotify() {
        try {
            showNotify();
        }
        catch (Throwable th) {
            Logger.warn("error in showNotify", th);
        }
    }

    public final void serviceRepaints() {
        iOSUtil.MAIN_QUEUE.waitUntilAllOperationsAreFinished();
        //CoreGraphics.CGContextFlush(canvasView.graphics.getContext());
    }

    public String getKeyName(int keyCode) {
        return null;
    }
}
