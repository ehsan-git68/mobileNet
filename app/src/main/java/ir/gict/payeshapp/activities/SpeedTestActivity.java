package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.WebAppInterface;
import pl.droidsonroids.gif.GifImageView;

public class SpeedTestActivity extends AppCompatActivity {
    WebView speedWebPage ;
    GifImageView iv_uploading_anim_speed ;
    TextView tv_speedStatus ;
    DatabaseHelper dbHelper ;
    String api_token;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speed_test);
        speedWebPage = findViewById(R.id.speedView);
        tv_speedStatus = findViewById(R.id.tv_speedStatus);
        dbHelper = new DatabaseHelper(this);
        SetLocalUserData();

        iv_uploading_anim_speed = findViewById(R.id.iv_uploading_anim_speed);
        if (IsConnectedToInternet()){
            prepareWebview();
            initWebViewClients();

            speedWebPage.loadUrl("http://gict.ir/speedtest1");
            speedWebPage.addJavascriptInterface(new WebAppInterface(this , tv_speedStatus ,  iv_uploading_anim_speed ,api_token), "Android");
            speedWebPage.setBackgroundColor(0);
        }else {
            Toast.makeText(this, "به اینترنت متصل نیستید", Toast.LENGTH_SHORT).show();
        }


    }


    public void prepareWebview() {
        WebSettings webSettings = speedWebPage.getSettings();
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
        speedWebPage.setScrollbarFadingEnabled(false);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setGeolocationEnabled(true);
        webSettings.setSupportZoom(false);

        speedWebPage.setWebChromeClient(new WebChromeClient() );
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        speedWebPage.setHorizontalScrollBarEnabled(false);
        speedWebPage.setVerticalScrollBarEnabled(false);
        speedWebPage.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            speedWebPage.setWebContentsDebuggingEnabled(true);
        }


    }
    public void initWebViewClients() {

        speedWebPage.setWebChromeClient(new WebChromeClient());
        speedWebPage.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView view, String loadurl) {
                speedWebPage.loadUrl(loadurl);

                return true;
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
    public boolean IsConnectedToInternet() {
        //استفاده از کانکت منیجر برای مطمن شدن از دسترسی و عدم دسترسی به اینترنت
        ConnectivityManager cm = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) {
            return true;
        } else {
            return false;
        }
    }
    public void SetLocalUserData(){
        Cursor cursor = dbHelper.GetUserData() ;

        if (cursor.getCount() > 0 ){
            cursor.moveToFirst() ;
            api_token = cursor.getString(cursor.getColumnIndex("api_token"));

        }else {
            api_token = "NOT_AUTH_USER";
        }
        cursor.close();
    }

}