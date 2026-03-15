package javax.microedition.lcdui;

import java.util.Hashtable;
import java.util.Map;
import apple.corefoundation.struct.CGSize;
import apple.foundation.NSDictionary;
import apple.foundation.NSMutableString;
import apple.uikit.UIFont;
import apple.uikit.UIFontDescriptor;
import apple.uikit.c.UIKit;
import apple.uikit.enums.UIFontDescriptorSymbolicTraits;

public final class Font {
	public static final int STYLE_PLAIN = 0;
	public static final int STYLE_BOLD = 1;
	public static final int STYLE_ITALIC = 2;
	public static final int STYLE_UNDERLINED = 4;

	public static final int SIZE_SMALL = 8;
	public static final int SIZE_MEDIUM = 0;
	public static final int SIZE_LARGE = 16;

	public static final int FACE_SYSTEM = 0;
	public static final int FACE_MONOSPACE = 32;
	public static final int FACE_PROPORTIONAL = 64;

	public static final int FONT_STATIC_TEXT = 0;
	public static final int FONT_INPUT_TEXT = 1;

	private static final Font DEFAULT_FONT = new Font(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_MEDIUM);

	private static Font[] fontsBySpecifier = { DEFAULT_FONT, DEFAULT_FONT };

	private static Map<String, Font> fonts = new Hashtable();

	private int face;

	private int style;

	private int size;

	private int baselinePosition = -1;

	private int height = -1;

	final UIFont font;

	/**
	 * NOTE: We support negative sizes, meaning literal font sizes.
	 */
	private Font(int face, int style, int size) {
		if ((face != FACE_SYSTEM) && (face != FACE_MONOSPACE) && (face != FACE_PROPORTIONAL)) {
			throw new IllegalArgumentException();
		}
		if (size >= 0 && size != SIZE_SMALL && size != SIZE_MEDIUM && size != SIZE_LARGE) {
			throw new IllegalArgumentException("size: "+size);
		}

		this.style = style;

		if (!(isPlain() || isBold() || isItalic() || isUnderlined())) {
			throw new IllegalArgumentException();
		}

		this.face = face;
		this.size = size;

		// these sizes change if the user puts the font up
		// more info https://developer.apple.com/design/human-interface-guidelines/foundations/typography/
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleCaption2()).pointSize() = 11
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleCaption1()).pointSize() = 12
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleFootnote()).pointSize() = 13
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleSubheadline()).pointSize() = 15
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleCallout()).pointSize() = 16
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleBody()).pointSize() = 17
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleHeadline()).pointSize() = 17
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleTitle3()).pointSize() = 20
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleTitle2()).pointSize() = 22
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleTitle1()).pointSize() = 28
		// UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleLargeTitle()).pointSize() = 34

		// these sizes seem to always stay the same
		// UIFont.smallSystemFontSize() = 12
		// UIFont.systemFontSize() = 14
		// UIFont.labelFontSize() = 17
		// UIFont.buttonFontSize() = 18

		double fontSize;
		switch (size) {
			case SIZE_SMALL: // 12d
				fontSize = UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleCaption1()).pointSize();
				break;
			case SIZE_MEDIUM: // 17d;
				fontSize = UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleBody()).pointSize();
				break;
			case SIZE_LARGE: // 22d
				fontSize = UIFont.preferredFontForTextStyle(UIKit.UIFontTextStyleTitle2()).pointSize();
				break;
			default:
				fontSize = - size;
				break;
		}

		if (isBold() && isItalic()) {
			UIFontDescriptor fontDescriptor = DEFAULT_FONT.font.fontDescriptor();
			if (face == FACE_MONOSPACE) {
				fontDescriptor = fontDescriptor.fontDescriptorWithSymbolicTraits(UIFontDescriptorSymbolicTraits.TraitBold | UIFontDescriptorSymbolicTraits.TraitItalic | UIFontDescriptorSymbolicTraits.TraitMonoSpace);
			}
			else {
				fontDescriptor = fontDescriptor.fontDescriptorWithSymbolicTraits(UIFontDescriptorSymbolicTraits.TraitBold | UIFontDescriptorSymbolicTraits.TraitItalic);
			}
			font = UIFont.fontWithDescriptorSize(fontDescriptor, fontSize);
		}
		else if (isItalic()) {
			if (face == FACE_MONOSPACE) {
				UIFontDescriptor fontDescriptor = DEFAULT_FONT.font.fontDescriptor();
				fontDescriptor = fontDescriptor.fontDescriptorWithSymbolicTraits(UIFontDescriptorSymbolicTraits.TraitItalic | UIFontDescriptorSymbolicTraits.TraitMonoSpace);
				font = UIFont.fontWithDescriptorSize(fontDescriptor, fontSize);
			}
			else {
				font = UIFont.italicSystemFontOfSize(fontSize);
			}
		}
		else { // Bold or normal
			double weight;
			if (isBold()) {
				weight = UIKit.UIFontWeightBold();
			}
			else {
				weight = UIKit.UIFontWeightRegular();
			}

			if (face == FACE_MONOSPACE) {
				font = UIFont.monospacedSystemFontOfSizeWeight(fontSize, weight);
			}
			else {
				font = UIFont.systemFontOfSizeWeight(fontSize, weight);
			}
		}
	}

	public static Font getDefaultFont() {
		return DEFAULT_FONT;
	}

	public static Font getFont(int specifier) {
		if (specifier != Font.FONT_INPUT_TEXT && specifier != Font.FONT_STATIC_TEXT) {
			throw new IllegalArgumentException("Bad specifier");
		}
		return fontsBySpecifier[specifier];
	}

	public static Font getFont(int face, int style, int size) {
		String key = "st" + style + "sz" + size + "fc" + face;
		Font result = (Font) fonts.get(key);
		if (result == null) {
			result = new Font(face, style, size);
			fonts.put(key, result);
		}
		return result;
	}

	public int getStyle() {
		return style;
	}

	public int getSize() {
		return size;
	}

	public int getFace() {
		return face;
	}

	public boolean isPlain() {
		return (style == STYLE_PLAIN) ;
	}

	public boolean isBold() {
		return ((style & STYLE_BOLD) != 0);
	}

	public boolean isItalic() {
		return ((style & STYLE_ITALIC) != 0);
	}

	public boolean isUnderlined() {
		return ((style & STYLE_UNDERLINED) != 0);
	}

	public int getHeight() {
		if (height == -1) {
			height = (int)font.lineHeight();
		}
		return height;
	}

	public int getBaselinePosition() {
		if (baselinePosition == -1) {
			baselinePosition = - (int)font.ascender();
		}
		return baselinePosition;
	}

	public int charWidth(char ch) {
		return stringWidth(String.valueOf(ch));
	}

	public int charsWidth(char[] ch, int offset, int length) {
		if (ch == null) {
		    throw new NullPointerException();
		}

		return stringWidth(new String(ch, offset, length));
	}

	private static final ThreadLocal<NSMutableString> nsStrings = new ThreadLocal<NSMutableString>() {
		@Override
		protected NSMutableString initialValue() {
			return NSMutableString.string();
		}
	};

	public int stringWidth(String str) {
		if (str == null) {
			throw new NullPointerException();
		}
		if ("".equals(str)) {
			return 0;
		}

		//apple.foundation.NSString nsString = net.yura.ios.iOSUtil.toNSString(str);
		NSMutableString nsString = nsStrings.get();
		nsString.setString(str);
		CGSize size = nsString.sizeWithAttributes(getAsNSDictionary()); // sizeWithFont is deprecated
                return (int) size.width();
	}

	private NSDictionary<String, ?> nsDictionary;
	public NSDictionary<String, ?> getAsNSDictionary() {
		if (nsDictionary == null) {
		    nsDictionary = (NSDictionary<String, ?>)NSDictionary.dictionaryWithObjectForKey(font, UIKit.NSFontAttributeName());
		}
		return nsDictionary;
	}

	public int substringWidth(String str, int offset, int len) {
		return stringWidth(str.substring(offset, offset + len));
	}

	public int hashCode() {
		return style + size + face;
	}
}
