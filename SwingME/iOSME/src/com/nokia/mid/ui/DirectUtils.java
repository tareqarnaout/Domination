package com.nokia.mid.ui;

import javax.microedition.lcdui.Graphics;
import apple.coregraphics.c.CoreGraphics;
import apple.coregraphics.opaque.CGContextRef;
import apple.uikit.UIColor;

public class DirectUtils {
    public static DirectGraphics getDirectGraphics(Graphics g) {
        return new DirectGraphics() {

            @Override
            public void fillPolygon(int[] xPoints, int xOffset, int[] yPoints, int yOffset, int nPoints, int argbColor) {
                int tx = g.getTranslateX();
                int ty = g.getTranslateY();
                CGContextRef context = g.getContext();

                if (nPoints > 0) {
                    CoreGraphics.CGContextSetLineWidth(context, 1.0);
                    CoreGraphics.CGContextMoveToPoint(context, tx + xPoints[xOffset++], ty + yPoints[yOffset++]);
                    for (int i = 1; i < nPoints; ++i) {
                        CoreGraphics.CGContextAddLineToPoint(context, tx + xPoints[xOffset++], ty + yPoints[yOffset++]);
                    }
                    CoreGraphics.CGContextClosePath(context);
                    CoreGraphics.CGContextSetFillColorWithColor(context, Graphics.getColor(argbColor).CGColor());
                    CoreGraphics.CGContextFillPath(context);
                }
            }

            @Override
            public void setARGBColor(int rgb) {
                UIColor color = Graphics.getColor(rgb);
                CoreGraphics.CGContextSetStrokeColorWithColor(g.getContext(), color.CGColor());
                CoreGraphics.CGContextSetFillColorWithColor(g.getContext(), color.CGColor());
            }
        };
    }
}
