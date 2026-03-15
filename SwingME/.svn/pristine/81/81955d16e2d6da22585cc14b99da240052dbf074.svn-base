package javax.microedition.lcdui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.ColorMatrix;
import net.yura.ios.iOSUtil;
import org.moe.natj.general.ptr.IntPtr;
import apple.corefoundation.c.CoreFoundation;
import apple.coregraphics.enums.CGBitmapInfo;
import apple.coregraphics.enums.CGImageAlphaInfo;
import apple.coregraphics.enums.CGInterpolationQuality;
import apple.coregraphics.opaque.CGColorSpaceRef;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.opaque.CGDataProviderRef;
import apple.coregraphics.opaque.CGImageRef;
import apple.corefoundation.struct.CGPoint;
import apple.corefoundation.struct.CGRect;
import apple.corefoundation.struct.CGSize;
import apple.coregraphics.struct.CGDataProviderSequentialCallbacks;
import apple.foundation.NSData;
import apple.imageio.c.ImageIO;
import apple.imageio.opaque.CGImageSourceRef;
import apple.uikit.UIGraphicsImageRenderer;
import apple.uikit.UIGraphicsImageRendererContext;
import apple.uikit.UIGraphicsImageRendererFormat;
import apple.uikit.UIImage;
import apple.uikit.c.UIKit;
import apple.coregraphics.c.CoreGraphics;
import apple.uikit.enums.UIImageOrientation;
import libcore.io.Streams;

/**
 * for saving of image please use
 * @see net.yura.mobile.util.ImageUtil#saveImage(Image, OutputStream)
 */
public class Image {

    private final boolean mutable;

    private UIImage uiImage;
    private CGContextRef context;

    public Image(UIImage img) {
        mutable = false;

        if (img == null) {
            throw new NullPointerException();
        }
        this.uiImage = img;
    }
    private Image(CGContextRef context) {
        mutable = true;

        if (context == null) {
            throw new NullPointerException();
        }
        this.context = context;
    }

    public static Image createImage(String resource) throws IOException {

        // try load any image that may be in a group
        UIImage img = UIImage.imageNamed(resource.startsWith("/") ? resource.substring(1) : resource);
        if (img != null) {
            return new Image(img);
        }

        // for images that are copied during build step, they are in a folder not a group, so we need to have a folder name
        // https://stackoverflow.com/questions/11499925/uiimage-imagenamed-does-not-find-image-within-blue-referenced-xcode-folder
        // blue folders can actually be configured in 2 ways, in Xcode they can be 'Build Rules' set to:
        // - 'Apply Once to Folder' this means that the folder name IS part of the path inside the packaged app
        // - 'Apply to Each File' this means each file is copied into the ROOT of the default app resource bundle
        img = UIImage.imageNamed("Graphics" + resource);

        boolean ninePatch = resource.endsWith(".9.png");
        if (img != null) {

            if (img.size().width() % 1 != 0 || img.size().height() % 1 != 0) {
                System.out.println("WARN strange image size " + resource + " " + UIKit.NSStringFromCGSize(img.size()));
            }
            if (img.scale() % 1 != 0) {
                System.err.println("ERROR unexpected scale " + resource + " " + img.scale());
            }

            if (ninePatch && img.scale() != 1.0) {
                img = grow9patch(img);
                if (img.scale() == 3.0) {
                    img = grow9patch(img);
                }
            }

            return new Image(img);
        }

/* can do this with newer versions of java
        URL url = Image.class.getResource(resource);
        if (url != null) {
            try {
                Path path = Paths.get(url.toURI());
                byte[] bytes = Files.readAllBytes(path);

                // https://discuss.multi-os-engine.org/t/stream-to-nsdata-and-moe-pointer-magic/306
                BytePtr ptr = PtrFactory.newByteArray(bytes);
                NSData data = NSData.dataWithBytesLength( ptr, bytes.length );
                UIImage image = UIImage.imageWithData( data );
                return new Image(image);
            }
            catch (Exception ex) {
                throw new IOException(ex);
            }
        }
*/
        //double deviceScale = iOSUtil.getMainUIScreen().scale(); // this requires UI thread
        double deviceScale = UIGraphicsImageRendererFormat.preferredFormat().scale();
        String extension = ninePatch ? ".9.png" : resource.substring(resource.lastIndexOf('.'));
        if (deviceScale != 1.0) {
            if (deviceScale >= 3.0) {
                String name3 = resource.substring(0, resource.length() - extension.length()) + "@3x" + extension;
                InputStream in = Image.class.getResourceAsStream(name3);
                if (in != null) {
                    img = createImageWithScale(in, 3.0);
                    if (ninePatch) {
                        img = grow9patch(grow9patch(img));
                    }
                    return new Image(img);
                }
            }
            String name2 = resource.substring(0, resource.length() - extension.length()) + "@2x" + extension;
            InputStream in = Image.class.getResourceAsStream(name2);
            if (in != null) {
                img = createImageWithScale(in, 2.0);
                if (ninePatch) {
                    img = grow9patch(img);
                }
                return new Image(img);
            }
        }

        InputStream in = Image.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IOException("can not find: " + resource);
        }
        Image image = createImage(in);
        in.close();
        return image;
    }

    private static UIImage createImageWithScale(InputStream in, double scale) throws IOException {
        CGDataProviderSequentialCallbacks cb = iOSUtil.getDataProvider(in);
        CGDataProviderRef provider = CoreGraphics.CGDataProviderCreateSequential(null, cb);
        CGImageSourceRef imageSource = ImageIO.CGImageSourceCreateWithDataProvider(provider, null);
        CoreGraphics.CGDataProviderRelease(provider);
        CGImageRef cgImage = ImageIO.CGImageSourceCreateImageAtIndex(imageSource, 0, null);
        CoreFoundation.CFRelease(imageSource);
        if (cgImage == null) {
            throw new IOException("can not load, cgImage is null");
        }
        UIImage image = UIImage.imageWithCGImageScaleOrientation(cgImage, scale, UIImageOrientation.Up);
        CoreGraphics.CGImageRelease(cgImage);
        return image;
    }

    private static UIImage grow9patch(final UIImage img) {
        double scale = img.scale();
        double extraPointsNeeded = 1.0 / scale;

        try {
            // use new high level API (iOS 10)
            UIGraphicsImageRendererFormat format = UIGraphicsImageRendererFormat.alloc().init();
            format.setScale(scale);
            format.setOpaque(false);
            UIGraphicsImageRenderer render = UIGraphicsImageRenderer.alloc().initWithSizeFormat(new CGSize(img.size().width() + extraPointsNeeded * 2.0, img.size().height() + extraPointsNeeded * 2.0), format);
            return render.imageWithActions(new UIGraphicsImageRenderer.Block_imageWithActions() {
                @Override
                public void call_imageWithActions(UIGraphicsImageRendererContext rendererContext) {
                    // draw center image
                    img.drawAtPoint(new CGPoint(extraPointsNeeded, extraPointsNeeded));
                    // draw top
                    drawRegion(img, 0, 0, img.size().width(), extraPointsNeeded,                                                    extraPointsNeeded, 0);
                    // draw bottom
                    drawRegion(img, 0, img.size().height() - extraPointsNeeded, img.size().width(), extraPointsNeeded,              extraPointsNeeded, extraPointsNeeded + img.size().height());
                    // draw left
                    drawRegion(img, 0, 0, extraPointsNeeded, img.size().height(),                                                   0, extraPointsNeeded);
                    // draw right
                    drawRegion(img, img.size().width() - extraPointsNeeded, 0, extraPointsNeeded, img.size().height(),              extraPointsNeeded + img.size().width(), extraPointsNeeded);
                }
            });
        }
        catch (Throwable th) {
            th.printStackTrace(System.out);
        }

        // fallback to old API
        UIKit.UIGraphicsBeginImageContextWithOptions(new CGSize(img.size().width() + extraPointsNeeded * 2.0, img.size().height() + extraPointsNeeded * 2.0), false, scale);

        // draw center image
        img.drawAtPoint(new CGPoint(extraPointsNeeded, extraPointsNeeded));
        // draw top
        drawRegion(img, 0, 0, img.size().width(), extraPointsNeeded,                                                    extraPointsNeeded, 0);
        // draw bottom
        drawRegion(img, 0, img.size().height() - extraPointsNeeded, img.size().width(), extraPointsNeeded,              extraPointsNeeded, extraPointsNeeded + img.size().height());
        // draw left
        drawRegion(img, 0, 0, extraPointsNeeded, img.size().height(),                                                   0, extraPointsNeeded);
        // draw right
        drawRegion(img, img.size().width() - extraPointsNeeded, 0, extraPointsNeeded, img.size().height(),              extraPointsNeeded + img.size().width(), extraPointsNeeded);

        UIImage newImg = UIKit.UIGraphicsGetImageFromCurrentImageContext();
        UIKit.UIGraphicsEndImageContext();
        return newImg;
    }

    private static void drawRegion(UIImage img, double xSrc, double ySrc, double width, double height, double xDst, double yDst) {
            CGContextRef context = UIKit.UIGraphicsGetCurrentContext();

            CGRect oldClip = CoreGraphics.CGContextGetClipBoundingBox(context);
            CGRect clip = CoreGraphics.CGRectMake(xDst, yDst, width, height);
            CoreGraphics.CGContextClipToRect(context, clip);

            img.drawAtPoint(new CGPoint(xDst - xSrc, yDst - ySrc));

            CoreGraphics.CGContextResetClip(context);
            CoreGraphics.CGContextClipToRect(context, oldClip);
    }

    /**
     * WARNING! the caller is responsible for closing the stream!
     * After this method completes (whether by returning or by throwing an exception) the stream is left open and its current position is undefined.
     */
    public static Image createImage(InputStream stream) throws IOException {
        int available = stream.available();
        int size = Math.max(available, 8 * 1024);
        BufferedInputStream buffInput = new BufferedInputStream(stream, size);

        //byte[] bytes = stream.readAllBytes(); // added in java 9
        byte[] bytes = Streams.readFullyNoClose(buffInput);

        return createImage(bytes, 0, bytes.length);
    }

    public static Image createImage(byte[] imgData, int offset, int length) {

        NSData data = iOSUtil.toNSData(imgData, offset, length);
        UIImage image = UIImage.imageWithData(data);
        if (image == null) {
            throw new IllegalArgumentException("failed to make image from " + imgData + " " + offset + " " + length);
        }
        return new Image(image);
    }

    public static Image createImage(Image image, int x, int y, int width, int height, int transform) {
        if (x + width > image.getWidth() || y + height > image.getHeight() || width <= 0 || height <= 0 || x < 0 || y < 0) {
            throw new IllegalArgumentException("Area out of Image: "+image.getWidth()+"x"+image.getHeight()+" area: "+x+","+y+" "+width+"x"+height);
        }

        UIImage newImg = image.getUIImage(x, y, width, height, transform);
        return new Image(newImg);
    }

    public static Image createImage(int width, int height) {
        // this works fine in ALMOST all situations, but sadly not in all
        // this creates a Context thats tied to the current thread, if the thread finishes, the context is gone?!?!
        // if we add an extra retain, we will not know how many times to release it, as that depends on if the thread that created it is still alive
        // and we do not want to keep track of the thread that created the context in here
        // another option would be to thread-switch all new context creation to the main thread
        // background loading threads are used in the SwingME FileChooser
        //UIKit.UIGraphicsBeginImageContext(new CGSize(width, height));
        //CGContextRef context = UIKit.UIGraphicsGetCurrentContext();

        CGContextRef context = threadsafeUIGraphicsBeginImageContext(width, height);

        //System.out.println("BitmapContext2 BitsPerPixel=" +CoreGraphics.CGBitmapContextGetBitsPerPixel(context) + " BitsPerComponent=" +CoreGraphics.CGBitmapContextGetBitsPerComponent(context) + " BytesPerRow=" +CoreGraphics.CGBitmapContextGetBytesPerRow(context) + " AlphaInfo=" +CoreGraphics.CGBitmapContextGetAlphaInfo(context) + " BitmapInfo=" +CoreGraphics.CGBitmapContextGetBitmapInfo(context));

        // MIDP: All pixels should be white
        Graphics g = new Graphics(context);
        g.setColor(0xFFFFFFFF);
        g.fillRect(0, 0, width, height);

        return new Image(context);
    }

    /**
     * we can NEVER use {@link UIKit#UIGraphicsBeginImageContext(CGSize)} as it does not seem to be truly thread safe in MOE
     */
    private static CGContextRef threadsafeUIGraphicsBeginImageContext(int width, int height) {
/*      // this does not work in some situations
        return iOSUtil.callOnMainThread(() -> {
            UIKit.UIGraphicsBeginImageContext(new CGSize(width, height));
            return UIKit.UIGraphicsGetCurrentContext();
        });
*/
        // we try and create a Context as close as we can to using UIKit.UIGraphicsBeginImageContext(new CGSize(width, height));
        CGColorSpaceRef space = CoreGraphics.CGColorSpaceCreateDeviceRGB();
        // min bytesPerRow is "width * (CoreGraphics.CGColorSpaceGetNumberOfComponents(space) + 1)" passing a value of 0 causes the value to be calculated automatically
        CGContextRef context = CoreGraphics.CGBitmapContextCreate(null, width, height, 8, 0, space, CGBitmapInfo.ByteOrder32Little | CGImageAlphaInfo.PremultipliedFirst);
        CoreGraphics.CGColorSpaceRelease(space);
        CoreGraphics.CGContextTranslateCTM(context, 0, height);
        CoreGraphics.CGContextScaleCTM(context, 1.0, -1.0);
        return context;
    }

    public static Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        // TODO not optimum as we first create white image
        Image img = createImage(width, height);
        img.setRGB(rgb, 0, width, width, height, processAlpha);
        return img;
    }

    public boolean isMutable() {
        //return uiImage == null || uiImage.scale() == 1.0;
        return mutable;
    }

    public int getWidth() {
        if (uiImage == null) {
            return (int) CoreGraphics.CGBitmapContextGetWidth(context);
        }
        return (int) uiImage.size().width();
    }

    public int getHeight() {
        if (uiImage == null) {
            return (int) CoreGraphics.CGBitmapContextGetHeight(context);
        }
        return (int) uiImage.size().height();
    }

    public synchronized Graphics getGraphics() {
        if (!isMutable()) {
            throw new IllegalStateException("Image is immutable");
        }

        // we must have used a image to draw, we need to clear it before we draw again to this context
        if (uiImage != null) {
            releaseUIImage();
        }

        Graphics displayGraphics = new Graphics(context);
        displayGraphics.setColor(0xFF000000);
        return displayGraphics;
    }

    /**
     * all methods that move the bitmap between states of UIImage and CGContextRef must be syncronised or
     * somehow prevented from being called at the same time as that would lead to possible images being created
     * from the context as the same time as the context is being created for background threads to access img data
     */
    public synchronized UIImage getUIImage() {

        // if image is imutable, we must have used the context just to get data, its safe to get rid of the context then.
        if (!mutable && context != null) {
            releaseCGContext();
        }

        if (uiImage != null) {
            return uiImage;
        }

        /*
         * Note that in some cases the copy will actually follow "copy-on-write"
         * semantics, so that the actual physical copy of the bits will only occur
         * if the underlying data in the bitmap context is modified. As a
         * consequence, you may wish to use the resulting image and release it
         * before performing more drawing into the bitmap context; in this way, the
         * actual physical copy of the data may be avoided.
         */
        CGImageRef cgImageRef = CoreGraphics.CGBitmapContextCreateImage(context);

        uiImage = UIImage.imageWithCGImage(cgImageRef);

        CoreGraphics.CGImageRelease(cgImageRef);
        return uiImage;
    }

    public UIImage getUIImage(int xSrc, int ySrc, int width, int height, int transform) {
        UIImage start = getUIImage();
        double scale = start.scale();
        CGRect srcRect = CoreGraphics.CGRectMake(scale * xSrc, scale * ySrc, scale * width, scale * height);
        CGImageRef cropped = CoreGraphics.CGImageCreateWithImageInRect(start.CGImage(), srcRect);

        UIImage transformed;
        if (transform == Sprite.TRANS_NONE && scale == 1.0) {
            transformed = UIImage.imageWithCGImage(cropped);
        }
        else {
            transformed = UIImage.imageWithCGImageScaleOrientation(cropped, scale, Graphics.getUIImageOrientation(transform));
        }

        CoreGraphics.CGImageRelease(cropped);

        if (transformed.scale() != scale || (transformed.size().width() != width && transformed.size().width() != height)) {
            throw new IllegalStateException("scale is not correct " + transformed.scale() +"="+ start.scale() +" "+ transformed.size().width() +"="+ width +" "+ transformed.size().height() +"="+ height);
        }

        return transformed;
    }

    @Override
    public String toString() {
        return "Image{mutable=" + mutable + " " + uiImage + " " + context + "}";
    }

    private void releaseCGContext() {
        //CGContextRef current = UIKit.UIGraphicsGetCurrentContext();
        //if (current == null || !current.getPeer().equals(context.getPeer())) {
        //    UIKit.UIGraphicsPushContext(context);
        //}
        //UIKit.UIGraphicsEndImageContext(); // this seems to do the same as CGContextRelease, maybe it does something more
        // has the same effect on memory, and causes a crash if we call CGContextRelease after UIGraphicsEndImageContext

        CoreGraphics.CGContextRelease(context);
        context = null;
    }

    private void releaseUIImage() {
        // as we always created UIImages from java, only java holds the referances to the objects
        // so when we release them in java (through GC), they will also get released in iOS
        // https://www.noisyfox.io/natj-memory-management.html

        // this sometimes causes crashes
        //System.out.println("ref count " + this + " " + CoreFoundation.CFGetRetainCount(uiImage.CGImage()));

        uiImage = null;

        // we want to clear the uiImage from the apple side too so we avoid the copy-on-write being called
        //System.gc();
        //org.moe.GCUtil.gc(); // force anything still around to be GCed
    }

    /**
     * WARNING! do NOT try to log {@link #uiImage} from this method, it will crash MOE!
     * WARNING! do NOT call {@link #toString()} from this method as that toStrings uiImage
     * WARNING! do NOT try and call {@link #getWidth()} or {@link #getHeight()} either
     */
    @Override
    protected void finalize() throws Throwable {
        if (context != null) {
            releaseCGContext();
        }
        if (uiImage != null) {
            releaseUIImage();
        }
        super.finalize();
    }

    private int getIntsPerRow() {
        long bytesPerRow = CoreGraphics.CGBitmapContextGetBytesPerRow(context);
        if (bytesPerRow % 4 != 0) {
            throw new IllegalStateException("odd number of bytes per row " + bytesPerRow);
        }
        return (int) bytesPerRow / 4;
    }

    public void getRGB(int[] rgb, int offset, int distScanLength, int x, int y, int width, int height) {

        /*
        // this does not seem to work, gives random crap back
        UIImage part = getUIImage(x,y,width,height,Sprite.TRANS_NONE);
        CGDataProviderRef cgDataProviderRef = CoreGraphics.CGImageGetDataProvider(part.CGImage());
        CFDataRef pixelData = CoreGraphics.CGDataProviderCopyData(cgDataProviderRef);
        //long length = CoreFoundation.CFDataGetLength(pixelData);
        //System.out.println("length " + length + " " + (getWidth() * getHeight()));
        ConstIntPtr ints = pixelData.getIntPtr();
        for (int pos = 0; pos < height; pos++) {
            ints.copyTo(pos * width, rgb, offset + (pos * scanlength), width);
        }
        */

        synchronized (this) {
            // if the image has already been loaded into the context, do nothing
            if (context == null) {
                // load the current image into the context

                // this causes crashes when called from background threads if that thread finishes while the image has still not been GCed
                //UIKit.UIGraphicsBeginImageContext(new CGSize(getWidth(), getHeight()));
                //context = UIKit.UIGraphicsGetCurrentContext();
                context = threadsafeUIGraphicsBeginImageContext(getWidth(), getHeight());

                // this is needed for 9-patches to load correctly
                CoreGraphics.CGContextSetInterpolationQuality(context, CGInterpolationQuality.None);

                UIKit.UIGraphicsPushContext(context);
                uiImage.drawAtPoint(CoreGraphics.CGPointZero());
                UIKit.UIGraphicsPopContext();
            }
        }

        //CoreGraphics.CGBitmapContextGetBitsPerComponent(context); // 8
        //CoreGraphics.CGBitmapContextGetBitsPerPixel(context); // 32
        int srcScanLenght = getIntsPerRow();

        IntPtr intPtr = CoreGraphics.CGBitmapContextGetData(context).getIntPtr();
        for (int c = 0; c < height; c++) {
            intPtr.copyTo((y+c) * srcScanLenght + x, rgb, offset + c * distScanLength, width);
        }

        int alphaMode = CoreGraphics.CGBitmapContextGetBitmapInfo(context) & CGBitmapInfo.AlphaInfoMask;
        if (alphaMode == CGImageAlphaInfo.PremultipliedFirst || alphaMode == CGImageAlphaInfo.PremultipliedLast) {
            for (int a = 0; a < height; a++) {
                for (int b = 0; b < width; b++) {
                    rgb[offset + a * distScanLength + b] = unpremultiplyAlpha(rgb[offset + a * distScanLength + b]);
                }
            }
        }
    }

    public void setRGB(int[] rgbData, int offset, int srcScanLength, int width, int height, boolean processAlpha) {
        Graphics g = getGraphics();
        CGContextRef context = g.getContext();

        int distScanLength = getIntsPerRow();

        int info = CoreGraphics.CGBitmapContextGetBitmapInfo(context);
        //int order = info & CGBitmapInfo.ByteOrderMask; // CGBitmapInfo.ByteOrder32Little
        int alpha = info & CGBitmapInfo.AlphaInfoMask; // CGImageAlphaInfo.PremultipliedFirst

        IntPtr intPtr = CoreGraphics.CGBitmapContextGetData(context).getIntPtr();
        for (int y = 0; y < height; y++) {
            if (processAlpha) {
                if (alpha == CGImageAlphaInfo.PremultipliedFirst || alpha == CGImageAlphaInfo.PremultipliedLast) {
                    for (int x = 0; x < width; x++) {
                        intPtr.setValue(y * distScanLength + x, premultiplyAlpha(rgbData[offset + y * srcScanLength + x]));
                    }
                }
                else {
                    intPtr.copyFrom(rgbData, offset + y * srcScanLength, y * distScanLength, width);
                }
            }
            else {
                // TODO this could be better
                for (int x = 0; x < width; x++) {
                    intPtr.setValue(y * distScanLength + x, rgbData[offset + y * srcScanLength + x] | 0xFF000000);
                }
            }
        }
    }

    /**
     * TODO maybe we can use a system apple function to do this
     * @see apple.accelerate.c.Accelerate#vImagePremultiplyData_ARGB8888(apple.accelerate.struct.vImage_Buffer, apple.accelerate.struct.vImage_Buffer, int)
     */
    private static int premultiplyAlpha(int argb) {
        int a = argb >>> 24;
        if (a == 255) return argb;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8)  & 0xFF;
        int b = argb & 0xFF;
        // + 127 is half of 255, and is added so we do not round down the result
        r = (r * a + 127) / 255;
        g = (g * a + 127) / 255;
        b = (b * a + 127) / 255;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * TODO maybe we can use a system apple function to do this
     * @see apple.accelerate.c.Accelerate#vImageUnpremultiplyData_ARGB8888(apple.accelerate.struct.vImage_Buffer, apple.accelerate.struct.vImage_Buffer, int)
     */
    private static int unpremultiplyAlpha(int argb) {
        int a = argb >>> 24;          // alpha 0..255
        if (a == 0 || a == 255) return argb; // fully transparent or opaque, no change needed

        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8)  & 0xFF;
        int b = argb & 0xFF;

        // reverse premultiply with rounding
        r = (r * 255 + a / 2) / a;
        g = (g * 255 + a / 2) / a;
        b = (b * 255 + a / 2) / a;

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public void setRGB(int x, int y, int color) {
        Graphics g = getGraphics();
        CGContextRef context = g.getContext();
        int srcScanLenght = getIntsPerRow();
        int alphaMode = CoreGraphics.CGBitmapContextGetBitmapInfo(context) & CGBitmapInfo.AlphaInfoMask;
        IntPtr intPtr = CoreGraphics.CGBitmapContextGetData(context).getIntPtr();
        intPtr.setValue(y * srcScanLenght + x,
                alphaMode == CGImageAlphaInfo.PremultipliedFirst || alphaMode == CGImageAlphaInfo.PremultipliedLast ?
                premultiplyAlpha(color) : color);
    }

    public static void filter(Image source, Image bm, ColorMatrix cm) {
        bm.getGraphics().drawInRect(source.getUIImage(), 0, 0, source.getWidth(), source.getHeight(), cm.toCIFilter());
    }
}
