package net.yura.android;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.View.OnApplyWindowInsetsListener;

/**
 * @author Yura
 */
public class WebViewActivity extends Activity {

    WebView webview;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webview = new WebView( this );

        // this line is NEEDED as without it links do not work on 'HTC One S'
        webview.setWebViewClient( new WebViewClient() );

        //webview.getSettings().setJavaScriptEnabled(true);
        //webview.getSettings().setDomStorageEnabled(true);

        setContentView(webview);

        // we can't be bothered to do all the crazy shit android crap to fully get this to work
        // https://medium.com/androiddevelopers/make-webviews-edge-to-edge-a6ef319adfac
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // as android is riddled with bugs, even in API-35 WebView.setPadding is broken
            ((View)webview.getParent()).setOnApplyWindowInsetsListener(new OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets windowInsets) {
                    // Get the system bar insets (top, bottom, left, right padding needed)
                    Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());

                    // Apply the insets as padding to the WebView
                    v.setPadding(insets.left, insets.top, insets.right, insets.bottom);

                    // Return CONSUMED to indicate that we have handled these insets
                    return WindowInsets.CONSUMED;
                }
            });
        }

        webview.loadUrl( String.valueOf(getIntent().getData()) );
    }
    
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK) && webview.canGoBack()) {
            webview.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
