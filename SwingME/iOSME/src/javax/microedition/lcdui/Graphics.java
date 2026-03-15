package javax.microedition.lcdui;

import apple.coregraphics.c.CoreGraphics;
import apple.coregraphics.opaque.CGColorRef;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.opaque.CGImageRef;
import apple.corefoundation.struct.CGAffineTransform;
import apple.corefoundation.struct.CGPoint;
import apple.corefoundation.struct.CGRect;
import apple.corefoundation.struct.CGSize;
import apple.coreimage.CIContext;
import apple.coreimage.CIFilter;
import apple.coreimage.CIImage;
import apple.coreimage.c.CoreImage;
import apple.foundation.NSMutableDictionary;
import apple.foundation.NSMutableString;
import apple.foundation.NSNumber;
import apple.imageio.enums.CGImagePropertyOrientation;
import apple.uikit.UIBezierPath;
import apple.uikit.UIColor;
import apple.uikit.UIImage;
import apple.uikit.c.UIKit;
import apple.uikit.enums.NSUnderlineStyle;
import apple.uikit.enums.UIImageOrientation;
import apple.uikit.enums.UIRectCorner;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.ColorMatrix;
import org.moe.natj.general.ptr.NFloatPtr;
import org.moe.natj.general.ptr.impl.PtrFactory;

public class Graphics {
    public static final int BASELINE = 64;
    public static final int BOTTOM   = 32;
    public static final int DOTTED   = 1;
    public static final int HCENTER  = 1;
    public static final int LEFT     = 4;
    public static final int RIGHT    = 8;
    public static final int SOLID    = 0;
    public static final int TOP      = 16;
    public static final int VCENTER  = 2;

    private CGContextRef context;
    private Font font = Font.getDefaultFont();
    private UIColor color;

    private int tx, ty;
    private int strokeWidth = 1, strokeStyle;

    // we keep a cache.
    private CGRect clipBounds = new CGRect();
    private boolean dirtyClip = true;

    private final NSMutableString nsString = NSMutableString.string();

    public Graphics() {

    }

    public Graphics(CGContextRef ctx) {
        context = ctx;
    }

    public CGContextRef getContext() {
        return context;
    }

    public void setContext(CGContextRef context) {
        this.context = context;
        tx = 0;
        ty = 0;
        dirtyClip = true;
    }

    public void translate(int x, int y) {
        tx += x;
        ty += y;
        dirtyClip = true;
    }

    public int getTranslateX() {
        return tx;
    }

    public int getTranslateY() {
        return ty;
    }

    public void setClip(int x, int y, int w, int h) {
        CoreGraphics.CGContextResetClip(context);
        CoreGraphics.CGContextClipToRect(context, getDestRect(x, y, w, h));
        dirtyClip = true;
    }

    public void clipRect(int x, int y, int w, int h) {
        CoreGraphics.CGContextClipToRect(context, getDestRect(x, y, w, h));
        dirtyClip = true;
    }

    public int getClipX() {
        return (int)getClipBounds().origin().x();
    }

    public int getClipY() {
        return (int)getClipBounds().origin().y();
    }

    public int getClipWidth() {
        return (int)getClipBounds().size().width();
    }

    public int getClipHeight() {
        return (int)getClipBounds().size().height();
    }

    private CGRect getClipBounds() {
        if (dirtyClip) {
            clipBounds = CoreGraphics.CGContextGetClipBoundingBox(context);
            // WARNING!! for some really strange reason this does not work!??!
            //clipBounds.origin().setX(clipBounds.origin().x() - tx);
            //clipBounds.origin().setY(clipBounds.origin().y() - ty);
            clipBounds.setOrigin(new CGPoint(clipBounds.origin().x() - tx, clipBounds.origin().y() - ty));
            dirtyClip = false;
        }
        return clipBounds;
    }

    public void setStrokeStyle(int stroke) {
        this.strokeStyle = stroke;
        // TODO CoreGraphics.CGContextSetStrokePattern(context, pattern, components);
        // TODO CoreGraphics.CGContextSetLineDash(context, );
    }

    public int getStrokeStyle() {
        return strokeStyle;
    }

    public void setStrokeWidth(int i) {
        CoreGraphics.CGContextSetLineWidth(context, i);
        strokeWidth = i;
    }

    public int getStrokeWidth() {
        return strokeWidth;
    }

    public void rotate(double theta) {
        CoreGraphics.CGContextTranslateCTM(context, tx, ty);
        CoreGraphics.CGContextRotateCTM(context, theta);
        CoreGraphics.CGContextTranslateCTM(context, -tx, -ty);
    }

    public void setColor(int color) {
        this.color = getColor(color);
        CGColorRef cgColorRef = this.color.CGColor();
        CoreGraphics.CGContextSetStrokeColorWithColor(context, cgColorRef);
        CoreGraphics.CGContextSetFillColorWithColor(context, cgColorRef);
    }

    public int getColor() {
        NFloatPtr alpha = PtrFactory.newNFloatReference();
        NFloatPtr red = PtrFactory.newNFloatReference();
        NFloatPtr green = PtrFactory.newNFloatReference();
        NFloatPtr blue = PtrFactory.newNFloatReference();
        if (color.getRedGreenBlueAlpha(red, green, blue, alpha)) {
            int r = (int)Math.round(255 * red.getValue());
            int g = (int)Math.round(255 * green.getValue());
            int b = (int)Math.round(255 * blue.getValue());
            int a = (int)Math.round(255 * alpha.getValue());
            return ((a << 24) & 0xFF000000) | ((r << 16) & 0x00FF0000) | ((g << 8) & 0x0000FF00) | (b & 0x000000FF);
        }
        throw new IllegalStateException("color not in RGB format");
    }

    public static UIColor getColor(int argb) {
        float alpha = ((float)((argb >> 24) & 0xFF))/255f;
        float red = ((float)((argb >> 16) & 0xFF))/255f;
        float green = ((float)((argb >> 8) & 0xFF))/255f;
        float blue = ((float)((argb >> 0) & 0xFF))/255f;
        return UIColor.colorWithRedGreenBlueAlpha(red, green, blue, alpha);
    }

    public void scale(double sx, double sy) {
        CoreGraphics.CGContextTranslateCTM(context, tx, ty);
        CoreGraphics.CGContextScaleCTM(context, sx, sy);
        CoreGraphics.CGContextTranslateCTM(context, - tx, - ty);

        dirtyClip = true;
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        CoreGraphics.CGContextMoveToPoint(context, tx+x1, ty+y1); //start at this point
        CoreGraphics.CGContextAddLineToPoint(context, tx+x2, ty+y2); //draw to this point
        CoreGraphics.CGContextStrokePath(context); // and now draw the Path!
    }

    private CGRect getDestRect(int x, int y, int width, int height) {
        return CoreGraphics.CGRectMake(tx + x, ty + y, width, height);
    }

    private CGRect getDrawRect(int x, int y, int width, int height) {
        return CoreGraphics.CGRectMake(tx + x + 0.5, ty + y + 0.5, width, height);
    }

    public void drawRect(int x, int y, int width, int height) {
        CGRect rectangle = getDrawRect(x, y, width, height);
        CoreGraphics.CGContextAddRect(context, rectangle);
        CoreGraphics.CGContextStrokePath(context);
    }

    public void drawRoundRect(int x, int y, int width, int height, int rx, int ry) {
        CGRect rectangle = getDrawRect(x, y, width, height);
        UIBezierPath bezierPath = UIBezierPath.bezierPathWithRoundedRectByRoundingCornersCornerRadii(rectangle, UIRectCorner.AllCorners, new CGSize(rx, ry));
        CoreGraphics.CGContextAddPath(context, bezierPath.CGPath());
        CoreGraphics.CGContextStrokePath(context);
    }

    public void fillRect(int x, int y, int width, int height) {
        CGRect rectangle = getDestRect(x, y, width, height);
        CoreGraphics.CGContextAddRect(context, rectangle);
        CoreGraphics.CGContextFillPath(context);
    }

    public void fillRoundRect(int x, int y, int width, int height, int rx, int ry) {
        CGRect rectangle = getDestRect(x, y, width, height);
        UIBezierPath bezierPath = UIBezierPath.bezierPathWithRoundedRectByRoundingCornersCornerRadii(rectangle, UIRectCorner.AllCorners, new CGSize(rx, ry));
        CoreGraphics.CGContextAddPath(context, bezierPath.CGPath());
        CoreGraphics.CGContextFillPath(context);
    }

    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        if (arcAngle < 360) {
            CoreGraphics.CGContextSaveGState(context);
            clipToCircle(x, y, width, height, startAngle, arcAngle);
        }

        UIBezierPath ovalPath = UIBezierPath.bezierPathWithOvalInRect(getDestRect(x, y, width, height));
        CoreGraphics.CGContextAddPath(context, ovalPath.CGPath());
        CoreGraphics.CGContextStrokePath(context);

        if (arcAngle < 360) {
            CoreGraphics.CGContextRestoreGState(context);
        }
    }

    public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        if (arcAngle < 360) {
            CoreGraphics.CGContextSaveGState(context);
            clipToCircle(x, y, width, height, startAngle, arcAngle);
        }

        UIBezierPath ovalPath = UIBezierPath.bezierPathWithOvalInRect(getDestRect(x, y, width, height));
        CoreGraphics.CGContextAddPath(context, ovalPath.CGPath());
        CoreGraphics.CGContextFillPath(context);

        if (arcAngle < 360) {
            CoreGraphics.CGContextRestoreGState(context);
        }
    }

    private void clipToCircle(int x, int y, int width, int height, int startAngle, int arcAngle) {
        CGPoint center = new CGPoint(tx + x + width / 2D, ty + y + height / 2D);
        UIBezierPath clip = UIBezierPath.bezierPathWithArcCenterRadiusStartAngleEndAngleClockwise(center, Math.max(width / 2D, height / 2D), Math.toRadians(-startAngle), Math.toRadians(-startAngle - arcAngle), false);
        clip.addLineToPoint(center);
        clip.closePath();
        //clip.addClip(); // for some reason this does not work, maybe wrong context
        CoreGraphics.CGContextAddPath(context, clip.CGPath());
        CoreGraphics.CGContextClip(context);
    }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        CoreGraphics.CGContextSetLineWidth(context, 1.0);
        CoreGraphics.CGContextMoveToPoint(context, tx+x1, ty+y1);
        CoreGraphics.CGContextAddLineToPoint(context, tx+x2, ty+y2);
        CoreGraphics.CGContextAddLineToPoint(context, tx+x3, ty+y3);
        CoreGraphics.CGContextAddLineToPoint(context, tx+x1, ty+y1);
        CoreGraphics.CGContextClosePath(context);
        CoreGraphics.CGContextFillPath(context);
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font font) {
        if (font == null) {
            font = Font.getDefaultFont();
        }
        // TODO i think this is not being used, as we always set the font on the NSString object anyway
        // Use ObjCRuntime.cast or CRuntime.cast to cast between c types and oc types
        // https://www.noisyfox.io/moe-native-types.html
        //CoreGraphics.CGContextSetFont(context, ObjCRuntime.cast(font.font, CGFontRef.class));
        this.font = font;
    }

    public void drawString(String str, int x, int y, int anchor) {
        if (str.isEmpty()) {
            return;
        }

        int newx = x;
        int newy = y;

        if (anchor == 0) {
            anchor = javax.microedition.lcdui.Graphics.TOP | javax.microedition.lcdui.Graphics.LEFT;
        }

        // https://www.cocoanetics.com/2010/02/understanding-uifont/
        if ((anchor & javax.microedition.lcdui.Graphics.TOP) != 0) {
            //newy -= 0; // for CoreText add "font.font.ascender()" (is positive) to get the baseline
        }
        else if ((anchor & javax.microedition.lcdui.Graphics.BOTTOM) != 0) {
            newy -= font.getHeight(); // for CoreText add "font.font.descender()" (is negative) to get to baseline
        }

        if ((anchor & javax.microedition.lcdui.Graphics.HCENTER) != 0) {
            newx -= font.stringWidth(str) / 2;
        }
        else if ((anchor & javax.microedition.lcdui.Graphics.RIGHT) != 0) {
            newx -= font.stringWidth(str);
        }

        NSMutableDictionary attributes = NSMutableDictionary.dictionaryWithCapacity(2);
        attributes.put(UIKit.NSFontAttributeName(), font.font);
        attributes.put(UIKit.NSForegroundColorAttributeName(), color);
        if (font.isUnderlined()) {
            // we have to use NSNumber here or this does not work
            attributes.put(UIKit.NSUnderlineStyleAttributeName(), NSNumber.numberWithInteger(NSUnderlineStyle.Single));
        }

        //apple.foundation.NSString nsString = net.yura.ios.iOSUtil.toNSString(str);
        nsString.setString(str);

        boolean same = isCurrentContext();

        if (!same) UIKit.UIGraphicsPushContext(context);
        nsString.drawAtPointWithAttributes(new CGPoint(tx + newx, ty + newy), attributes); // this method handles new lines in the text
        if (!same) UIKit.UIGraphicsPopContext();

        //if (str.indexOf('\n')<0) {

            // not sure if its possible to do it this way
            //CFStringRef stringRef = CoreFoundation.CFStringCreateWithCString(CoreFoundation.kCFAllocatorDefault(), str, CFStringBuiltInEncodings.UTF8);
            //CFAttributedStringRef attributedStringRef = CoreFoundation.CFAttributedStringCreate(CoreFoundation.kCFAllocatorDefault(), stringRef, dict with font);
            //CTLineRef line = CoreText.CTLineCreateWithAttributedString(attributedStringRef);
            // then draw string
            //CoreFoundation.CFRelease(attributedStringRef);
            //CoreFoundation.CFRelease(stringRef);


            // https://developer.apple.com/library/archive/documentation/StringsTextFonts/Conceptual/CoreText_Programming/Overview/Overview.html
            //NSAttributedString attributedString = NSAttributedString.alloc().initWithStringAttributes(str, attributes);
            //CTLineRef line = CoreText.CTLineCreateWithAttributedString(ObjCRuntime.cast(attributedString, CFAttributedStringRef.class));

            // https://blog.spacemanlabs.com/2011/08/quick-tip-drawing-core-text-right-side-up/
            //CoreGraphics.CGContextSetTextMatrix(context, CoreGraphics.CGAffineTransformMakeScale(1.0f, -1.0f));
            //CoreGraphics.CGContextSetTextPosition(context, tx + newx, ty + newy);
            //CoreText.CTLineDraw(line, context);

            //CoreGraphics.CGContextSetTextMatrix(context, CoreGraphics.CGAffineTransformIdentity());
            //CoreFoundation.CFRelease(line);

        //}
        //else {
        //    String[] lines = str.split("\n");
        //    int yp = ty+newy;
        //    for (int c=0;c<lines.length;c++) {
        //        canvas.drawText(lines[c], tx+newx, yp, paintFont);
        //        yp = yp + font.getHeight();
        //    }
        //}
    }

    public void drawChar(char character, int x, int y, int anchor) {
        char[] carr = new char[1];
        carr[0] = character;
        drawString(new String(carr), x, y, anchor); // as we send to a public method we do not need to add tx and ty
    }

    private CIFilter filter;
    public void setColorMatrix(ColorMatrix cm) {
        filter = cm == null ? null : cm.toCIFilter();
    }

    public void drawImage(Image image, int x, int y, int anchor) {

        if (anchor == 0) {
            anchor = TOP | LEFT;
        }

        int ax;
        if ((anchor & LEFT) != 0) {
            ax = x;
        }
        else if ((anchor & HCENTER) != 0) {
            ax = x - image.getWidth() / 2;
        }
        else {
            ax = x - image.getWidth();
        }

        int ay;
        if ((anchor & TOP) != 0) {
            ay = y;
        }
        else if ((anchor & VCENTER) != 0) {
            ay = y - image.getHeight() / 2;
        }
        else {
            ay = y - image.getHeight();
        }

        // we get the image first, this may close a current bitmap context
        UIImage uiImageToDraw = image.getUIImage();
        // telling CoreGraphics to draw the image will add it to a CGDisplayList for the CGLayer, so the RetainCount will go up by 1
        drawInRect(uiImageToDraw, ax, ay, image.getWidth(), image.getHeight());
    }

    public void drawInRect(UIImage image, int x, int y, int width, int height) {
        if (filter != null) {
            drawInRect(image, x, y, width, height, filter);
        }
        else {
            boolean same = isCurrentContext();
            if (!same) UIKit.UIGraphicsPushContext(context);
            image.drawInRect(getDestRect(x, y, width, height));
            if (!same) UIKit.UIGraphicsPopContext();
        }
    }

    /**
     * https://stackoverflow.com/questions/40031499/call-to-cicontext-fromoptions-crashes-in-ios
     *
     * Call cicontext = CIContext.FromOptions(null) just once and hold on to the return value, either as a member variable or a static variable.
     * After calling CreateCGImage call cicontext.ClearCaches(). If this is not done, you will eventually run out of memory.
     */
    static CIContext ciContext = CIContext.context();

    public void drawInRect(UIImage uiImageToDraw, int x, int y, int width, int height, CIFilter filter) {
        CGRect inRect = getDestRect(x, y, width, height);

        // uiImageToDraw.CIImage() does not seem to work here
        filter.setValueForKey(CIImage.imageWithCGImage(uiImageToDraw.CGImage()), CoreImage.kCIInputImageKey());

        CIImage output = filter.outputImage();
        if (output == null) {
            throw new IllegalStateException("outputImage is null");
        }

        // drawImageInRectFromRect defaults to drawing upside down, to avoid this we flip the image
        // not sure whats difference between imageByApplyingOrientation and imageByApplyingCGOrientation
        output = output.imageByApplyingOrientation(CGImagePropertyOrientation.DownMirrored);

        // this does nothing as this CIImage was not created from a CGImage
        //CoreGraphics.CGContextDrawImage(context, inRect, output.CGImage());

        // this has bad performance and crashes after a while
        //CIContext c = CIContext.contextWithCGContextOptions(context, null); // crash on this line when image is being drawn?!?!
        //c.drawImageInRectFromRect(output, inRect, output.extent()); // maybe this just calls createCGImage.. anyway, so not actually any better
        //c.clearCaches();

        // also crashes
        //CGImageRef cgImage = CIContext.alloc().init().createCGImageFromRect(output, output.extent());
        //CoreGraphics.CGContextDrawImage(context, inRect, cgImage);
        //CoreGraphics.CGImageRelease(cgImage);

        // also crashes
        //CGImageRef cgImage = CIContext.context().createCGImageFromRectFormatColorSpaceDeferred(output, output.extent(), CoreImage.kCIFormatARGB8(), CoreGraphics.CGColorSpaceCreateDeviceRGB(), true);
        //CoreGraphics.CGContextDrawImage(context, inRect, cgImage);
        //CoreGraphics.CGImageRelease(cgImage);

        // WORKS! but has bad performance
        //CGImageRef cgImage = ciContext.createCGImageFromRectFormatColorSpaceDeferred(output, output.extent(), CoreImage.kCIFormatARGB8(), CoreGraphics.CGColorSpaceCreateDeviceRGB(), true);
        //CoreGraphics.CGContextDrawImage(context, inRect, cgImage);
        //CoreGraphics.CGImageRelease(cgImage);
        //ciContext.clearCaches();

        // WORKS! and has decent performance
        CGImageRef cgImage = ciContext.createCGImageFromRect(output, output.extent());
        CoreGraphics.CGContextDrawImage(context, inRect, cgImage);
        CoreGraphics.CGImageRelease(cgImage);
        ciContext.clearCaches();

        // for strange reason filter.setNilValueForKey(CoreImage.kCIInputImageKey()); does not work, but this does
        filter.setValueForKey(null, CoreImage.kCIInputImageKey());
    }

    public void drawInRect(UIImage uiImageToDraw, int x, int y, int width, int height, CGAffineTransform affineTransform) {
        CGRect rect = CoreGraphics.CGRectMake(x, y, width, height);
        boolean same = isCurrentContext();

        if (!same) UIKit.UIGraphicsPushContext(context);

        CoreGraphics.CGContextTranslateCTM(context, tx, ty);
        CoreGraphics.CGContextConcatCTM(context, affineTransform);

        uiImageToDraw.drawInRect(rect);

        CoreGraphics.CGContextConcatCTM(context, CoreGraphics.CGAffineTransformInvert(affineTransform));
        CoreGraphics.CGContextTranslateCTM(context, -tx, -ty);

        if (!same) UIKit.UIGraphicsPopContext();
    }

    public boolean isCurrentContext() {
        CGContextRef current = UIKit.UIGraphicsGetCurrentContext();
        return current != null && current.getPeer().equals(context.getPeer());
    }

    public void drawRegion(Image src, int xSrc, int ySrc, int width, int height, int transform, int x_dst, int y_dst, int anchor) {

        // Speed up: Handle full image painting first
        if (src != null && transform == Sprite.TRANS_NONE && xSrc == 0 && ySrc == 0 && width == src.getWidth() && height == src.getHeight()) {
            drawImage(src, x_dst, y_dst, anchor);
            return;
        }

        // may throw NullPointerException, this is ok
        if (xSrc + width > src.getWidth() || ySrc + height > src.getHeight() || width < 0 || height < 0 || xSrc < 0 || ySrc < 0) {
            throw new IllegalArgumentException("Area out of Image: " + src.getWidth() + "x" + src.getHeight() + " area: " + xSrc + "," + ySrc + " " + width + "x" + height + " " + src);
        }

        if (anchor == 0) {
            anchor = TOP | LEFT;
        }

        int destWidth = width;
        int destHeight = height;
        if (transform == Sprite.TRANS_ROT90 || transform == Sprite.TRANS_ROT270 || transform == Sprite.TRANS_MIRROR_ROT90 || transform == Sprite.TRANS_MIRROR_ROT270) {
            destWidth = height;
            destHeight = width;
        }

        int anchorX = x_dst;
        int nRefs = 0;

        // Process horizontal anchor (LEFT, RIGHT and HCENTER)
        if ((anchor & LEFT) > 0) {
            nRefs++;
        }
        if ((anchor & HCENTER) > 0) {
            nRefs++;
            anchorX = anchorX - destWidth / 2;
        }
        if ((anchor & RIGHT) > 0) {
            nRefs++;
            anchorX = anchorX - destWidth;
        }

        // Can only have one horizontal anchor
        if (nRefs > 1) {
            throw new IllegalArgumentException("Bad Anchor " + anchor);
        }

        int anchorY = y_dst;
        nRefs = 0;

        // Process vertical anchor (BASELINE, BOTTOM, TOP and VCENTER)
        if ((anchor & TOP) > 0) {
            nRefs++;
        }
        if ((anchor & BASELINE) > 0) {
            nRefs++;
            anchorY = anchorY - destHeight;
        }
        if ((anchor & BOTTOM) > 0) {
            nRefs++;
            anchorY = anchorY - destHeight;
        }
        if ((anchor & VCENTER) > 0) {
            nRefs++;
            anchorY = anchorY - destHeight / 2;
        }

        // Can only have one horizontal anchor
        if (nRefs > 1) {
            throw new IllegalArgumentException("Bad Anchor " + anchor);
        }
/*
        // this does not improve performance at all
        if (transform == Sprite.TRANS_NONE) {
            UIImage img = src.getUIImage();

            CGRect oldClip = CoreGraphics.CGContextGetClipBoundingBox(context);
            CGRect clip = getDestRect(anchorX, anchorY, destWidth, destHeight);
            CoreGraphics.CGContextClipToRect(context, clip);

            boolean same = isCurrentContext();

            if (!same) UIKit.UIGraphicsPushContext(context);
            img.drawInRect(getDestRect(anchorX - xSrc, anchorY - ySrc, src.getWidth(), src.getHeight()));
            if (!same) UIKit.UIGraphicsPopContext();

            CoreGraphics.CGContextResetClip(context);
            CoreGraphics.CGContextClipToRect(context, oldClip);
        }
*/

        // TODO if we dont need to crop, we can just use
        // CGAffineTransform affineTransform = getAffineTransform(transform);

        UIImage transformed = src.getUIImage(xSrc, ySrc, width, height, transform);

        drawInRect(transformed, anchorX, anchorY, destWidth, destHeight);
    }

    /**
     * @see apple.uikit.enums.UIImageOrientation
     * @see apple.imageio.enums.CGImagePropertyOrientation
     */
    public static long getUIImageOrientation(int transform) {
        switch (transform) {
            case Sprite.TRANS_NONE:
                return UIImageOrientation.Up;
            case Sprite.TRANS_ROT90:
                return UIImageOrientation.Right;
            case Sprite.TRANS_ROT180:
                return UIImageOrientation.Down;
            case Sprite.TRANS_ROT270:
                return UIImageOrientation.Left;
            case Sprite.TRANS_MIRROR:
                return UIImageOrientation.UpMirrored;
            case Sprite.TRANS_MIRROR_ROT90:
                return UIImageOrientation.RightMirrored;
            case Sprite.TRANS_MIRROR_ROT180:
                return UIImageOrientation.DownMirrored;
            case Sprite.TRANS_MIRROR_ROT270:
                return UIImageOrientation.LeftMirrored;
            default:
                throw new IllegalArgumentException("Bad transform " + transform);
        }
    }

    public static CGAffineTransform getAffineTransform(int transform) {
        CGAffineTransform affineTransform = CoreGraphics.CGAffineTransformIdentity();

        switch (transform) {
            case Sprite.TRANS_ROT90:
            case Sprite.TRANS_MIRROR_ROT90:
                affineTransform = CoreGraphics.CGAffineTransformRotate(affineTransform, Math.PI / 2);
                break;
            case Sprite.TRANS_ROT180:
            case Sprite.TRANS_MIRROR_ROT180:
                affineTransform = CoreGraphics.CGAffineTransformRotate(affineTransform, Math.PI);
                break;
            case Sprite.TRANS_ROT270:
            case Sprite.TRANS_MIRROR_ROT270:
                affineTransform = CoreGraphics.CGAffineTransformRotate(affineTransform, - Math.PI / 2);
                break;
        }

        switch (transform) {
            case Sprite.TRANS_MIRROR:
            case Sprite.TRANS_MIRROR_ROT180:
                affineTransform = CoreGraphics.CGAffineTransformScale(affineTransform, -1, 1);
                break;

            case Sprite.TRANS_MIRROR_ROT270:
            case Sprite.TRANS_MIRROR_ROT90:
                affineTransform = CoreGraphics.CGAffineTransformScale(affineTransform, -1, 1);
                break;
        }

        return affineTransform;
    }

    public void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height, boolean processAlpha) {
        if (rgbData == null)
            throw new NullPointerException();

        if (width == 0 || height == 0) {
            return;
        }

        int l = rgbData.length;
        if (width < 0
                || height < 0
                || offset < 0
                || offset >= l
                || (scanlength < 0 && scanlength * (height - 1) < 0)
                || (scanlength >= 0 && scanlength * (height - 1) + width - 1 >= l)) {
            throw new ArrayIndexOutOfBoundsException();
        }

        // TODO could this be better so we dont need to create the image here?
        Image img = Image.createImage(width, height);
        img.setRGB(rgbData, offset, scanlength, width, height, processAlpha);
        drawImage(img, x, y, 0); // we call a public method, so dont translate x and y
    }
}
