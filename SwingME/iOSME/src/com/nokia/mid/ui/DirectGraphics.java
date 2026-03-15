package com.nokia.mid.ui;

/**
 * this is a interface in other libs, so needs to still be an interface or it will not run correctly
 */
public interface DirectGraphics {

    void fillPolygon(int[] xPoints, int xOffset, int[] yPoints, int yOffset, int nPoints, int argbColor);
    void setARGBColor(int rgb);
}
