package net.yura.android.plaf;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Bitmap.Config;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff.Mode;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.NinePatchDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.ViewConfiguration;
import net.yura.android.AlertOptionPane;
import net.yura.android.AndroidMeActivity;
import net.yura.android.AndroidMeApp;
import net.yura.android.NativeAndroidMenu;
import net.yura.android.NativeAndroidTextField;
import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.Font;
import net.yura.mobile.gui.Icon;
import net.yura.mobile.gui.border.Border;
import net.yura.mobile.gui.border.CompoundBorder;
import net.yura.mobile.gui.border.EdgeToEdgeBorder;
import net.yura.mobile.gui.border.EmptyBorder;
import net.yura.mobile.gui.border.MatteBorder;
import net.yura.mobile.gui.cellrenderer.ListCellRenderer;
import net.yura.mobile.gui.components.Button;
import net.yura.mobile.gui.components.CheckBox;
import net.yura.mobile.gui.components.ComboBox;
import net.yura.mobile.gui.components.OptionPane;
import net.yura.mobile.gui.components.RadioButton;
import net.yura.mobile.gui.components.TextArea;
import net.yura.mobile.gui.components.TextField;
import net.yura.mobile.gui.layout.XULLoader;
import net.yura.mobile.gui.plaf.Style;
import net.yura.mobile.gui.plaf.SynthLookAndFeel;
import javax.microedition.lcdui.Image;

public class AndroidLookAndFeel extends SynthLookAndFeel {

    private final static EmptyBorder EMPTY_BORDER = new EmptyBorder(0,0,0,0);

    @Override
    protected Icon getIcon(String path, int x, int y, int w, int h) {
        Image.ResourceInputStream resimg = Image.getResourceAsStream(path);
        if (resimg!=null) {
            Drawable bitmapDrawable = resimg.getDrawable();
            if (bitmapDrawable!=null) { // this should NEVER be null, but sometimes it is
                if (w!=0 && h !=0) {
                    // TODO maybe can be done better to not need a new bitmap
                    Bitmap bmp = ((BitmapDrawable)bitmapDrawable).getBitmap();
                    int systemDensity = Image.getTargetDensity();
                    int bitmapDensity = bmp.getDensity();
                    if (bitmapDensity == Bitmap.DENSITY_NONE) {
                        System.err.println("WARN no density for image " + path + " (" + bmp.getWidth() + "x" + bmp.getHeight() + ")");
                        bitmapDensity = DisplayMetrics.DENSITY_DEFAULT; // default to make numbers smaller, as less likely to cause a crash
                    }
                    double scale = (double) bitmapDensity / (double) systemDensity;

                    int scaledX = (int) (x * scale);
                    int scaledY = (int) (y * scale);
                    int scaledW = (int) (w * scale);
                    int scaledH = (int) (h * scale);

                    // sometimes the rounding makes the values too big
                    // we cant round down as then they will be too small (absolute width/height of images are rounded up by framework)
                    if (scaledX + scaledW > bmp.getWidth()) {
                        scaledX = bmp.getWidth() - scaledW;
                    }
                    if (scaledY + scaledH > bmp.getHeight()) {
                        scaledY = bmp.getHeight() - scaledH;
                    }

                    bmp = Bitmap.createBitmap(bmp, scaledX, scaledY, scaledW, scaledH);
                    bitmapDrawable = new BitmapDrawable(AndroidMeApp.getContext().getResources(), bmp);
                }
                return new AndroidIcon(bitmapDrawable);
            }
            else {
                System.err.println("getDrawable returned null for "+path+" "+resimg);
            }
        }
        return super.getIcon(path, x, y, w, h);
    }

    @Override
    protected Border getBorder(String path) {
        Image.ResourceInputStream resimg = Image.getResourceAsStream(path);
        if (resimg != null) {
            Drawable d = resimg.getDrawable();
            return new AndroidBorder(d);
        }

        // pure swingme java libs may contain uncompiled 9patch images, we want to be able to load them also
        Image img = createImage(path);
        if (img != null) {
            NinePatchDrawable ninePatch = NinePatchBitmapFactory.createNinePatchDrawable(AndroidMeApp.getContext().getResources(), img.getBitmap());
            return new AndroidBorder(ninePatch);
        }

        return super.getBorder(path);
    }

    public AndroidLookAndFeel() {

        Context ctx = AndroidMeActivity.DEFAULT_ACTIVITY;

        TypedArray a2 = ctx.getTheme().obtainStyledAttributes(new int[]{android.R.attr.colorForeground});
        int colorForeground = a2.getColor(0, Color.MAGENTA);
        a2.recycle();

        a2 = ctx.getTheme().obtainStyledAttributes(new int[]{android.R.attr.textColorSecondary});
        int c2 = a2.getColor(0, Color.MAGENTA);
        a2.recycle();

        a2 = ctx.getTheme().obtainStyledAttributes(new int[]{android.R.attr.textColorTertiary});
        int c3 = a2.getColor(0, Color.MAGENTA);
        a2.recycle();

//        ctx.setTheme(android.R.style.Theme_Black);

        Style defaultStyle = new Style();
        defaultStyle.addFont( new Font(javax.microedition.lcdui.Font.FACE_PROPORTIONAL, javax.microedition.lcdui.Font.STYLE_PLAIN, javax.microedition.lcdui.Font.SIZE_MEDIUM) , Style.ALL);
        //defaultStyle.addForeground(c , Style.ALL);  // can not have a global default as window and dialog have different defaults
        setStyleFor("", defaultStyle);

        Style androidMenuStyle = new Style(defaultStyle);
        androidMenuStyle.addBorder(getBorder(ctx, 0, android.R.drawable.menu_full_frame),Style.ALL);
        setStyleFor("AndroidMenu", androidMenuStyle);

        Style menuStyle = new Style(defaultStyle);
        menuStyle.addBorder(getBorder(ctx, 0, android.R.drawable.menu_frame),Style.ALL);
        setStyleFor("Menu", menuStyle);

        Style menuBarStyle = new Style(defaultStyle);

        Drawable divider = getDrawable(ctx, android.R.style.Widget_ListView_Menu, android.R.attr.divider);
        // some Android roms (MIUI) do not have a horizontal divider
        if (divider!=null) {
            int thickness = divider.getIntrinsicHeight();
            Rect thicknessRect = new Rect(thickness,thickness,0,0);
            //AndroidBorder.setDrawableState(Style.ALL, divider); // we set up the drawable to be able to get its color
            //Border divider = getListDivider(ctx, android.R.style.Widget_ListView_Menu, android.R.attr.divider);
            menuBarStyle.addProperty(new AndroidBorder(divider, thicknessRect), "divider", Style.ALL);
            // TODO we do not know where to get the verticalDivider, so here is a hack to create one.
            menuBarStyle.addProperty(new AndroidBorder(new ColorDrawable( getColorAtCenter(divider) ), thicknessRect), "verticalDivider", Style.ALL);
        }
        setStyleFor("MenuBar", menuBarStyle);



        // on NEXUS S the menus are black, but we never want these, as they make icons not show up
        // so we hard code all menus to be white, and we hard code all menu text to be black
        androidMenuStyle.addBackground(0xFFEEEEEE, Style.ALL);
        menuStyle.addBackground(0xFFEEEEEE, Style.ALL);
        menuBarStyle.addBackground(0xFFEEEEEE, Style.ALL); // as anything on a menubar has black text, we want it to be white where ever it is


        Rect menuRenderExtraPadding = getAdjustedDensityRect(ctx, 8, 8, 8, 8);
        Style menuRendererStyle = new Style(defaultStyle);
        //Border menuBorder = getBorder(ctx, android.R.style.Widget_ListView_Menu, android.R.attr.listSelector, menuRenderExtraPadding);
        //menuRendererStyle.addBorder(menuBorder,Style.ALL);


        // TODO: This is wrong... we should be using android.R.style.Widget_ListView, and then get its android.R.attr.textAppearance.
        // That should map to TextAppearance_Widget_TextView... For some reason, this is not working...
        // setForegroundColor(ctx, menuRendererStyle, android.R.style.TextAppearance_Widget_IconMenu_Item);

        Drawable menuBorder = getDrawable(ctx, android.R.style.Widget_ListView_Menu, android.R.attr.listSelector);
        menuRendererStyle.addBorder(new AndroidBorder(menuBorder, menuRenderExtraPadding),Style.ALL);

        menuBorder.setState( new int[] {android.R.attr.state_window_focused,android.R.attr.state_enabled,android.R.attr.state_focused} );

        //AndroidBorder.setDrawableState(Style.FOCUSED|Style.SELECTED, menuBorder);

        int color = getColorAtCenter(menuBorder);

        // TODO: Could not make it work... hard coded values for light theme.
        menuRendererStyle.addForeground(0xFF000000, Style.ALL);
        menuRendererStyle.addForeground( getTextColorFor(color), Style.SELECTED | Style.FOCUSED);
        menuRendererStyle.addForeground(0xFF808080, Style.DISABLED);
        setStyleFor("MenuRenderer",menuRendererStyle);
//        setStyleFor("MenuItem",menuItemStyle); // for the arrow to work

        // --- List ---

        int[] nonDefaultSwingMeStates = {
                Style.DISABLED,
                Style.DISABLED|Style.FOCUSED,
                Style.DISABLED|Style.SELECTED,
                Style.DISABLED|Style.FOCUSED|Style.SELECTED,
                Style.FOCUSED,
                Style.SELECTED,
                Style.FOCUSED|Style.SELECTED,
        };

        Style listStyle = new Style(defaultStyle);
        setForegroundColor(ctx, listStyle, android.R.style.TextAppearance_Large, ListCellRenderer.class, nonDefaultSwingMeStates); // Has defined in simple_list_item.xml
        setStyleFor("List",listStyle);

        Style tableStyle = new Style(defaultStyle);
        setForegroundColor(ctx, tableStyle, android.R.style.TextAppearance_Large, ListCellRenderer.class, nonDefaultSwingMeStates); // Has defined in simple_list_item.xml
        setStyleFor("Table",tableStyle);

        Style whiteListStyle = new Style(defaultStyle);
        setForegroundColor(ctx, whiteListStyle, android.R.style.TextAppearance_Large, ListCellRenderer.class, nonDefaultSwingMeStates); // Has defined in simple_list_item.xml
        whiteListStyle.addBorder(getBorder(ctx, android.R.style.Widget_ListView_White, android.R.attr.background ),Style.ALL);
        setStyleFor("ListWhite",whiteListStyle);

        Rect listExtraPadding = getAdjustedDensityRect(ctx, 10, 10, 10, 10);
        Border divider2 = getListDivider(ctx, android.R.style.Widget_ListView, android.R.attr.listDivider);

        Style listCellRenderer = new Style(defaultStyle);
        Border mainBorder = getBorder(ctx, android.R.style.Widget_ListView, android.R.attr.listSelector , listExtraPadding);
        listCellRenderer.addBorder(new BorderWithDivider(mainBorder, divider2,false ),Style.ALL);
        setStyleFor("ListRenderer", listCellRenderer);
        setStyleFor("CheckBoxRenderer", listCellRenderer);

        // --- List (No padding) ---
        Style listCellRendererCollapsed = new Style(defaultStyle);
        Border mainBorder2 = getBorder(ctx, android.R.style.Widget_ListView, android.R.attr.listSelector);
        listCellRendererCollapsed.addBorder(new BorderWithDivider(mainBorder2, divider2,true ),Style.ALL);
        setStyleFor("ListRendererCollapsed",listCellRendererCollapsed);


        Style gridCellRendererCollapsed = new Style(defaultStyle);
        gridCellRendererCollapsed.addBorder( getBorder(ctx, android.R.style.Widget_ListView, android.R.attr.listSelector) ,Style.ALL);
        setStyleFor("GridRendererCollapsed",gridCellRendererCollapsed);


        // -- Separator component that can be used anywhere --
        Style separator = new Style(defaultStyle);
        separator.addBorder(divider2,Style.ALL);
        setStyleFor("Separator",separator);


        // com.android.internal.R.style.Theme_Dialog_Alert
        // Dialog
        Style dialogStyle = new Style(defaultStyle);
        Drawable dialog = getDrawable(ctx, 0, android.R.drawable.dialog_frame);
        dialogStyle.addBorder(new AndroidBorder(dialog),Style.ALL);
        dialogStyle.addForeground( getTextColorFor( getColorAtCenter(dialog) ) , Style.ALL);
        setStyleFor("Dialog", dialogStyle);

        Style titleBarStyle = new Style(defaultStyle);

        titleBarStyle.addBorder(getBorder(ctx, 0, android.R.drawable.title_bar),Style.ALL);
        setStyleFor("TitleBar", titleBarStyle);

        // This a non focusable component. Just set Style.ALL
        Style titleBarLabelStyle = new Style(defaultStyle);
        titleBarLabelStyle.addFont( new Font(javax.microedition.lcdui.Font.FACE_PROPORTIONAL, javax.microedition.lcdui.Font.STYLE_PLAIN, javax.microedition.lcdui.Font.SIZE_LARGE) , Style.ALL);
        setForegroundColor(ctx, titleBarLabelStyle, android.R.style.TextAppearance_WindowTitle, null, Style.ALL); // Has defined in alert_dialog.xml
        setStyleFor("TitleBarLabel", titleBarLabelStyle);

        // -- PreferenceSeparator --

        // as preference_category.xml -> theme(Theme.Light)/listSeparatorTextViewStyle -> style/Widget.TextView.ListSeparator.White -> background
        // This a non focusable component. Just set Style.ALL
        Style preferenceSeparatorStyle = new Style(defaultStyle);
        preferenceSeparatorStyle.addFont( new Font(javax.microedition.lcdui.Font.FACE_PROPORTIONAL, javax.microedition.lcdui.Font.STYLE_BOLD, javax.microedition.lcdui.Font.SIZE_SMALL) , Style.ALL);

        // this is a hack to get it to look decent on the sont erricson,
        // as just using the listSeparatorTextViewStyle is not enough
        Rect separatorPadding = getAdjustedDensityRect(ctx, 5, 2, 5, 2);
        Border titlebar = getBorder(ctx, 0, android.R.drawable.title_bar,new Rect(0,0,0,0));
        Border listSeparatorTextViewStyle = getBorder(ctx, android.R.attr.listSeparatorTextViewStyle, android.R.attr.background, separatorPadding);

        preferenceSeparatorStyle.addBorder(new CompoundBorder(titlebar, listSeparatorTextViewStyle),Style.ALL);
        setForegroundColor(ctx, preferenceSeparatorStyle, android.R.attr.listSeparatorTextViewStyle, null,Style.ALL); // Has defined in alert_dialog.xml
        setStyleFor("PreferenceSeparator", preferenceSeparatorStyle);


        int[] allSwingMeStates = {
                0, // nothing, default state
                Style.DISABLED,
                Style.DISABLED|Style.FOCUSED,
                Style.DISABLED|Style.SELECTED,
                Style.DISABLED|Style.FOCUSED|Style.SELECTED,
                Style.FOCUSED,
                Style.SELECTED,
                Style.FOCUSED|Style.SELECTED,
        };

        // --- Button ---
        Style buttonStyle = new Style(defaultStyle);
        Drawable but = getDrawable(ctx, android.R.attr.buttonStyle, android.R.attr.background);
        Rect padding = new Rect(); but.getPadding(padding);
        // we want the buttons bigger then the default padding in Android
        // as in android the default padding is what you get for a muli-line button
        // and with single buttons extra padding is added ontop of the standard padding.
        padding.top = (int) (padding.top*1.6);
        padding.bottom = (int) (padding.bottom*1.4);
        padding.left = (int) (padding.left*1.5);
        padding.right = (int) (padding.right*1.5);
        buttonStyle.addBorder(new AndroidBorder(but, padding),Style.ALL);
        setForegroundColor(ctx, buttonStyle, android.R.style.Widget_Button,Button.class, allSwingMeStates);
        setStyleFor("Button", buttonStyle);

        Drawable btn_circle = getDrawable(ctx, "btn_circle"); // CAN BE NULL!!
        
        Style helpButtonStyle = new Style(defaultStyle);
        Drawable helpDrawable = getDrawable(ctx, 0, android.R.drawable.ic_menu_help);
        Rect padding2 = getAdjustedDensityRect(ctx, 7, 17, 7, 17);
        // the height on circle on
        int w = btn_circle==null?helpDrawable.getIntrinsicWidth():btn_circle.getIntrinsicWidth();
        AndroidIcon helpIcon = new AndroidIcon(helpDrawable, w, w);
        helpButtonStyle.addBorder( new IconBorder(padding2.top,padding2.left,padding2.bottom,padding2.right,helpIcon,null) ,Style.ALL);
        setForegroundColor(ctx, helpButtonStyle, android.R.style.Widget_Button,Button.class, allSwingMeStates);
        setStyleFor("helpButton", helpButtonStyle);


        Style sbuttonStyle = new Style(defaultStyle);
        sbuttonStyle.addBorder(getBorder(ctx, android.R.attr.buttonStyle, android.R.attr.background),Style.ALL);
        setForegroundColor(ctx, sbuttonStyle, android.R.style.Widget_Button,Button.class, allSwingMeStates);
        setStyleFor("SmallButton", sbuttonStyle);

        Style redButtonStyle = new Style(defaultStyle);
        Drawable d = getDrawable(ctx, android.R.attr.buttonStyle, android.R.attr.background);
        d.setColorFilter(0x88FF0000, Mode.SRC_ATOP);
        redButtonStyle.addBorder(new AndroidBorder(d),Style.ALL);
        setForegroundColor(ctx, redButtonStyle, android.R.style.Widget_Button,Button.class, allSwingMeStates);
        setStyleFor("RedButton", redButtonStyle);

        // --- Radio Button ---
        Style radioStyle = new Style(defaultStyle);
        radioStyle.addProperty(createButtonIcon(ctx, android.R.style.Widget_CompoundButton_RadioButton), "icon", Style.ALL);
        // Can't use the border. The border contains (left) padding for the button! Assuming transparent
        // addBorder(ctx, radioStyle, android.R.style.Widget_CompoundButton_RadioButton, android.R.attr.background);
        setForegroundColor(ctx, radioStyle, android.R.style.Widget_CompoundButton_RadioButton,RadioButton.class, allSwingMeStates);
        setStyleFor("RadioButton",radioStyle);

        // --- Check Box ---
        Style checkboxStyle = new Style(defaultStyle);
        checkboxStyle.addProperty(createButtonIcon(ctx, android.R.style.Widget_CompoundButton_CheckBox), "icon", Style.ALL);
        // Can't use the border. The border contains (left) padding for the button! Assuming transparent
        // addBorder(ctx, checkboxStyle, android.R.style.Widget_CompoundButton_CheckBox, android.R.attr.background);
        setForegroundColor(ctx, checkboxStyle, android.R.style.Widget_CompoundButton_CheckBox,CheckBox.class, allSwingMeStates);
        setStyleFor("CheckBox",checkboxStyle);

        // --- Frame ---
        Style frameStyle = new Style(defaultStyle);
        frameStyle.addBorder(getBorder(ctx, 0, android.R.attr.windowBackground),Style.ALL);
        frameStyle.addForeground(colorForeground, Style.ALL);
        setStyleFor("Frame",frameStyle);

        // --- Window ---
        Style windowStyle = new Style(defaultStyle);
        //DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        //int size = Math.max(dm.widthPixels, dm.heightPixels);
        windowStyle.addProperty(new EdgeToEdgeBorder(0x80000000), "dim", Style.ALL);
        windowStyle.addForeground(colorForeground, Style.ALL);
        setStyleFor("Window", windowStyle);

        // --- TextField ---
        Style textFieldStyle = new Style(defaultStyle);
        textFieldStyle.addBorder(getBorder(ctx, android.R.attr.editTextStyle, android.R.attr.background),Style.ALL);
        setForegroundColor(ctx, textFieldStyle, android.R.style.Widget_EditText,TextField.class, allSwingMeStates);
        setStyleFor("TextField",textFieldStyle);

        // --- TextArea ---
        Style inputStyle1 = new Style(textFieldStyle);
        inputStyle1.addBorder(getBorder(ctx, android.R.attr.textViewStyle, android.R.attr.background), Style.DISABLED);
        setForegroundColor(ctx, inputStyle1, android.R.style.TextAppearance_Widget_TextView, TextArea.class, Style.DISABLED);
        setStyleFor("TextArea",inputStyle1);

        // --- ComboBox ---
        Style comboStyle = new Style(buttonStyle);
        comboStyle.addBorder(getBorder(ctx, android.R.style.Widget_Spinner, android.R.attr.background),Style.ALL);
        setForegroundColor(ctx, comboStyle, android.R.style.TextAppearance_Widget_TextView_SpinnerItem,ComboBox.class, allSwingMeStates);
        setStyleFor("ComboBox",comboStyle);

        // --- ComboBox2 ---

        // this is a total crazy hack, but sometimes we need these graphics, and this is the only way we have found to get them
        Drawable d2 = getDrawable(ctx, "ic_btn_round_more");
        if (btn_circle!=null && d2!=null) {
            Style comboStyle2 = new Style(defaultStyle);
            Rect comboBox2Padding = getAdjustedDensityRect(ctx, 9, 17, 9, 17);
            comboStyle2.addBorder( new IconBorder(comboBox2Padding.top,comboBox2Padding.left,comboBox2Padding.bottom,comboBox2Padding.right,new AndroidIcon(btn_circle),new AndroidIcon(d2)) ,Style.ALL);
            setForegroundColor(ctx, comboStyle2, android.R.style.Widget_CompoundButton_RadioButton,RadioButton.class, allSwingMeStates); // TODO this is a guess
            setStyleFor("ComboBox2",comboStyle2);
        }

        // --- Popup ---
        Style popupStyle = new Style(defaultStyle);
        popupStyle.addBorder(getBorder(ctx, 0, android.R.drawable.alert_light_frame),Style.ALL); // As defined on AlertController
        setStyleFor("Popup", popupStyle);

        // TODO: This may not be the right render
        Style popupRendererStyle = new Style(menuRendererStyle);
        Rect menuRenderExtraPadding2 = getAdjustedDensityRect(ctx, 12, 12, 12, 12);
        popupRendererStyle.addBorder(new BorderWithDivider( new AndroidBorder(menuBorder,menuRenderExtraPadding2) , divider2,false),Style.ALL);
        setStyleFor("PopupListRenderer", popupRendererStyle);

        // --- Tooltip ---
        Style tooltipStyle = new Style(defaultStyle);
        Drawable toastFrame = getDrawable(ctx, 0, android.R.drawable.toast_frame);
        int toastFrameColor = getColorAtCenter(toastFrame);
        if (toastFrameColor == 0) {
            // if we failed to get a drawable we are able to paint, then fallback to something sensible
            int toolTipPadding = XULLoader.adjustSizeToDensity(5);
            MatteBorder toolTipBorder = new MatteBorder(toolTipPadding,toolTipPadding,toolTipPadding,toolTipPadding,Color.WHITE);
            toolTipBorder.paintCenter = true;
            tooltipStyle.addBorder(toolTipBorder, Style.ALL);
            tooltipStyle.addForeground(Color.BLACK, Style.ALL);
        }
        else {
            tooltipStyle.addBorder(new AndroidBorder(toastFrame), Style.ALL);
            tooltipStyle.addForeground(getTextColorFor(toastFrameColor), Style.ALL);
        }
        setStyleFor("ToolTip", tooltipStyle);


        // -- Scrollbars --
        Style scrollBarThumbStyle = new Style(defaultStyle);
        Drawable scroll = getDrawable(ctx, 0, android.R.attr.scrollbarThumbHorizontal);
        Rect scrollSize = new Rect(scroll.getIntrinsicWidth()/2, scroll.getIntrinsicHeight()/2, scroll.getIntrinsicWidth()/2, scroll.getIntrinsicHeight()/2);
        scrollBarThumbStyle.addBorder(new AndroidBorder(scroll, scrollSize),Style.ALL);
        setStyleFor("ScrollBarThumb",scrollBarThumbStyle);

        // -- IndeterminateSpinner --
        Style indeterminateSpinner = new Style(defaultStyle);
        Drawable spin = getDrawable(ctx,android.R.style.Widget_ProgressBar,android.R.attr.indeterminateDrawable);
        spin.setState( new int[] {android.R.attr.state_window_focused,android.R.attr.state_enabled} );
        int w1 = getDimension(ctx,android.R.style.Widget_ProgressBar,android.R.attr.minWidth);
        int h1 = getDimension(ctx,android.R.style.Widget_ProgressBar,android.R.attr.minHeight);
        indeterminateSpinner.addProperty( new AndroidSprite(spin, w1, h1), "sprite", Style.ALL);
        setStyleFor("IndeterminateSpinner",indeterminateSpinner);

        Style indeterminateSpinner2 = new Style(defaultStyle);
        Drawable spin2 = getDrawable(ctx,android.R.style.Widget_ProgressBar_Small,android.R.attr.indeterminateDrawable);
        int w2 = getDimension(ctx,android.R.style.Widget_ProgressBar_Small,android.R.attr.minWidth);
        int h2 = getDimension(ctx,android.R.style.Widget_ProgressBar_Small,android.R.attr.minHeight);
        spin2.setState( new int[] {android.R.attr.state_window_focused,android.R.attr.state_enabled} );
        indeterminateSpinner2.addProperty( new AndroidSprite(spin2, w2, h2), "sprite", Style.ALL);
        setStyleFor("IndeterminateSpinnerSmall",indeterminateSpinner2);

        Style indeterminateSpinner3 = new Style(defaultStyle);
        Drawable spin3 = getDrawable(ctx,android.R.style.Widget_ProgressBar_Small_Inverse,android.R.attr.indeterminateDrawable);
        int w3 = getDimension(ctx,android.R.style.Widget_ProgressBar_Small_Inverse,android.R.attr.minWidth);
        int h3 = getDimension(ctx,android.R.style.Widget_ProgressBar_Small_Inverse,android.R.attr.minHeight);
        spin3.setState( new int[] {android.R.attr.state_window_focused,android.R.attr.state_enabled} );
        indeterminateSpinner3.addProperty( new AndroidSprite(spin3, w3, h3), "sprite", Style.ALL);
        setStyleFor("IndeterminateSpinnerSmallInverse",indeterminateSpinner3);

        // -- Slider --
        Style sliderThumbStyle = new Style(defaultStyle);
        Drawable slider = getDrawable(ctx,  android.R.style.Widget_SeekBar, android.R.attr.thumb);

//Drawable drawable = slider;
//Rect padding = new Rect();
//drawable.getPadding(padding);
//System.out.println("drawable = "+drawable+" "+drawable.getIntrinsicWidth()+" "+drawable.getIntrinsicHeight()+" "+drawable.getMinimumWidth()+" "+drawable.getMinimumHeight()+" bounds="+drawable.getBounds()+" padding="+padding);

        Rect sliderSize = new Rect(slider.getIntrinsicWidth()/2, slider.getIntrinsicHeight()/2, slider.getIntrinsicWidth()/2, slider.getIntrinsicHeight()/2);
        sliderThumbStyle.addBorder(new CompoundBorder(
                new EmptyBorder(0,-sliderSize.left/2,0,-sliderSize.right/2),
                new AndroidBorder(slider,sliderSize)
                ),Style.ALL);
        setStyleFor("SliderThumb",sliderThumbStyle);

        Style sliderTrackStyle = new Style(defaultStyle);
        //sliderTrackStyle.addBorder( getBorder(ctx, android.R.style.Widget_SeekBar, android.R.attr.background),Style.ALL); NOT WORKING
        //sliderTrackStyle.addBorder( getBorder(ctx, android.R.style.Widget_SeekBar, android.R.attr.process),Style.ALL); NOT WORKING
        //sliderTrackStyle.addBorder( getBorder(ctx, android.R.style.Widget_ProgressBar_Horizontal, android.R.attr.process),Style.ALL); NOT WORKING
        //sliderTrackStyle.addBorder( getBorder(ctx, android.R.style.Widget_ProgressBar_Horizontal, android.R.attr.background),Style.ALL); NOT WORKING

        Drawable sliderTrack = getDrawable(ctx, android.R.style.Widget_SeekBar, android.R.attr.progressDrawable);

        Rect sliderTrackSize = getAdjustedDensityRect(ctx,0,10,0,10);
        sliderTrackStyle.addBorder( new CompoundBorder(
                new EmptyBorder(sliderTrackSize.top, sliderTrackSize.left, sliderTrackSize.bottom, sliderTrackSize.right),
                new AndroidBorder(sliderTrack, sliderTrackSize)
                ) ,Style.ALL);
        setStyleFor("SliderTrack",sliderTrackStyle);

        Style sliderStyle = new Style(defaultStyle);
        //setForegroundColor(ctx, comboStyle2, android.R.style.Widget_SeekBar,Slider.class); // does nothing
        sliderStyle.addForeground(c3, Style.DISABLED);
        setStyleFor("Slider",sliderStyle);





        // -- ProgressBar --
        Style progressBar = new Style(defaultStyle);
        progressBar.addBorder( getBorder(ctx, android.R.style.Widget_ProgressBar_Horizontal, android.R.attr.progressDrawable),Style.ALL);
        //addBorder(progressBar, android.R.drawable.progress_horizontal); ????
        setStyleFor("ProgressBar",progressBar);

        
        // HACK gives at least some space so can be themed in synth
        Style spinner = new Style(defaultStyle);
        Rect spinnerBorder = getAdjustedDensityRect(ctx,25,5,25,5);
        spinner.addBorder( new EmptyBorder(spinnerBorder.top, spinnerBorder.left, spinnerBorder.bottom, spinnerBorder.right), Style.ALL);
        int fontHeight = defaultStyle.getFont(Style.ALL).getHeight();
        // add some basic left right arrows
        spinner.addProperty(new Icon("\u25c0\ufe0f", fontHeight, fontHeight), "iconLeft", Style.ALL);
        spinner.addProperty(new Icon("\u25b6\ufe0f", fontHeight, fontHeight), "iconRight", Style.ALL);
        setStyleFor("Spinner",spinner);





        DesktopPane.put("cancelText", ctx.getString(android.R.string.cancel));
        DesktopPane.put("okText", ctx.getString(android.R.string.ok));
        //DesktopPane.put("yesText", ctx.getString(android.R.string.yes)); // framework uses OK
        //DesktopPane.put("noText", ctx.getString(android.R.string.no)); // framework uses Cancel
        DesktopPane.put("cutText", ctx.getString(android.R.string.cut));
        DesktopPane.put("copyText", ctx.getString(android.R.string.copy));
        DesktopPane.put("pasteText", ctx.getString(android.R.string.paste));
        DesktopPane.put("selectAllText", ctx.getString(android.R.string.selectAll));

        OptionPane.optionPaneClass = AlertOptionPane.class;
        DesktopPane.getDesktopPane().menuSystem = new NativeAndroidMenu();
        NativeAndroidTextField.init();
        
        sortoutMenu();
    }

    /**
     * does not work on ICS or newer
     * @deprecated 
     */
    private Drawable getDrawable(Context ctx, String name) {
        try {
            Class clazz = Class.forName("com.android.internal.R$drawable");
            int attrIdx = clazz.getField(name).getInt(clazz);
            return ctx.getResources().getDrawable(attrIdx);
        }
        catch (Throwable e) {
            //Logger.warn(e);
        }
        return null;
    }

    private Border getListDivider(Context ctx, int style, int attr) {
        Drawable divider2 = getDrawable(ctx, style, attr);
        int thickness2 = divider2.getIntrinsicHeight();
        Rect thicknessRect2 = new Rect(thickness2,thickness2,0,0);
        return new AndroidBorder(divider2, thicknessRect2);
    }

    private AndroidIcon createButtonIcon(Context ctx, int style) {
        return new AndroidIcon(getDrawable(ctx, style, android.R.attr.button));
    }

    private Border getBorder(Context ctx, int style, int attrOrId) {
        Drawable drawable = getDrawable(ctx, style, attrOrId);
        if (drawable != null) {
            return new AndroidBorder(drawable);
        }
        return EMPTY_BORDER;
    }

    // TODO not sure if this is needed, this is a quick hack to make menus usable
    // though a better solution is needed to make all menu items including radio buttons consistent in size
    private Border getBorder(Context ctx, int style, int attrOrId, Rect padding) {
        Drawable drawable = getDrawable(ctx, style, attrOrId);
        if (drawable != null) {
            return new AndroidBorder(drawable, padding);
        }
        return EMPTY_BORDER;
    }

    private static Drawable getDrawable(Context ctx, int style, int attrOrId) {

        Drawable res = null;

//        try {
//            Class clazz = Class.forName("com.android.internal.R$styleable");
//            int attrs2[] = (int[]) clazz.getField("TextAppearance").get(clazz);
//            int attrIdx = clazz.getField("TextAppearance_textColor").getInt(clazz);
//            System.out.println("");
//        } catch (Throwable e) {
//            e.printStackTrace();
//        }

        // 1 - Attempt to return directly from the resources
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                res = ctx.getDrawable(attrOrId);
            }
            else {
                res = ctx.getResources().getDrawable(attrOrId);
            }
        } catch (Throwable e) {
        }

        // NOTE: obtainStyledAttributes() fails if we request invalid attributes,
        // so we request one at a time
        int attrsWanted[] = { attrOrId };

        // 2 - Try with a obtainStyledAttributes v1
        if (res == null) {
            TypedArray a = ctx.obtainStyledAttributes(null, attrsWanted, style, 0);
            res = a.getDrawable(0);
            a.recycle();
        }

        // 3 - Try with a obtainStyledAttributes v2
        if (res == null) {
            TypedArray a = ctx.obtainStyledAttributes(style, attrsWanted);
            res = a.getDrawable(0);
            a.recycle();
        }

        // 4 - Try with a obtainStyledAttributes v3
        if (res == null) {
            TypedArray a = ctx.obtainStyledAttributes(attrsWanted);
            res = a.getDrawable(0);
            a.recycle();
        }

        if (res==null) {
            System.out.println("no Drawable found for: style="+style+", attrOrId="+attrOrId);
        }

        return res;
    }

    private static int getDimension(Context ctx, int defStyle, int defAttr) {
        int attrsWanted[] = { defAttr };

        TypedArray a = ctx.obtainStyledAttributes(defStyle, attrsWanted);
        int res = (int) a.getDimension(0, -1);
        a.recycle();

        return res;
    }

    static ColorStateList getTextColor(Context ctx, int defStyle) {

        ColorStateList res = null;

        int attrs[] = {android.R.attr.textColor, android.R.attr.textAppearance};
        TypedArray a = ctx.obtainStyledAttributes(defStyle, attrs);

        res = a.getColorStateList(0);

        if (res == null) {
            TypedArray a2 = ctx.obtainStyledAttributes(null, attrs, defStyle, 0);
            res = a2.getColorStateList(0);
            a2.recycle();
        }

        if (res == null) {
            // If textColor is not available, we need to dig inside "text appearance"
            // TODO: This "digging" does not seem to work...
            TypedArray appearance = null;
            int ap = a.getResourceId(1, -1);
            if (ap != -1) {
                appearance = ctx.obtainStyledAttributes(ap, new int[] {android.R.attr.textColor});
            }
            if (appearance != null) {
                res = a.getColorStateList(0);
                appearance.recycle();
            }
        }

        if (res == null) {
            res = ColorStateList.valueOf(Color.MAGENTA);
        }

        a.recycle();

        return res;
    }

    static void setForegroundColor(Context ctx, Style style, int defStyle,Class cl, int[] swingMeStates) {
        ColorStateList clist = getTextColor(ctx, defStyle);
        int defColor = clist.getDefaultColor();

        for (int i = 0; i < swingMeStates.length; i++) {
            int swingMeState = swingMeStates[i];
            int[] stateSet = AndroidBorder.getDrawableState(swingMeState, cl, true);
            int color = clist.getColorForState(stateSet, defColor);
            style.addForeground(color, swingMeState);
        }
    }


    static void setForegroundColor(Context ctx, Style style, int defStyle, Class cl, int swingMeState) {

        ColorStateList clist = getTextColor(ctx, defStyle);
        int defColor = clist.getDefaultColor();

        int[] stateSet = AndroidBorder.getDrawableState(swingMeState,cl,true);
        int color = clist.getColorForState(stateSet, defColor);
        style.addForeground(color, swingMeState);
    }

    private static Rect getAdjustedDensityRect(Context ctx, int left, int top, int right, int bottom) {
        float density = ctx.getResources().getDisplayMetrics().density;

        Rect rect = new Rect(
                (int) (left * density),
                (int) (top * density),
                (int) (right * density),
                (int) (bottom * density));

        return rect;
    }

    private static int getColorAtCenter(Drawable d) {
        int w = d.getIntrinsicWidth();
        int h = d.getIntrinsicHeight();

        if (w<=0) {
            w=50;
        }
        if (h<=0) {
            h=50;
        }

        int x = w / 2;
        int y = h / 2;
        Bitmap iBitmap = Bitmap.createBitmap(w,h, Config.ARGB_8888);
        Canvas canvas = new Canvas(iBitmap);
        d.setBounds(0, 0, w, h); // NEED to do this
        d.draw(canvas);
        int c = iBitmap.getPixel(x, y);
        iBitmap.recycle();
        return c;
    }

    public static int getTextColorFor(int c) {

            int r = Color.red(c);
            int g = Color.green(c);
            // int b = c.getBlue();

            if ((r > 240 || g > 240) || (r > 150 && g > 150)) {
                    return Color.BLACK;
            }
            else {
                    return Color.WHITE;
            }
    }

    private static void sortoutMenu() {
        DesktopPane dp = DesktopPane.getDesktopPane();

        // first we set to the default used by OLD android phones, then we will override with modern API calls
        dp.HIDDEN_BACK = true;
        try {
            if ("BlackBerry".equals(Build.BRAND)) {
                dp.HIDDEN_BACK = false;
            }
            if (isEdgeToEdgeEnabled(AndroidMeActivity.DEFAULT_ACTIVITY) == 2) {
                dp.HIDDEN_BACK = false;
            }
        }
        catch (Throwable error) {
            error.printStackTrace(System.out);
        }

        dp.HIDDEN_MENU = false; // default is false since android 10.0 (api-29)
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.ICE_CREAM_SANDWICH) { // API-14
                // all old devices have a physical menu button
                dp.HIDDEN_MENU = true;
            }
            else if ("small".equals(System.getProperty("display.size"))) {
                // we want to have the option of a hidden menu ONLY on small screens
                dp.HIDDEN_MENU = ViewConfiguration.get(AndroidMeActivity.DEFAULT_ACTIVITY).hasPermanentMenuKey();
            }
        }
        catch (Throwable error) {
            error.printStackTrace(System.out);
        }
    }

    /**
     * from: https://stackoverflow.com/questions/56689210/how-to-detect-full-screen-gesture-mode-in-android-10/60733427#60733427
     * aparently this does not always work, but so far its the best we got
     *
     *     0 : Navigation is displaying with 3 buttons
     *     1 : Navigation is displaying with 2 button(Android P navigation mode)
     *     2 : Full screen gesture(Gesture on android Q)
     */
    private static int isEdgeToEdgeEnabled(Context context) {
        Resources resources = context.getResources();
        // TODO this is broken on some devices, on "(huawei) Honor 70" this value is wrong
        // other hacks use these values: "config_showNavigationBar" "navigation_bar_height"
        // list of all values: https://github.com/crdroidandroid/android_frameworks_base/blob/13.0/core/res/res/values/symbols.xml

        int resourceId = resources.getIdentifier("config_navBarInteractionMode", "integer", "android");
        if (resourceId > 0) {
            return resources.getInteger(resourceId);
        }
        return 0;
    }
}
