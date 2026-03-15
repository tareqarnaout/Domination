package net.yura.ios;

import java.io.OutputStream;
import javax.microedition.amms.MediaProcessor;
import javax.microedition.amms.control.ImageFormatControl;
import javax.microedition.lcdui.Image;
import javax.microedition.media.Control;
import javax.microedition.media.MediaException;
import apple.foundation.NSData;
import apple.uikit.c.UIKit;

public class iOSImageEncoder implements MediaProcessor, ImageFormatControl {

    String format;
    Image image;
    OutputStream out;

    @Override
    public void complete() throws MediaException {

        NSData data;
        if ("image/jpeg".equals(format)) {
            data = UIKit.UIImageJPEGRepresentation(image.getUIImage(), 0.95);
        }
        else if ("image/png".equals(format)) {
            data = UIKit.UIImagePNGRepresentation(image.getUIImage());
        }
        else {
            throw new IllegalStateException("format not supported " + format);
        }

        try {
            // TODO there must be a better way to do this
            byte[] bytes = iOSUtil.toBytes(data);
            out.write(bytes);
        }
        catch (Exception ex) {
            MediaException mex = new MediaException("can not save " + image);
            mex.initCause(ex);
            throw mex;
        }
    }

    @Override
    public Control getControl(String controlType) {
        return this;
    }

    @Override
    public Control[] getControls() {
        return new Control[0];
    }

    @Override
    public void setInput(Object image) {
        this.image = (Image)image;
    }

    @Override
    public void setOutput(OutputStream outputStream) {
        out = outputStream;
    }

    @Override
    public void setFormat(String format) {
        this.format = format;
    }
}
