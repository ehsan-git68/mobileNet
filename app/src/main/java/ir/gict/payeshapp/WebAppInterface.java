package ir.gict.payeshapp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import ir.gict.payeshapp.activities.PointActivity;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.services.GpsTracker;
import ir.gict.payeshapp.services.GpsTrackerForDrivetest;
import pl.droidsonroids.gif.GifImageView;

public class WebAppInterface {
    Context mContext;

    TextView tv_speedStatus ;
    GifImageView iv_uploading_anim_speed ;
    String downloadSpeed , uploadSpeed ,  ping , jitter  ;
    HashMap<String, String> resultParametersMap = new HashMap<>();
    Thread thread ;
    String api_token ;




    /** Instantiate the interface and set the context */
    public WebAppInterface(Context c, TextView tv_speedStatus, GifImageView iv_uploading_anim_speed, String api_token) {
        this.tv_speedStatus = tv_speedStatus ;
        this.iv_uploading_anim_speed = iv_uploading_anim_speed ;
        this.api_token = api_token ;
        mContext = c;

    }

    /** Show a toast from the web page */
    @JavascriptInterface
    public void showToast(String toast) {
//        Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show();
    }
    @JavascriptInterface
    public void initComplete(String toast) {
        Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show();

        new Handler(Looper.getMainLooper()).post(new Runnable(){
            @Override
            public void run() {
                iv_uploading_anim_speed.setVisibility(View.INVISIBLE);
            }

        });

    }
    @JavascriptInterface
    public void StartSpeedtest (){

    }

    // دریافت اطلاعات از متد onEnd در جاوا اسکریپت نوشته شده روی فایل speedtest سرور
    @JavascriptInterface
    public void StoreSpeedTestWithIp (String dnSpeed , String upSpeed , String Ping ,  String Jitter , String ipAddress){
        downloadSpeed = dnSpeed ;
        uploadSpeed = upSpeed ;
        ping = Ping ;
        jitter = Jitter ;
        new Handler(Looper.getMainLooper()).post(new Runnable(){
            @Override
            public void run() {
                tv_speedStatus.setVisibility(View.VISIBLE);
                tv_speedStatus.setText("برای ارسال به سرور کلیک کنید");
            }
        });
    }

    public HashMap getSpeedTestResultFromServer(){
        resultParametersMap.put("downloadSpeed" , String.valueOf(downloadSpeed));
        resultParametersMap.put("uploadSpeed" , String.valueOf(uploadSpeed));
        resultParametersMap.put("ping" , String.valueOf(ping));
        resultParametersMap.put("jitter" , String.valueOf(jitter));
        return  resultParametersMap;
    }




}