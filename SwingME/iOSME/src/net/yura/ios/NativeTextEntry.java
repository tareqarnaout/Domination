package net.yura.ios;

import net.yura.mobile.gui.ChangeListener;
import net.yura.mobile.gui.components.Component;
import net.yura.mobile.gui.components.TextComponent;
import javax.microedition.lcdui.TextField;
import apple.uikit.enums.UIKeyboardType;
import apple.uikit.enums.UITextAutocapitalizationType;

public class NativeTextEntry {

    /**
     * @see net.yura.android.NativeAndroidTextField#starter
     * @see net.yura.android.NativeAndroidTextField#init()
     */
    public static void init() {
        TextComponent.STAR = '\u2022'; // Bullet

        TextComponent.staticFocusListener = new ChangeListener() {
            @Override
            public void changeEvent(Component source, int num) {
                if (num == Component.FOCUS_GAINED) {
                    ((TextComponent)source).openNativeEditor();
                }
                // on android when focus is lost is ONLY removes the native component overlay, and does NOT hide the keyboard, back button is used for hiding the keyboard
                //else if (num == Component.FOCUS_LOST) {
                    // this is too early to hide the keyboard, there may we more events to process and we may have clicked a new text component anyway
                    // instead we do a check in the pointer released after the event has been handled to check if a text component is focused
                    // if we try and hide the keyboard while the user is trying to click a button,
                    // the resize will happen in the middle of the click clearing the pointerComponent component, and the release event will never arrive to it
                    //TextComponent.closeNativeEditor();
                //}
            }
        };
    }

    public static long keyboardTypeFor(int constraints) {
        switch (constraints & TextField.CONSTRAINT_MASK) {
            case TextField.NUMERIC:
                return UIKeyboardType.NumberPad;
            case TextField.DECIMAL:
                return UIKeyboardType.DecimalPad;
            case TextField.PHONENUMBER:
                return UIKeyboardType.PhonePad;
            case TextField.EMAILADDR:
                return UIKeyboardType.EmailAddress;
            case TextField.URL:
                return UIKeyboardType.URL;
            default: // TextField.ANY:
                return UIKeyboardType.Default;
        }
    }

    public static long autocapitalizationTypeFor(int constraints) {
        if ((constraints & TextField.INITIAL_CAPS_WORD) > 0) {
            return UITextAutocapitalizationType.Words;
        }
        if ((constraints & TextField.INITIAL_CAPS_SENTENCE) > 0) {
            return UITextAutocapitalizationType.Sentences;
        }
        return UITextAutocapitalizationType.None;
    }
}
