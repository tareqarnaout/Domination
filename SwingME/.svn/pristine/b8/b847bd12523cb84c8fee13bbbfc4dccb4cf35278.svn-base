package com.nokia.mid.ui;

import android.graphics.Paint;
import android.graphics.Path;
import javax.microedition.lcdui.Graphics;

public class DirectUtils {

    public static DirectGraphics getDirectGraphics(final Graphics g) {
        return new DirectGraphics() {

            @Override
            public void fillPolygon(int[] xPoints, int xOffset, int[] yPoints, int yOffset, int nPoints, int argbColor) {

                int tx = g.getTranslateX();
                int ty = g.getTranslateY();

                Path path = new Path();

                path.moveTo( tx + xPoints[xOffset++], ty + yPoints[yOffset++]);
                for (int c=1;c<nPoints;c++) {
                    path.lineTo( tx + xPoints[xOffset++], ty + yPoints[yOffset++]);
                }
                path.close();

                Paint paint = new Paint();
                paint.setColor(argbColor);
                paint.setStyle(Paint.Style.FILL);

                g.getCanvas().drawPath(path, paint);
            }

            @Override
            public void setARGBColor(int rgb) {
                g.getPaint().setColor(rgb);
            }
        };
    }
}
