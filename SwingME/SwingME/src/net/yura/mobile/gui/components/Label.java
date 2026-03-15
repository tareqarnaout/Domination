/*
 *  This file is part of 'yura.net Swing ME'.
 *
 *  'yura.net Swing ME' is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  'yura.net Swing ME' is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with 'yura.net Swing ME'. If not, see <http://www.gnu.org/licenses/>.
 */

package net.yura.mobile.gui.components;

import javax.microedition.lcdui.Graphics;
import net.yura.mobile.gui.Font;
import net.yura.mobile.gui.Graphics2D;
import net.yura.mobile.gui.Icon;
import net.yura.mobile.gui.border.Border;
import net.yura.mobile.gui.layout.XULLoader;
import net.yura.mobile.gui.plaf.Style;
import net.yura.mobile.util.Option;

/**
 * @author Yura Mamyrin
 * @see javax.swing.JLabel
 */
public class Label extends Component {

	public static String extension = "...";

	protected Font font;

	protected String string;
	protected Icon icon;
	protected int padding = XULLoader.adjustSizeToDensity(2);
	protected int gap = XULLoader.adjustSizeToDensity(2);

        protected int alignment;
        protected int textPosition;

        /**
         * @see javax.swing.JLabel#JLabel() JLabel.JLabel
         */
        public Label() {
            this((String)null);
        }

        /**
         * @param text The text to be displayed by the label
         * @see javax.swing.JLabel#JLabel(java.lang.String) JLabel.JLabel
         */
	public Label(String text) {
                // swing will set a empty string as the value if you pass in null to the constructor
                // but if u call setText(null) then the text will be null, (getText() will return null)
                // but it will still display as a empty string)
                // in J2SE Swing this does NOT call setText(), so here it does not either!
		string = text==null?"":text;

                alignment = Graphics.VCENTER | Graphics.LEFT;

                textPosition = Graphics.VCENTER | Graphics.RIGHT;

                // hack we HAVE to call update UI again here (constructor of Component already calls it)
                // as otherwise theme settings for gap and padding that are called in the constructor of Component
                // will get overridden by the constructor of this class, as it is called AFTER constructor of Component
                updateUI();
	}

        /**
         * @param icon The image to be displayed by the label
         * @see javax.swing.JLabel#JLabel(javax.swing.Icon) JLabel.JLabel
         */
	public Label(Icon icon) {
		this();
                setIcon(icon);
		setHorizontalAlignment(Graphics.HCENTER);
	}

        /**
         * @param text The text to be displayed by the label
         * @param icon The image to be displayed by the label
         * @see javax.swing.JLabel#JLabel(java.lang.String, javax.swing.Icon, int) JLabel.JLabel
         */
        public Label(String text,Icon icon) {
                this(text);
                setIcon(icon);
        }

        protected String getDefaultName() {
            return "Label";
        }

        protected boolean getDefaultEnabled() {
            return false;
        }

        /**
         * @see TextComponent#setMargin(int)
         * @see javax.swing.AbstractButton#setMargin(java.awt.Insets) AbstractButton.setMargin
         */
        public void setMargin(int padding) {
            this.padding = padding;
        }

        /**
         * @return The padding of the label
         * @see TextComponent#getMargin()
         * @see javax.swing.AbstractButton#getMargin() AbstractButton.getMargin
         */
        public int getMargin() {
            return padding;
        }

        /**
         * @param a The text of the label
         * @see javax.swing.JLabel#setText(java.lang.String) JLabel.setText
         */
	public void setText(String a) {
            String oldValue = string;
            string = a;
            // this is taken from real Swing
            if (string == null || oldValue == null || !string.equals(oldValue)) {
                repaint();
            }
	}

        public void setValue(Object obj) {

            String drawString=null;
            Icon image=null;
            String tip=null;

            if (obj instanceof Option) {
                Option option = ((Option)obj);
                drawString = option.getValue();
                image = option.getIcon();
                tip = option.getToolTip();
            }
            else if (obj!=null) {
                drawString = String.valueOf(obj);
            }

//            if (drawString!=null) {
//                int a = getCombinedWidth(drawString, image!=null?image.getWidth():0);
//                int w = getMaxTextWidth();
//
//                if (a > w) {
//                    int maxCharacters = Math.min((w/getFont().getWidth('0')),drawString.length());
//                    drawString = drawString.substring(0, maxCharacters) + extension;
//                }
//            }

            // calling setText causes thing like spinner that throw in the setText to stop working
            setText(drawString); // dont want to recalc everything twice
            setIcon(image);
            setToolTipText(tip);
        }
        
        /**
         * @return The text of the label
         * @see javax.swing.JLabel#getText() JLabel.getText
         */
        public String getText() {
		return string;
	}

        /**
         * @return The font of the label
         * @see java.awt.Component#getFont() Component.getFont
         */
	public Font getFont() {
		return font;
	}

        /**
         * @param font The font of the label
         * @see javax.swing.JComponent#setFont(java.awt.Font) JComponent.setFont
         */
	public void setFont(Font font) {
		this.font = font;
	}

        /**
         * @return The icon of the label
         * @see javax.swing.JLabel#getIcon() JLabel.getIcon
         */
	public Icon getIcon() {
            if (icon!=null) {
		return icon;
            }
            return (Icon) theme.getProperty("icon", Style.ALL);
	}

        /**
         * @param icon The icon of the label
         * @see javax.swing.JLabel#setIcon(javax.swing.Icon) JLabel.setIcon
         */
	public void setIcon(Icon icon) {
            Icon oldValue = this.icon;
            this.icon = icon;
            // this is taken from real Swing
            if (this.icon != oldValue) {
                repaint();
            }
	}

	/**
         * @param a One of the following constants defined in Graphics: LEFT, HCENTER, RIGHT (the default)
         * @see javax.swing.JLabel#setHorizontalTextPosition(int) JLabel.setHorizontalTextPosition
         */
	public void setHorizontalTextPosition(int a) {
		textPosition = getVerticalTextPosition() | a;
	}

        /**
         * @param a One of the following constants defined in Graphics: TOP, VCENTER (the default), or BOTTOM
         * @see javax.swing.JLabel#setVerticalTextPosition(int) JLabel.setVerticalTextPosition
         */
	public void setVerticalTextPosition(int a) {
		textPosition = a | getHorizontalTextPosition();
	}

        /**
         * @param a One of the following constants defined in Graphics: LEFT (the default for text-only labels), HCENTER (the default for image-only labels), RIGHT
         * @see javax.swing.JLabel#setHorizontalAlignment(int) JLabel.setHorizontalAlignment
         */
        public void setHorizontalAlignment(int a) {
            alignment = getVerticalAlignment() | a;
        }

        /**
         * @param a One of the following constants defined in Graphics: TOP, VCENTER (the default), or BOTTOM
         * @see javax.swing.JLabel#setVerticalAlignment(int) JLabel.setVerticalAlignment
         */
        public void setVerticalAlignment(int a) {
            alignment = a | getHorizontalAlignment();
        }

        /**
         * @param iconTextGap The gap, default is 2
         * @see javax.swing.JLabel#setIconTextGap(int) JLabel.setIconTextGap
         */
        public void setIconTextGap(int iconTextGap) {
            gap = iconTextGap;
        }

        /**
         * @see javax.swing.JLabel#getHorizontalTextPosition() JLabel.getHorizontalTextPosition
         */
        public int getHorizontalTextPosition() {
            return ((textPosition&Graphics.LEFT)!=0?Graphics.LEFT:((textPosition&Graphics.RIGHT)!=0?Graphics.RIGHT:Graphics.HCENTER));
        }

        /**
         * @see javax.swing.JLabel#getVerticalTextPosition() JLabel.getVerticalTextPosition
         */
        public int getVerticalTextPosition() {
            return ((textPosition&Graphics.TOP)!=0?Graphics.TOP:((textPosition&Graphics.BOTTOM)!=0?Graphics.BOTTOM:Graphics.VCENTER));
        }

        /**
         * @see javax.swing.JLabel#getHorizontalAlignment() JLabel.getHorizontalAlignment
         */
        public int getHorizontalAlignment() {
            return ((alignment&Graphics.LEFT)!=0?Graphics.LEFT:((alignment&Graphics.RIGHT)!=0?Graphics.RIGHT:Graphics.HCENTER));
        }

        /**
         * @see javax.swing.JLabel#getVerticalAlignment() JLabel.getVerticalAlignment
         */
        public int getVerticalAlignment() {
            return ((alignment&Graphics.TOP)!=0?Graphics.TOP:((alignment&Graphics.BOTTOM)!=0?Graphics.BOTTOM:Graphics.VCENTER));
        }

	protected void workoutMinimumSize() {

            int w = getCombinedWidth(getTextWidth(string), getIconWidth(getIcon()));
            int h = getCombinedHeight(getTextHeight(string), getIconHeight(getIcon()));

		if (w==0 && h==0) {
			width=0;
			height=0;
		}
		else {
                    width = w + (padding * 2);
                    height = h + (padding * 2);

                    int max = getMaxWidth();
                    if (width > max) {
                        width = max;
                    }
		}
	}

        /**
         * @see javax.swing.JComponent#getMaximumSize() JComponent.getMaximumSize
         */
        public int getMaxWidth() {
            // if the width has not been set yet
            // we will assume as can take the default amount
            Border b = getInsets();
            int maxw = getDesktopPane().getWidth();
            // check just in case we are creating some UI before we know the full size
            // e.g. OptionPane opens with a message during construction
            if (maxw > 0) {
                int resonableTextLength = maxw - (b.getLeft() + b.getRight());
                int minimumIconWidth = getIconWidth(getIcon()) + padding * 2;
                return Math.max(resonableTextLength, minimumIconWidth);
            }
            return Integer.MAX_VALUE;
        }

        protected int getCombinedWidth(int textWidth, int iconWidth) {
		if ((textPosition & Graphics.HCENTER) != 0) {
			if (iconWidth<=0 && font == null) return 0;
			if (iconWidth>0) {
				return (iconWidth > textWidth) ? iconWidth : textWidth;
			}
                }
		else {
			if (iconWidth>0) {
                            textWidth = (textWidth == 0 ? 0 : gap) + textWidth + iconWidth;
                        }
                }
                return textWidth;
        }

        protected int getCombinedHeight(int textHeight, int iconHeight) {

            // how to work out height based on Text Position
            //  M=Max S=Sum

            //    M--S--M
            //    M--M--M
            //    M--S--M

		if ((textPosition & Graphics.VCENTER)!= 0 || ((textPosition & Graphics.RIGHT)!= 0) || ((textPosition & Graphics.LEFT)!= 0) ) {
			if (iconHeight<=0 && font == null) return 0;
			if (iconHeight>0) {
				return (iconHeight > textHeight)?iconHeight:textHeight;
			}
                }
                else { // only add if HCENTER AND (TOP OR BOTTOM)
			if (iconHeight>0) {
                            textHeight=    ((textHeight==0)?0:gap)     +textHeight+iconHeight;
                        }
                }
                return textHeight;
        }

        protected int getIconWidth(Icon icon) {
            return icon == null ? 0 : icon.getIconWidth();
        }

        protected int getIconHeight(Icon icon) {
            return icon == null ? 0 : icon.getIconHeight();
        }

        protected int getTextWidth(String string) {
            // when you draw, null or empty string are the same thing
            return (font == null || string == null || "".equals(string)) ? 0 : font.getWidth(string);
        }

        protected int getTextHeight(String string) {
            // when you draw, null or empty string are the same thing
            return (font == null || string == null || "".equals(string)) ? 0 : font.getHeight();
        }

	public void paintComponent(Graphics2D g) {
		int x = padding;
		int y = padding;
                int textWidth = getTextWidth(string);
                int iconWidth = getIconWidth(getIcon());

                int textHeight = getTextHeight(string);
                int iconHeight = getIconHeight(getIcon());

		int combinedWidth = getCombinedWidth(textWidth, iconWidth);
                int combinedHeight = getCombinedHeight(textHeight, iconHeight);

                int availableTextWidth = textWidth;
                // if we do not fit into the space available, set combinedWidth to the maximum available
                if (availableTextWidth > 0 && combinedWidth > width - (padding * 2)) {
                    combinedWidth = width - (padding * 2);
                    availableTextWidth = ((((textPosition & Graphics.HCENTER) == 0) && iconWidth > 0) ? (combinedWidth - iconWidth - gap) : combinedWidth);
                }

		if ((alignment & Graphics.HCENTER) != 0) {
			x = (width - combinedWidth)/2;
		}
		else if ((alignment & Graphics.RIGHT) != 0) {
			x = (width - combinedWidth) -padding;
		}

		if ((alignment & Graphics.VCENTER) != 0) {
			y = (height - combinedHeight)/2;
		}
		else if ((alignment & Graphics.BOTTOM) != 0) {
			y = (height - combinedHeight) -padding;
		}

		if (iconWidth > 0) {
			int ix=x;
			int iy=y;

			if ((textPosition & Graphics.HCENTER) != 0) {
				ix = x + (combinedWidth - iconWidth)/2;
			}
			else if ((textPosition & Graphics.LEFT) != 0 && availableTextWidth > 0) {
				ix = x + availableTextWidth + gap;
			}

			if ((textPosition & Graphics.VCENTER) != 0 || (textPosition & Graphics.RIGHT) != 0 || (textPosition & Graphics.LEFT) != 0 ) {
				iy = y + (combinedHeight - iconHeight)/2;
			}
			else if ((textPosition & Graphics.TOP) != 0 && availableTextWidth > 0) {
				iy = y + textHeight + gap;
			}

			paintIcon(g, ix, iy);
		}

                if (availableTextWidth > 0) {
                    int tx = x;
                    int ty = y;

                    if ((textPosition & Graphics.HCENTER) != 0) {
                        tx = x + (combinedWidth - availableTextWidth) / 2;
                    }
                    else if ((textPosition & Graphics.RIGHT) != 0 && iconWidth > 0) {
                        tx = x + iconWidth + gap;
                    }

                    if ((textPosition & Graphics.VCENTER) != 0) {
                        ty = y + (combinedHeight - textHeight) / 2;
                    }
                    else if ((textPosition & Graphics.BOTTOM) != 0 && iconWidth > 0) {
                        ty = y + combinedHeight - textHeight;
                    }

                    paintText(g, tx, ty, textWidth, availableTextWidth);
                }
	}

        protected void paintIcon(Graphics2D g, int x, int y) {
            getIcon().paintIcon(this, g, x, y);
        }

        protected void paintText(Graphics2D g, int x, int y, int textWidth, int availableTextWidth) {
            String drawString = string;

            // if we do not fit into the space available, truncate the text and add ellipsis
            if (textWidth > availableTextWidth) {
                int w = availableTextWidth - font.getWidth(extension);
                int a = TextArea.searchStringCharOffset(drawString, font, w);
                drawString = drawString.substring(0, a) + extension;
            }

            g.setColor(getForeground());
            g.setFont(font);
            g.drawString(drawString, x, y);
        }

        public void updateUI() {
            super.updateUI();
            font = theme.getFont(Style.ALL);
            Integer iconTextGap = (Integer)theme.getProperty("iconTextGap", Style.ALL);
            if (iconTextGap != null) {
                gap = iconTextGap.intValue();
            }
            // Swing synth: <property key="Button.margin" type="insets" value="0 10 0 10"/>
            Integer margin = (Integer)theme.getProperty("margin", Style.ALL);
            if (margin != null) {
                padding = margin.intValue();
            }
        }

        //#mdebug debug
	public String toString() {
            return super.toString() +"("+string+")";
        }
        //#enddebug
}
