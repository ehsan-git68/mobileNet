package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import ir.gict.payeshapp.R;

public class CommonQuestionsActivity extends AppCompatActivity {
    WebView wv_question ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_common_questions);
        wv_question = findViewById(R.id.wv_questions);

        prepareWebview();
        initWebViewClients();

        wv_question.loadUrl("http://gict.ir/common_questions");
        wv_question.setBackgroundColor(0);

    }

    public void prepareWebview() {

        WebSettings webSettings = wv_question.getSettings();

        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportZoom(true);
        webSettings.setDefaultTextEncodingName("utf-8");

        webSettings.setAppCacheEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setAllowFileAccess(true);
        wv_question.setScrollbarFadingEnabled(false);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setGeolocationEnabled(true);
        webSettings.setSupportZoom(false);
        wv_question.setWebViewClient(new WebViewClient() {
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            }
        });

        WebChromeClient webChromeClient = new WebChromeClient();
        wv_question.setWebChromeClient(new WebChromeClient() );
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        wv_question.setHorizontalScrollBarEnabled(false);
        wv_question.setVerticalScrollBarEnabled(false);
        wv_question.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);

//        map.addJavascriptInterface(new WebAppInterface(this), "App");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            wv_question.setWebContentsDebuggingEnabled(true);
        }


    }
    public void initWebViewClients() {

        wv_question.setWebChromeClient(new WebChromeClient());

        wv_question.setWebViewClient(new WebViewClient() {

            public boolean shouldOverrideUrlLoading(WebView view, String loadurl) {
                wv_question.loadUrl(loadurl);

                return true;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode,
                                        String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
            }


            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {

                super.onPageStarted(view, url, favicon);
            }
        });
    }

    public void finishActivity(View view) {
        finish();
    }
}