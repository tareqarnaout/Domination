package net.yura.ios.plaf;

import net.yura.ios.iOSUtil;
import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.Icon;
import net.yura.mobile.gui.border.Border;
import net.yura.mobile.gui.border.EmptyBorder;
import net.yura.mobile.gui.border.MatteBorder;
import net.yura.mobile.gui.plaf.Style;
import net.yura.mobile.gui.plaf.SynthLookAndFeel;
import net.yura.mobile.io.FileUtil;
import java.io.InputStream;
import javax.microedition.lcdui.Image;
import apple.foundation.NSBundle;
import apple.uikit.UIButton;
import apple.uikit.UIColor;
import apple.uikit.UIDevice;
import apple.uikit.UIImage;
import apple.uikit.enums.UIImageResizingMode;
import apple.uikit.enums.UIUserInterfaceIdiom;
import apple.uikit.struct.UIEdgeInsets;

public class IOSLookAndFeel extends SynthLookAndFeel {

    @Override
    protected Border getBorder(String path) {
        Border ninePatch = super.getBorder(path);
        return convertBorder(ninePatch);
    }

    @Override
    protected Border getBorder(String path, int top, int left, int bottom, int right, int t, int l, int b, int r, boolean back, int color) {
        Border border = super.getBorder(path, top, left, bottom, right, t, l, b, r, back, color);
        return convertBorder(border);
    }

    private Border convertBorder(Border border) {
        if (border instanceof MatteBorder) {
            MatteBorder ninePatch = (MatteBorder) border;
            UIImage orgImg = ninePatch.getTileIcon().getImage().getUIImage();
            // TODO what if 'ninePatch.back' (draw center background) is false?
            int[] insets = ninePatch.getImageEdgeInsets();
            UIImage borderImg = orgImg.resizableImageWithCapInsetsResizingMode(new UIEdgeInsets(insets[0], insets[1], insets[2], insets[3]), UIImageResizingMode.Stretch);
            return new IOSBorder(borderImg, ninePatch.getTop(), ninePatch.getLeft(), ninePatch.getBottom(), ninePatch.getRight());
        }
        return border;
    }

    public IOSLookAndFeel() {
        InputStream data = SynthLookAndFeel.class.getResourceAsStream("/iOS_theme.xml");
        try {
            load(data);
        }
        catch (Exception ex) {
            throw new IllegalStateException("can't find synth file 'iOS_theme.xml' for ios theme", ex);
        }
        finally {
            FileUtil.close(data);
        }

        //UIImage info = UIImage.systemImageNamed("info"); // info.circle info.circle.fill
        //UIImage questionmark = UIImage.systemImageNamed("questionmark"); // questionmark.circle questionmark.circle.fill
        //UIImage exclamationmark = UIImage.systemImageNamed("exclamationmark"); // exclamationmark.circle exclamationmark.circle.fill

        //chevron.backward chevron.forward

        Style checkBoxRenderer = makeStyleFor("CheckBoxRenderer");
        UIColor fileChooserIconColor = UIColor.blackColor();

        Icon folderIcon = getSystemImage("folder", fileChooserIconColor); // folder.fill
        if (folderIcon != null) checkBoxRenderer.addProperty(folderIcon, "folderIcon", Style.ALL);

        Icon imageIcon = getSystemImage("photo", fileChooserIconColor); // photo.fill
        if (imageIcon != null) checkBoxRenderer.addProperty(imageIcon, "imageIcon", Style.ALL);

        Icon soundIcon = getSystemImage("speaker", fileChooserIconColor); // hifispeaker.fill speaker.fill
        if (soundIcon != null) checkBoxRenderer.addProperty(soundIcon, "soundIcon", Style.ALL);

        Icon videoIcon = getSystemImage("video", fileChooserIconColor); // film.fill video.fill
        if (videoIcon != null) checkBoxRenderer.addProperty(videoIcon, "videoIcon", Style.ALL);

        Icon unknownIcon = getSystemImage("doc", fileChooserIconColor); // doc.fill
        if (unknownIcon != null) checkBoxRenderer.addProperty(unknownIcon, "unknownIcon", Style.ALL);

        setStyleFor("CheckBoxRenderer", checkBoxRenderer);

        Style menuItem = makeStyleFor("MenuItem");
        Icon arrow = getSystemImage("chevron.right", null);
        if (arrow != null) menuItem.addProperty(arrow, "arrow", Style.ALL);
        setStyleFor("MenuItem", menuItem);


        Style spinner = makeStyleFor("Spinner");
        spinner.addBorder(new EmptyBorder(0, 20, 0, 20), Style.ALL);
        UIColor blue = UIColor.systemBlueColor();
        UIColor gray = UIColor.systemGrayColor();
        Icon iconLeft = getSystemImage("minus.square.fill", null);
        Icon iconRight = getSystemImage("plus.square.fill", null);
        if (iconLeft != null) spinner.addProperty(iconLeft, "iconLeft", Style.ALL);
        if (iconRight != null) spinner.addProperty(iconRight, "iconRight", Style.ALL);
        iconLeft = getSystemImage("minus.square.fill", blue);
        iconRight = getSystemImage("plus.square.fill", blue);
        if (iconLeft != null) spinner.addProperty(iconLeft, "iconLeft", Style.SELECTED);
        if (iconRight != null) spinner.addProperty(iconRight, "iconRight", Style.SELECTED);
        //spinner.addProperty(getSystemImage("minus.square.fill", gray), "iconLeft", Style.DISABLED);
        //spinner.addProperty(getSystemImage("plus.square.fill", gray), "iconRight", Style.DISABLED);
        setStyleFor("Spinner", spinner);


        //NSBundle bundle = NSBundle.bundleWithIdentifier("com.apple.UIKit");
        NSBundle bundle = NSBundle.bundleForClass(org.moe.natj.objc.Class.fromJavaClass(UIButton.class));
        // bundle.preferredLocalizations(); // "English" on old devices and "en" on new devices

        if (iOSUtil.MAIN_BUNDLE.localizations().size() <= 1) {
            // for this to work, you need to create a folder xx.lproj for each locale in the project and add a empty Localizable.strings
            System.out.println("WARN SwingME L&F iOS localized text only works if you add a xx.lproj with a empty Localizable.strings for each language");
        }

        setLocalizedString(bundle, "cancelText", "Cancel");
        setLocalizedString(bundle, "okText", "OK");
        setLocalizedString(bundle, "clearText", "Clear");
        setLocalizedString(bundle, "selectText", "Select");
        //setLocalizedString(bundle, "menuText", "Menu");
        //setLocalizedString(bundle, "showText", "Show");
        //setLocalizedString(bundle, "allText", "All");
        //setLocalizedString(bundle, "newText", "New");
        //setLocalizedString(bundle, "viewText", "View");
        //setLocalizedString(bundle, "listText", "List");
        //setLocalizedString(bundle, "gridText", "Grid");
        setLocalizedString(bundle, "backText", "Back");
        //setLocalizedString(bundle, "closeText", "Close");
        //setLocalizedString(bundle, "exitText", "Exit");
        //setLocalizedString(bundle, "yesText", "Yes");
        setLocalizedString(bundle, "noText", "No");
        // the clipboard
        setLocalizedString(bundle, "cutText", "Cut");
        setLocalizedString(bundle, "copyText", "Copy");
        setLocalizedString(bundle, "pasteText", "Paste");
        setLocalizedString(bundle, "deleteText", "Delete");
        setLocalizedString(bundle, "selectAllText", "Select All");

        long userInterfaceIdiom = UIDevice.currentDevice().userInterfaceIdiom();
        DesktopPane.getDesktopPane().VERY_BIG_SCREEN = userInterfaceIdiom == UIUserInterfaceIdiom.Pad || userInterfaceIdiom == UIUserInterfaceIdiom.Mac;
/*
//this does not work at all, its not possible to get the default images from iOS, this only returns nulls
        UISlider slider = UISlider.alloc().init();
        UIImage normalThumb = slider.thumbImageForState(UIControlState.Normal);
        UIImage focusedThumb = slider.thumbImageForState(UIControlState.Focused);
        Style sliderThumb = makeStyleFor("SliderThumb");
        sliderThumb.addBorder(new IOSBorder(normalThumb,0,0,0,0), Style.ALL);
        sliderThumb.addBorder(new IOSBorder(focusedThumb,0,0,0,0), Style.FOCUSED);
        setStyleFor("SliderThumb", sliderThumb);
*/
    }

    /**
     * @see net.yura.mobile.gui.DesktopPane#getDefaultTheme(String)
     */
    private Style makeStyleFor(String name) {
        Style style = getStyle(name);
        if (style != null) {
            return style;
        }
        Style defaultStyle = getStyle("");
        return new Style(defaultStyle);
    }

    /**
     * @see UIImage#systemImageNamedCompatibleWithTraitCollection(String, apple.uikit.UITraitCollection)
     * @see UIImage#systemImageNamedWithConfiguration(String, apple.uikit.UIImageConfiguration)
     */
    private static Icon getSystemImage(String name, UIColor color) {
        UIImage image;
        try {
            image = UIImage.systemImageNamed(name);
        }
        catch (Throwable th) {
            System.out.println("can not find system image: " + name);
            return null;
        }
        if (color != null) {
            image = image.imageWithTintColor(color);
        }
        return new Icon(new Image(image));
    }

    private void setLocalizedString(NSBundle bundle, String swingMeKey, String iosKey) {
        if (bundle != null) {
            String text = bundle.localizedStringForKeyValueTable(iosKey, null, null);
            if (text != null) {
                DesktopPane.put(swingMeKey, text);
            }
        }
    }
}
