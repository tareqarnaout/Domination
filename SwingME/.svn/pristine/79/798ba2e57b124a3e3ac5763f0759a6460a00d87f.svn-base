package net.yura.mobile.gui.border;

import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.Graphics2D;
import net.yura.mobile.gui.components.Component;
import net.yura.mobile.gui.plaf.Style;

public class EdgeToEdgeBorder implements Border {

    private final Border border;
    private Style style; // for dynamic borders that can change based on component state

    public EdgeToEdgeBorder(Border border) {
        this.border = border;
        style = null;
    }

    public EdgeToEdgeBorder(int color) {
        border = createFromColor(color);
        style = null;
    }

    public EdgeToEdgeBorder(Style style) {
        this.style = style;
        border = null;
    }

    public void updateUI(Style style) {
        if (border == null) { // only if this is a dynamic border
            this.style = style;
        }
    }

    private static Border createFromColor(int color) {
        MatteBorder tint = new MatteBorder(0, 0, 0, 0, color);
        tint.paintCenter = true;
        return tint;
    }

    public void paintBorder(Component cmpnt, Graphics2D g, int w, int h) {

        DesktopPane dp = cmpnt.getDesktopPane();
        int xOnScreen = cmpnt.getXOnScreen() - getLeft();
        int yOnScreen = cmpnt.getYOnScreen() - getTop();
        int rOnScreen = xOnScreen + w + getLeft() + getRight();
        int bOnScreen = yOnScreen + h + getTop() + getBottom();

        int startX = 0;
        if (xOnScreen == 0) { // fillLeft
            int safeAreaLeft = DesktopPane.getIntProperty("safeArea.left", 0);
            if (safeAreaLeft > 0) {
                startX = - safeAreaLeft;
            }
        }
        int startY = 0;
        if (yOnScreen == 0) { // fillTop
            int safeAreaTop = DesktopPane.getIntProperty("safeArea.top", 0);
            if (safeAreaTop > 0) {
                startY = - safeAreaTop;
            }
        }
        int width = w;
        if (rOnScreen == dp.getWidth()) { // fillRight
            int safeAreaRight = DesktopPane.getIntProperty("safeArea.right", 0);
            if (safeAreaRight > 0) {
                width = w + safeAreaRight;
            }
        }

        int height = h;
        if (bOnScreen == dp.getHeight()) { // fillBottom
            int safeAreaBottom = DesktopPane.getIntProperty("safeArea.bottom", 0);
            if (safeAreaBottom > 0) {
                height = h + safeAreaBottom;
            }
        }

        g.translate(startX, startY);
        getBorder(cmpnt.getCurrentState()).paintBorder(cmpnt, g, width - startX, height - startY);
        g.translate(-startX, -startY);

        // for debugging:
        //g.setColor(0xFFFF0000);
        //g.drawRect(startX, startY, width-1, height-1);
    }

    private Border getBorder(int state) {
        if (border != null) {
            return border;
        }
        Border themeBorder = style.getBorder(state);
        if (themeBorder != null) {
            return themeBorder;
        }
        int themeBackground = style.getBackground(state);
        if (themeBackground != Style.NO_COLOR) {
            return createFromColor(themeBackground);
        }
        return Component.empty;
    }

    public int getTop() {
        return getBorder(Style.ALL).getTop();
    }

    public int getBottom() {
        return getBorder(Style.ALL).getBottom();
    }

    public int getRight() {
        return getBorder(Style.ALL).getRight();
    }

    public int getLeft() {
        return getBorder(Style.ALL).getLeft();
    }

    public boolean isBorderOpaque() {
        return getBorder(Style.ALL).isBorderOpaque();
    }
}
