package ir.gict.payeshapp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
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

import ir.gict.payeshapp.services.GpsTracker;
import ir.gict.payeshapp.services.GpsTrackerForDrivetest;
import pl.droidsonroids.gif.GifImageView;

public class WebAppInterface {
    Context mContext;
    String downloadSpeed , uploadSpeed ,  ping , jitter  ;
    Double latitude, longitude ;
    String address ;

    String postUrl = "http://gict.ir/api/speedtest";
    TextView tv_speedStatus ;
    GifImageView iv_uploading_anim_speed ;
    GpsTracker gpsTracker ;
    Thread thread ;
    String api_token ;


    /** Instantiate the interface and set the context */
    public WebAppInterface(Context c, TextView tv_speedStatus, GifImageView iv_uploading_anim_speed, String api_token) {
        this.tv_speedStatus = tv_speedStatus ;
        this.iv_uploading_anim_speed = iv_uploading_anim_speed ;
        this.api_token = api_token ;
        mContext = c;
        tv_speedStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConnectToApi();
            }
        });
    }

    /** Show a toast from the web page */
    @JavascriptInterface
    public void showToast(String toast) {
//        Toast.makeText(mContext, toast, Toast.LENGTH_SHORT).show();
    }
    @JavascriptInterface
    public void initComplete(String toast) {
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
    @JavascriptInterface
    public void StoreSpeedtest (String dnSpeed , String upSpeed , String Ping ,  String Jitter){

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

    public void ConnectToApi() {
        new Handler(Looper.getMainLooper()).post(new Runnable(){
            @Override
            public void run() {
                tv_speedStatus.setText("در حال ارسال اطلاعات");
            }
        });
        gpsTracker = new GpsTracker(mContext);
        if (gpsTracker.canGetLocation()) {
            latitude = gpsTracker.getLatitude();
            longitude = gpsTracker.getLongitude();
            if (latitude == 0 || latitude== null)  {
                Toast.makeText(mContext, "دستگاه شما نتوانست اطلاعات مکانی را به درستی مشخص کند . لطفا مجددا تلاش کنید", Toast.LENGTH_SHORT).show();
            } else {
                ConnectivityManager cm = (ConnectivityManager) mContext.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo nInfo = cm.getActiveNetworkInfo();
                boolean connected = nInfo != null && nInfo.isAvailable() && nInfo.isConnected();
                if (connected) {
                    GetAddressText();
                } else {
                    Toast.makeText(mContext, "اتصال با اینترنت برقرار نیست", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            new Handler(Looper.getMainLooper()).post(new Runnable(){
                @Override
                public void run() {
                    tv_speedStatus.setText("برای ارسال به سرور کلیک کنید");
                }
            });
            gpsTracker.showGpsAlertDialog();
        }
    }

    public void GetAddressText(){

        String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat="+latitude+"&lon="+longitude+"&zoom=18&addressdetails=1";
        RequestQueue queue = Volley.newRequestQueue(mContext);

        JsonObjectRequest requestTextAddress = new JsonObjectRequest(Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String village = "";
                            String residential = "";

                            JSONObject addressObj =  response.getJSONObject("address") ;
                            if (addressObj.has("village")) {village = "-" +addressObj.optString("village");}
                            if (addressObj.has("residential")) {residential = "-" +addressObj.optString("residential");}
                            address = addressObj.getString("state") + "-" +addressObj.getString("county") + village + residential ;
                            Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "GetAddressText: " + address);
                            VolleyPostObject();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            address = "نامعتبر";
                            Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "GetAddressText: نامعتبر");
                            VolleyPostObject();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        address = "نامشخص";
                        VolleyPostObject();
                    }
                });
        queue.add(requestTextAddress);

    }

    public void VolleyPostObject() {
        RequestQueue requestQueue = Volley.newRequestQueue(mContext);
        JSONObject postData = new JSONObject();
        try {

            postData.put("latitude", latitude);
            postData.put("longitude", longitude);
            postData.put("address", address);
            postData.put("testDate", System.currentTimeMillis() / 1000);
            postData.put("downSpeed", downloadSpeed);
            postData.put("upSpeed", uploadSpeed);
            postData.put("ping", ping);
            postData.put("jitter", jitter);
            postData.put("api_token", api_token);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                postUrl,
                postData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(mContext, "اطلاعات شما با موفقیت در سرور ذخیره شد", Toast.LENGTH_SHORT).show();
                        new Handler(Looper.getMainLooper()).post(new Runnable(){
                            @Override
                            public void run() {
                                tv_speedStatus.setVisibility(View.INVISIBLE);
                            }
                        });

                        gpsTracker.stopUsingGps();

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "onErrorResponse: "+ String.valueOf(postData));
                        Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "onErrorResponse: "+ String.valueOf(error));
                        Toast.makeText(mContext, "مشکل در ارسال اطلاعات، لطفا مجددا تلاش کنید", Toast.LENGTH_SHORT).show();
                        tv_speedStatus.setText("برای ارسال به سرور کلیک کنید");

                        gpsTracker.stopUsingGps();

                    }
                }
        );

        requestQueue.add(jsonObjectRequest);

    }


}