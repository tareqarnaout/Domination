package javax.microedition.lcdui;

import java.io.BufferedInputStream;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.lcdui.game.Sprite;
import net.yura.android.AndroidMeApp;
import net.yura.mobile.util.SystemUtil;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.DisplayMetrics;

/**
 * for saving of image please use
 * @see net.yura.mobile.util.ImageUtil#saveImage(Image, OutputStream)
 * This class is a bit like the native android class BitmapDrawable as it handles all the dpi scaling of an image for you
 * @see android.graphics.drawable.BitmapDrawable
 */
public class Image {

    private Bitmap bitmap;

    public static Image createImage(Image image, int x, int y, final int width, final int height, int transform) {
        if (image == null) {
            throw new NullPointerException();
        }

        if (x + width > image.getWidth() || y + height > image.getHeight() ||
            width <= 0 || height <= 0 || x < 0 || y < 0) {
            throw new IllegalArgumentException("Area out of Image: "+image.getWidth()+"x"+image.getHeight()+" area: "+x+","+y+" "+width+"x"+height);
        }

        // MIDP: the result image width/height depends on the transform
        Image res;
        switch (transform) {
            case Sprite.TRANS_NONE:

                int w = width, h = height;
                int bitmapDensity = image.bitmap.getDensity();
                int systemDensity = getTargetDensity();
                if (bitmapDensity != systemDensity) {
                    x = scaleFromDensity(x, systemDensity, bitmapDensity);
                    y = scaleFromDensity(y, systemDensity, bitmapDensity);
                    w = scaleFromDensity(width, systemDensity, bitmapDensity);
                    h = scaleFromDensity(height, systemDensity, bitmapDensity);
                }

                Bitmap bmp;
                try {
                    bmp = Bitmap.createBitmap(image.bitmap, x, y, w, h);
                }
                catch (OutOfMemoryError e) {
                    cleanMem();
                    bmp = Bitmap.createBitmap(image.bitmap, x, y, w, h);
                }
                res = new Image(bmp);

                if (res.getWidth() != width || res.getHeight() != height) {
                    // example warning print out:
                    // OUT: WARN Image.createImage size does not match in=122x254 out=123x254 for Image{config=ARGB_8888, width=280, height=145, density=240, mutable=false, recycled=false, bitmap=android.graphics.Bitmap@f5236e1}
                    System.out.println("WARN Image.createImage size does not match in="+width+"x"+height+" out="+res.getWidth()+"x"+res.getHeight() + " for " + image);
                }

                break;
            case Sprite.TRANS_ROT90:
            case Sprite.TRANS_ROT270:
            case Sprite.TRANS_MIRROR_ROT90:
            case Sprite.TRANS_MIRROR_ROT270: {
                res = Image.createImage(height, width, image.bitmap.getConfig());
                break;
            }
            default: {
                res = Image.createImage(width, height, image.bitmap.getConfig());
            }
        }

        if (transform!=Sprite.TRANS_NONE) {
            Graphics g = res.getGraphics();
            g.drawRegion(image, x, y, width, height, transform, 0, 0, 0);
        }

        return res;
    }

    public static Image createImage(InputStream stream) throws IOException {
        Bitmap bitmap = null;
        if (stream instanceof ResourceInputStream) {
            try {
                bitmap = ((ResourceInputStream) stream).getBitmap();
            }
            catch (Throwable e) {
                IOException ex = new IOException();
                ex.initCause(e);
                throw ex;
            }

            if (bitmap == null) {
                throw new IOException("ResourceInputStream.getBitmap returned null "+stream);
            }
        }
        else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            options.inDither = false;
            options.inPurgeable = true; // http://www.droidnova.com/2d-sprite-animation-in-android-addendum,505.html
            options.inScaled = false;
            options.inSampleSize = 1;

            // on API-35, fran_andalucia_pic.gif image does not open the standard way, android is f-ing nuts
            // https://maps.yura.net/storage/2012-12-31-15-24-29/fran_andalucia_pic.gif
            // but it DOES open correctly if we use the path or FileDescriptor to load the image
            // this ONLY works if we try it first, if we try and read with another method first, this fails also
            if (stream instanceof FileInputStream) {
                FileInputStream fIn = (FileInputStream) stream;
                FileDescriptor fd = fIn.getFD();
                bitmap = BitmapFactory.decodeFileDescriptor(fd, null, options);
            }

            int available = 0;
            BufferedInputStream buffInput = null;
            OutOfMemoryError error = null;
            if (bitmap == null) {
                available = stream.available();
                int size = Math.max(available, 8 * 1024);
                buffInput = new BufferedInputStream(stream, size);
                buffInput.mark(size);

                try {
                    // decodeStream is the most simple, but least reliable method on android
                    bitmap = BitmapFactory.decodeStream(buffInput, null, options);

                    // TODO not sure why this sometimes happens, very random and no error given, the available size is showing the correct value for this file
                    // other people have similar error: https://stackoverflow.com/questions/1630258/android-bug-with-threadsafeclientconnmanager-downloading-images
                    // loading solar2_pic.png - BitmapFactory.decodeStream returns null java.io.FileInputStream@c6d489b available=1725844 image/png 1056x798
                    // decodeByteArray seems to be more reliable, and works correctly in times when decodeStream returns null
                    if (bitmap == null) {
                        buffInput.reset();
                        byte[] allData = SystemUtil.getData(buffInput, -1);
                        bitmap = BitmapFactory.decodeByteArray(allData, 0, allData.length, options);

                        // no harm in trying without the options
                        if (bitmap == null) {
                            bitmap = BitmapFactory.decodeByteArray(allData, 0, allData.length);
                        }
                    }
                }
                catch (OutOfMemoryError e) {
                    cleanMem();
                    error = e;
                    buffInput.reset();
                    options.inScaled = true; // this prob does nothing
                    options.inSampleSize = 0; // this prob does nothing
                    bitmap = BitmapFactory.decodeStream(buffInput, null, options);
                }
            }

            if (bitmap == null) {
                throw new IOException("BitmapFactory.decodeStream returned null " + stream + " oldAvailable=" + available + " newAvailable=" + buffInput.available() + " " + options.outMimeType + " " + options.outWidth + "x" + options.outHeight + " " + error);
            }

            int systemDensity = getTargetDensity();

            if (systemDensity == Bitmap.DENSITY_NONE) {
                // does this ever happen? should we return DisplayMetrics.DENSITY_DEFAULT?
                System.err.println("startup density is zero");
            }
            if (systemDensity != AndroidMeApp.getContext().getResources().getDisplayMetrics().densityDpi) {
                // on API-26 and API-30 on some Samsungs the current density does not seem to match bitmaps density
                // app context density changes to a new value once the activity is started
                // and the activity context returns the original app context density
                // any new images loaded have the new incorrect app context density
                System.out.println("startup density does not match current (app context) density: " + AndroidMeApp.getContext().getResources().getDisplayMetrics().densityDpi);
            }

            // some Samsungs will set density to a random number, so we fix it so it draws correctly
            if (bitmap.getDensity() != Bitmap.DENSITY_NONE && bitmap.getDensity() != systemDensity) {

                int bitmapDensity = bitmap.getDensity();
                int w = bitmap.getWidth();
                int h = bitmap.getHeight();
                System.out.println("unexpected bitmap density=" + bitmapDensity + " " + w + "x" + h +
                        " (system=" + systemDensity + " " + scaleFromDensity(w, bitmapDensity, systemDensity) + "x" + scaleFromDensity(h, bitmapDensity, systemDensity) + ")" +
                        " for " + stream);
                bitmap.setDensity(systemDensity);
            }
        }

        return new Image(bitmap);
    }

    private static Image createImage(int width, int height, Config config) {
        Bitmap bitmap;
        OutOfMemoryError error=null;
        try {
            bitmap = Bitmap.createBitmap(width, height, config);
            // for some reason this sometimes just returns null instead of throwing a error
            if (bitmap==null) {
                throw new OutOfMemoryError("Bitmap.createBitmap returned null");
            }
        }
        catch (OutOfMemoryError e) {
            cleanMem();
            error = e;
            bitmap = Bitmap.createBitmap(width, height, config);
        }
        if (bitmap==null) {
            throw new OutOfMemoryError("Bitmap.createBitmap returned null for w="+width+" h="+height+" config="+config+" error="+error );
        }

        if (bitmap.getDensity() != Bitmap.DENSITY_NONE && bitmap.getDensity() != getTargetDensity()) {
            int systemDensity = getTargetDensity();
            // android sets this number to random numbers sometimes, so we just set it back to the same as the display
            System.out.println("unexpected new bitmap density=" + bitmap.getDensity() + " (system=" + systemDensity + ")");
            // we need to fix this, otherwise it will draw funny, as draw code has to take density into account as some app resource images have specific densities.
            bitmap.setDensity(systemDensity);
        }

        if (bitmap.getWidth() != width || bitmap.getHeight() != height) {
            System.err.println("unexpected new bitmap size=" + bitmap.getWidth() + "x" + bitmap.getHeight()+" (createImage=" + width + "x" + height + ')');
        }
        return new Image(bitmap);
    }

    public static Image createImage(int width, int height) {
        Image res = createImage(width, height, Config.ARGB_8888);

        // MIDP: All pixels should be white
        Graphics g = res.getGraphics();
        g.setColor(0xFFFFFFFF);
        g.fillRect(0, 0, width, height);

        return res;
    }

    public static Image createImage(String resource) throws IOException {
        InputStream in = getResourceAsStream(resource);// try and load from android res
        if (in != null) {
            return createImage(in);
        }

        int target = getTargetDensity();
        boolean ninePatch = resource.endsWith(".9.png");
        String extension = ninePatch ? ".9.png" : resource.substring(resource.lastIndexOf('.'));
        if (target > DisplayMetrics.DENSITY_DEFAULT) {
            if (target > DisplayMetrics.DENSITY_XHIGH) {
                // attempt to get "@3x" image
                String name3 = resource.substring(0, resource.length() - extension.length()) + "@3x" + extension;
                in = Image.class.getResourceAsStream(name3);
                if (in != null) {
                    Image img = createImage(in);
                    img = scaleToTargetDensity(img, DisplayMetrics.DENSITY_XXHIGH, ninePatch);
                    return img;
                }
            }
            // attempt to get "@2x" image
            String name2 = resource.substring(0, resource.length() - extension.length()) + "@2x" + extension;
            in = Image.class.getResourceAsStream(name2);
            if (in != null) {
                Image img = createImage(in);
                img = scaleToTargetDensity(img, DisplayMetrics.DENSITY_XHIGH, ninePatch);
                return img;
            }
        }

        in = Image.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IOException("can not find: "+resource);
        }
        Image img = createImage(in);
        img = scaleToTargetDensity(img, DisplayMetrics.DENSITY_MEDIUM, ninePatch);
        return img;
    }

    private static Image scaleToTargetDensity(Image img, int density, boolean ninePatch) {
        int targetDensity = getTargetDensity();
        if (targetDensity == density) {
            return img;
        }
        if (!ninePatch) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                img.bitmap.setDensity(density);
                return img;
            }
            double scale = (double) targetDensity / (double) density;
            return new Image(Bitmap.createScaledBitmap(img.bitmap, (int) (img.getWidth() * scale), (int) (img.getHeight() * scale), true));
        }

        double scale = (double) targetDensity / (double) density;
        int oldWidth = img.getWidth() - 2;
        int oldHeight = img.getHeight() - 2;
        int newWidth = (int) (oldWidth * scale);
        int newHeight = (int) (oldHeight * scale);
        Bitmap target = Bitmap.createBitmap(newWidth + 2, newHeight + 2, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(target);
        Paint paint = new Paint();
        paint.setFilterBitmap(true);

        // middle
        //canvas.drawBitmap(img.bitmap, new Rect(1, 1, 1+oldWidth, 1+oldHeight),
        //        new Rect(1, 1, 1+newWidth, 1+newHeight), paint);
        // this is a bit strange, but if we try and draw the source directly, we can end up with strange artefacts, ghosts of the 9patch lines on high-res phones
        canvas.drawBitmap(Bitmap.createBitmap(img.bitmap, 1, 1, oldWidth, oldHeight), new Rect(0, 0, oldWidth, oldHeight),
                new Rect(1, 1, 1+newWidth, 1+newHeight), paint);

        // left
        canvas.drawBitmap(img.bitmap, new Rect(0, 1, 1, 1 + oldHeight),
                new Rect(0, 1, 1, 1 + newHeight), null);

        // top
        canvas.drawBitmap(img.bitmap, new Rect(1, 0, 1 + oldWidth, 1),
                new Rect(1, 0, 1 + newWidth, 1), null);

        // right
        canvas.drawBitmap(img.bitmap, new Rect(1 + oldWidth, 1, oldWidth + 2, 1 + oldHeight),
                new Rect(1 + newWidth, 1, newWidth + 2, 1 + newHeight), null);

        // bottom
        canvas.drawBitmap(img.bitmap, new Rect(1, 1 + oldHeight, 1 + oldWidth, oldHeight + 2),
                new Rect(1, 1 + newHeight, 1 + newWidth, newHeight + 2), null);

        return new Image(target);
    }

    public static Image createImage(byte[] imgData, int offset, int length) {

        BitmapFactory.Options opts = new BitmapFactory.Options();
        try {
            BitmapFactory.Options.class.getField("inPurgeable").set(opts, true);
        } catch (Exception e) {
            // inPurgeable not supported
            // http://www.droidnova.com/2d-sprite-animation-in-android-addendum,505.html
        }

        Bitmap bitmap;
        try {
            bitmap = BitmapFactory.decodeByteArray(imgData, offset, length, opts);
        } catch (OutOfMemoryError e) {
            cleanMem();
            bitmap = BitmapFactory.decodeByteArray(imgData, offset, length, opts);
        }
        if (bitmap==null) {
            return null;
        }
        return new Image(bitmap);
    }

    public static final Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        Bitmap.Config config = (processAlpha) ? Bitmap.Config.ARGB_4444 : Bitmap.Config.RGB_565;
        Bitmap bitmap;
        try {
            bitmap = Bitmap.createBitmap(rgb, width, height, config);
        } catch (OutOfMemoryError e) {
            cleanMem();
            bitmap = Bitmap.createBitmap(rgb, width, height, config);
        }

        return new Image(bitmap);
    }

    private Image(Bitmap bitmap) {
        if (bitmap == null) {
            throw new NullPointerException();
        }
        this.bitmap = bitmap;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    /**
     * code taken from android framework:
     * @see android.graphics.Bitmap#scaleFromDensity(int, int, int)
     */
    static int scaleFromDensity(int size, int sdensity, int tdensity) {
        if (sdensity == Bitmap.DENSITY_NONE || tdensity == Bitmap.DENSITY_NONE || sdensity == tdensity) {
            return size;
        }

        // Scale by tdensity / sdensity, rounding up.
        return ((size * tdensity) + (sdensity >> 1)) / sdensity;
    }

    /**
     * @see #getResourceAsStream(String)
     * @see android.graphics.drawable.BitmapDrawable#updateLocalState(Resources)
     * @see android.graphics.drawable.Drawable#resolveDensity(Resources, int)
     */
    public static int getTargetDensity() {
        // on API-29 this returns total rubbish, even on the emulator (display.dpi=480 display.stableDensity=320)
        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            //return DisplayMetrics.DENSITY_DEVICE_STABLE;
        //}

        // since we keep images around from startup, better to use density from startup
        return Integer.parseInt(System.getProperty("display.dpi"));

        // on API-26 and API-30 on some Samsungs the current density does not seem to match bitmaps density
        //Resources res = AndroidMeApp.getContext().getResources();
        //final int densityDpi = res.getDisplayMetrics().densityDpi;
        //return densityDpi == 0 ? DisplayMetrics.DENSITY_DEFAULT : densityDpi;
    }

    /**
     * @see android.graphics.drawable.BitmapDrawable#computeBitmapSize()
     * @see android.graphics.drawable.BitmapDrawable#getIntrinsicWidth()
     */
    public int getWidth() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // images coming from the web default to the same density as the screen, so this becomes a no-op
            // targetSdkVersion < 28 all devices (old and 28+) would load app resources at the current display density making this a no-op (maybe this was a bug)
            // on API-28+ devices images from the app resources density depends on the resource folder name, so this size is scaled to the screen
            return bitmap.getScaledWidth(getTargetDensity());
        }
        // this does not scale to the deviceDensity if app targetSdkVersion >= 28
        return bitmap.getWidth();
    }

    public int getHeight() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return bitmap.getScaledHeight(getTargetDensity());
        }
        return bitmap.getHeight();
    }

    public Graphics getGraphics() {

        if (!bitmap.isMutable()) {
            throw new IllegalStateException("Image is immutable");
        }

        Canvas canvas = new Canvas(bitmap);
        Graphics displayGraphics = new Graphics(canvas);
        displayGraphics.setColor(0xFF000000);

        return displayGraphics;
    }

    public void getRGB(int[] rgb, int offset, int scanlength, int x, int y, int width, int height) {
        final int scanHeight = height;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            int bitmapDensity = bitmap.getDensity();
            int systemDensity = getTargetDensity();
            if (bitmapDensity != Bitmap.DENSITY_NONE && bitmapDensity != systemDensity) {
                if (scanlength < width) {
                    throw new IllegalArgumentException("scanlength ("+scanlength+") must be >= width ("+width+")");
                }
                x = scaleFromDensity(x, systemDensity, bitmapDensity);
                y = scaleFromDensity(y, systemDensity, bitmapDensity);
                width = scaleFromDensity(width, systemDensity, bitmapDensity);
                height = scaleFromDensity(height, systemDensity, bitmapDensity);

                // can end up with 0 height because of rounding error
                if (height == 0) {
                    height = 1;
                }
                if (width == 0) {
                    width = 1;
                }

                // can end up 1 more then end through rounding error
                if (y + height == bitmap.getHeight() + 1) {
                    if (y == 0) {
                        height = bitmap.getHeight();
                    }
                    else {
                        y = bitmap.getHeight() - height;
                    }
                }
                if (x + width == bitmap.getWidth() + 1) {
                    if (x == 0) {
                        width = bitmap.getWidth();
                    }
                    else {
                        x = bitmap.getWidth() - width;
                    }
                }

                if (scanlength < width) {
                    int[] data = new int[width * height];
                    bitmap.getPixels(data, 0, width, x, y, width, height);
                    for (int c = scanlength * scanHeight - 1; c >= 0; c--) {
                        rgb[offset + c] = data[((c / scanlength) * width) + scaleFromDensity(c % scanlength, systemDensity, bitmapDensity)];
                    }
                    return;
                }
            }
        }

        bitmap.getPixels(rgb, offset, scanlength, x, y, width, height);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            int bitmapDensity = bitmap.getDensity();
            int systemDensity = getTargetDensity();
            if (bitmapDensity != Bitmap.DENSITY_NONE && bitmapDensity != systemDensity) {
                for (int c = scanlength * scanHeight - 1; c >= 0; c--) {
                    rgb[offset + c] = rgb[offset + scaleFromDensity(c / scanlength, systemDensity, bitmapDensity) * scanlength + scaleFromDensity(c % scanlength, systemDensity, bitmapDensity)];
                }
            }
        }
    }

    public boolean isMutable() {
        return bitmap.isMutable();
    }

    public void setRGB(int x, int y, int color) {
        bitmap.setPixel(x, y, color);
    }

    @Override
    public String toString() {
        return "Image{" +
                "config=" + bitmap.getConfig() +
                ", width=" + bitmap.getWidth() +
                ", height=" + bitmap.getHeight() +
                ", density=" + bitmap.getDensity() +
                ", mutable=" + bitmap.isMutable() +
                ", recycled=" + bitmap.isRecycled() +
                ", bitmap=" + bitmap.toString() +
                '}';
    }

    public static void filter(Image source, Image bm, ColorMatrix cm) {
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(cm));
        bm.getGraphics().drawImage(source, 0, 0, paint);
    }

    private static void cleanMem() {
        System.gc();
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
        }
    }

    public static ResourceInputStream getResourceAsStream(String name) {
        if (name.startsWith("/")) {
            name = name.substring(1);
        }
        name = name.replace(".9.png", "").replace(".png", "").replace(".jpg", "").replace(".gif", "");

        Resources res = AndroidMeApp.getContext().getResources();

        int id = res.getIdentifier(name, "drawable", AndroidMeApp.getContext().getPackageName() );

        if (id > 0) {
            return new ResourceInputStream(res, id, name);
        }
        return null;
    }

    public static class ResourceInputStream extends InputStream {
        private Resources res;
        private int resId;
        String name;

        public ResourceInputStream(Resources res, int resId, String name) {
            this.res = res;
            this.resId = resId;
            this.name = name;
        }

        @Override
        public int read() throws IOException {
            throw new RuntimeException("Not implemented");
        }

        public Drawable getDrawable() {
            return res.getDrawable(resId);
        }

        /**
         * @return a app resource image, in API-28+ this can come back with a DPI different to the current display dpi
         */
        public Bitmap getBitmap() {
            // if we use this, the image will be scaled to the target density,
            // but we dont really need this as can scale it ourselves when drawing
            // Bitmap bitmap =  BitmapFactory.decodeResource(res, resId, null);
            return ((BitmapDrawable)getDrawable()).getBitmap();
        }

        @Override
        public String toString() {
            return "RIS{name="+name+",res="+res+",id="+resId+"}";
        }
    }
}
