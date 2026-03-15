package net.yura.ios.plaf;

import net.yura.mobile.gui.Graphics2D;
import net.yura.mobile.gui.border.EmptyBorder;
import net.yura.mobile.gui.components.Component;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.Sprite;
import apple.uikit.UIImage;

public class IOSBorder extends EmptyBorder {

    private UIImage resizableImage;

    public IOSBorder(UIImage resizableImage, int top, int left, int bottom, int right) {
        super(top, left, bottom, right);
        this.resizableImage = resizableImage;
    }

    @Override
    public void paintBorder(Component c, Graphics2D g, int width, int height) {
        int transform = g.getTransform();

        if (transform == Sprite.TRANS_NONE) {
            g.getGraphics().drawInRect(resizableImage, - left, - top, width + left + right, height + top + bottom);
        }
        else {
            g.getGraphics().drawInRect(resizableImage, - left, - top, width + left + right, height + top + bottom, Graphics.getAffineTransform(transform));
        }
    }
}
