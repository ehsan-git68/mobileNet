package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.adapters.VillageListRecyclerAdapter;
import ir.gict.payeshapp.classes.SendDataToOnlineDb;
import ir.gict.payeshapp.classes.TelephonyClass;
import ir.gict.payeshapp.dataModels.VillagesListModel;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.WebAppInterface;
import ir.gict.payeshapp.services.GpsTracker;
import pl.droidsonroids.gif.GifImageView;

public class SpeedTestActivity extends AppCompatActivity {
    WebView speedWebPage;
    GifImageView iv_uploading_anim_speed;
    TextView tv_sendData , tv_addZeroPoint;
    TextView tv_speedMci , tv_speedMtn,tv_speedHiweb,tv_speedRightel,tv_speedShatel,tv_speedAdsl ;
    DatabaseHelper dbHelper;
    String api_token , address , activeOprator = "not Assigned";
    String downloadSpeed , uploadSpeed ,  ping , jitter  ;
    SubscriptionManager subscriptionManager;
    GpsTracker gpsTracker ;
    TelephonyClass telephonyData;
    Map telephonyDataMap,sim1TelephonyMapForOfflineAndVolley,sim2TelephonyMapForOfflineAndVolley ;
    Double latitude, longitude ;
    String postUrl = "http://gict.ir/api/speedtest";
    WebAppInterface webAppInterface;
    String phoneModel , androidVersion ;
    EditText ed_stComments , ed_searchVillage;
    ConstraintLayout cl_stAddVillageDetails ;
    Button bt_stAddProvinceSelector ;
    TextView tv_stAddProvinceTxt,tv_stAddVillKeyTxt,tv_stDeleteVillIcon,tv_stAddVillTxt,tv_sendSpeedtest,tv_archiveSpeedTest;
    Dialog searchVillageDialog ;
    RecyclerView rv_searchVillage ;
    VillageListRecyclerAdapter villageListRecyclerAdapter ;
    ListView lv_provincesList;
    HashMap combinedMap = new HashMap<>();
    Integer lastLocalId = 0 ;

    Boolean zeroActive = false ;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speed_test);
        speedWebPage = findViewById(R.id.speedView);
        tv_sendData = findViewById(R.id.tv_speedStatus);

        tv_speedMci = findViewById(R.id.tv_speedMci);
        tv_speedMtn = findViewById(R.id.tv_speedMtn);
        tv_speedHiweb = findViewById(R.id.tv_speedHiweb);
        tv_speedRightel = findViewById(R.id.tv_speedRightel);
        tv_speedShatel = findViewById(R.id.tv_speedShatel);
        tv_speedAdsl = findViewById(R.id.tv_speedAdsl);
        tv_addZeroPoint = findViewById(R.id.tv_addZeroPoint);


        dbHelper = new DatabaseHelper(this);
        findActiveDataSim();
        SetLocalUserData();
        telephonyData = new TelephonyClass(this);
        androidVersion = String.valueOf(Build.VERSION.RELEASE);
        phoneModel = Build.MANUFACTURER + " - " + Build.MODEL ;

        iv_uploading_anim_speed = findViewById(R.id.iv_uploading_anim_speed);
        if (checkNet()) {
            prepareWebview();
            initWebViewClients();

//            speedWebPage.loadUrl("http://gict.ir/speedtest1");
            speedWebPage.loadUrl("http://speedtest.pdfco.ir");
            webAppInterface = new WebAppInterface(this, tv_sendData, iv_uploading_anim_speed, api_token);
            speedWebPage.addJavascriptInterface(webAppInterface, "Android");
            speedWebPage.setBackgroundColor(0);

            tv_sendData.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ShowSendPopup() ;
                }
            });
        } else {
            Toast.makeText(this, "به اینترنت متصل نیستید", Toast.LENGTH_SHORT).show();
        }

        tv_addZeroPoint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                downloadSpeed = "0" ;
                uploadSpeed = "0";
                ping = "0" ;
                jitter ="0" ;
                zeroActive = true ;
                tv_sendData.setVisibility(View.VISIBLE) ;
                Toast.makeText(SpeedTestActivity.this, "اطلاعات نقطه صفر تنظیم شد. اکنون اطلاعات را ارسال کنید", Toast.LENGTH_LONG).show();
            }
        });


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

        speedWebPage.setWebChromeClient(new WebChromeClient());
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

    // popup
    @SuppressLint("Range")
    public void ShowSendPopup(){
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.set_speedtest_data);


        ed_stComments = dialog.findViewById(R.id.ed_stComments);
        cl_stAddVillageDetails = dialog.findViewById(R.id.cl_stAddVillageDetails);
        bt_stAddProvinceSelector = dialog.findViewById(R.id.bt_stAddProvinceSelector);
        tv_stAddProvinceTxt = dialog.findViewById(R.id.tv_stAddProvinceTxt);
        tv_stAddVillKeyTxt = dialog.findViewById(R.id.tv_stAddVillKeyTxt);
        tv_stAddVillTxt = dialog.findViewById(R.id.tv_stAddVillTxt);
        tv_stDeleteVillIcon = dialog.findViewById(R.id.tv_stDeleteVillIcon);
        tv_sendSpeedtest = dialog.findViewById(R.id.tv_sendSpeedtest);
        tv_archiveSpeedTest = dialog.findViewById(R.id.tv_archiveSpeedTest);


//        Cursor cursor = dbHelper.GetUserData() ;
//        if (cursor.getCount() > 0  ){
//            cursor.moveToFirst() ;
//            if (cursor.getString(cursor.getColumnIndex("username")).equals("golestan")){
                cl_stAddVillageDetails.setVisibility(View.VISIBLE);
//            }else {
//                cl_stAddVillageDetails.setVisibility(View.GONE);
//            }
            bt_stAddProvinceSelector.setVisibility(View.GONE);
            tv_stAddProvinceTxt.setVisibility(View.GONE);
//        }
//        else {
//            cl_stAddVillageDetails.setVisibility(View.GONE);
//            bt_stAddProvinceSelector.setVisibility(View.VISIBLE);
//            tv_stAddProvinceTxt.setVisibility(View.VISIBLE);
//        }

//        cursor.close();
        dialog.show();

        tv_stDeleteVillIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tv_stAddVillTxt.setText("افزودن مشخصات روستا");
                tv_stDeleteVillIcon.setVisibility(View.INVISIBLE);
//                tv_stAddVillKeyTxt.setVisibility(View.INVISIBLE);
            }
        });
        cl_stAddVillageDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                searchVillageDialog = new Dialog(SpeedTestActivity.this);
                searchVillageDialog.setContentView(R.layout.search_for_village);
                ed_searchVillage = searchVillageDialog.findViewById(R.id.ed_searchVillage);
                String preComments = ed_stComments.getText().toString() ;
                ed_searchVillage.setText(preComments);
                rv_searchVillage = searchVillageDialog.findViewById(R.id.rv_searchVillage);

                if(preComments.length() > 0){
//                    VolleyForVillageList(preComments) ;
                    searchInVillageTable(preComments) ;

                }

                ed_searchVillage.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before,int count) {
                        if(ed_searchVillage.length() > 2){
//                            VolleyForVillageList(ed_searchVillage.getText().toString()) ;
                            searchInVillageTable(ed_searchVillage.getText().toString()) ;

                        }
                    }

                    @Override
                    public void afterTextChanged(Editable editable) { }
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count,int after) { }
                });

                searchVillageDialog.show();
            }
        });
        bt_stAddProvinceSelector.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Dialog provincesDialog = new Dialog(SpeedTestActivity.this);
                provincesDialog.setContentView(R.layout.select_province_popup);
                lv_provincesList = provincesDialog.findViewById(R.id.lv_provincesList);

                String[] values = new String[] {
                        "آذربایجان شرقی","آذربایجان غربی","اردبیل",
                        "اصفهان","البرز","ایلام",
                        "بوشهر","تهران","چهارمحال و بختیاری",
                        "خراسان جنوبی", "خراسان رضوی", "خراسان شمالی", "خوزستان",
                        "زنجان","سمنان", "سیستان و بلوچستان",
                        "فارس",  "قزوین", "قم", "کردستان",
                        "کرمان", "کرمانشاه", "کهگیلویه و بویراحمد","گلستان"
                        ,"گیلان","لرستان", "مازندران","مرکزی", "هرمزگان",
                        "همدان","یزد"
                };


                ArrayAdapter<String> adapter = new ArrayAdapter<String>(SpeedTestActivity.this,
                        android.R.layout.simple_list_item_1, android.R.id.text1, values);

                lv_provincesList.setAdapter(adapter);

                // ListView Item Click Listener
                lv_provincesList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view,int position, long id) {
                        String  itemValue    = (String) lv_provincesList.getItemAtPosition(position);
                        bt_stAddProvinceSelector.setText(itemValue);
                        provincesDialog.cancel();
                    }
                });

                provincesDialog.show();
            }
        });
        tv_sendSpeedtest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Cursor cursor = dbHelper.GetUserData() ;
                if (
                        cursor.getCount() == 0 &&
                                bt_stAddProvinceSelector.getText().toString().equals("انتخاب کنید")){
                    Toast.makeText(SpeedTestActivity.this, "لطفا استان محل انجام تست را مشخص کنید", Toast.LENGTH_LONG).show();
                }else {
                    address = ed_stComments.getText().toString() ;
                    saveToLocal(1);
                    dialog.cancel();
                }
            }
        });
        tv_archiveSpeedTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                address = ed_stComments.getText().toString() ;
                saveToLocal(0);
                dialog.cancel();
            }
        });
    }

    private void VolleyForVillageList(String searchContent){
        if (checkNet()) {
            RequestQueue requestQueue = Volley.newRequestQueue(this);
            JSONObject postData = new JSONObject();
            try {
                postData.put("requestCode" , 12348765) ;
                postData.put("query" , searchContent) ;
            } catch (JSONException e) {
                e.printStackTrace();
            }

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    "http://gict.ir/api/get_village_data",
                    postData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d("message: " , response.toString());
                            List<VillagesListModel> itemsList ;
                            itemsList = new ArrayList<>();

                            itemsList.clear();
                            for(int i=0 ; i <response.length() ; i++){
                                JSONObject innerJson = new JSONObject();
                                try {
                                    innerJson = (JSONObject) response.get(String.valueOf(i));
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                try {
                                    itemsList.add(new VillagesListModel(
                                            String.valueOf(innerJson.get("Main_Key")),
                                            String.valueOf(innerJson.get("VillageCode")),
                                            String.valueOf(innerJson.get("Village")),
                                            String.valueOf(innerJson.get("City"))
                                    ));
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            prepareList(itemsList);
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(SpeedTestActivity.this, "مشکل در بازیابی اطلاعات سرور .", Toast.LENGTH_SHORT).show();
                            Log.d("error: " , error.toString()) ;
                        }
                    }
            );
            requestQueue.add(jsonObjectRequest);
        }else {
            Toast.makeText(this, "اتصال به اینترنت را بررسی کنید", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("Range")
    private void searchInVillageTable(String searchContent){


        dbHelper= new DatabaseHelper(this);
        Cursor villagesListCursor = dbHelper.getVillageList(searchContent) ;
        List<VillagesListModel> itemsList= new ArrayList<>() ;
        itemsList.clear();
        Log.d("#### villagesListCursor:" , String.valueOf(villagesListCursor.getCount()));
        Log.d("#### villagesListCursor:" , String.valueOf(villagesListCursor));

        villagesListCursor.moveToFirst();
        while (villagesListCursor.isAfterLast() == false) {
            itemsList.add(new VillagesListModel(
                    villagesListCursor.getString(villagesListCursor.getColumnIndex("code")),
                    villagesListCursor.getString(villagesListCursor.getColumnIndex("code")).substring(10),
                    villagesListCursor.getString(villagesListCursor.getColumnIndex("name")),
                    villagesListCursor.getString(villagesListCursor.getColumnIndex("city"))
            ));
            villagesListCursor.moveToNext();
        }
        villagesListCursor.close();
        Log.d("#### itemsList:" , String.valueOf(itemsList.size()));

        prepareList(itemsList);

    }


    private void prepareList(List<VillagesListModel> items ){
        villageListRecyclerAdapter = new VillageListRecyclerAdapter(
                this ,
                R.layout.search_village_single,
                items ,
                tv_stAddVillKeyTxt,
                tv_stAddVillTxt ,
                tv_stDeleteVillIcon ,
                searchVillageDialog ,
                ed_stComments
        );

        rv_searchVillage.setLayoutManager(new GridLayoutManager(this , 1));
        rv_searchVillage.setAdapter(villageListRecyclerAdapter);
    }

    // local
    private void saveToLocal(Integer onlineSaveRequest){

        getLocationData() ; 
        if (latitude == 0 || latitude== null)  {
            Toast.makeText(this, "دستگاه شما نتوانست اطلاعات مکانی را به درستی مشخص کند . لطفا مجددا تلاش کنید", Toast.LENGTH_SHORT).show();
        }else {
            tv_sendData.setVisibility(View.INVISIBLE);
            HashMap combinedMap = getTelephonyData();
            Log.d("tel: " , combinedMap.toString());
            if(!zeroActive){
                findSpeedTestData();
            }
            zeroActive = false ;
            lastLocalId = dbHelper.InsertSpeedTestToLocalDb(
                    combinedMap,
                    activeOprator,
                    latitude.toString(),
                    longitude.toString(),
                    downloadSpeed, uploadSpeed, ping, jitter,
                    androidVersion,
                    phoneModel,
                    address,
                    tv_stAddVillKeyTxt.getText().toString()
            );
            if (onlineSaveRequest == 1 ){
                ConnectToApi();
            }
        }


    }

    //Server Side
    public void ConnectToApi() {
        new Handler(Looper.getMainLooper()).post(new Runnable(){
            @Override
            public void run() {
                tv_sendData.setVisibility(View.INVISIBLE);
            }
        });

        if (checkNet()) {
            if (address.equals(null) || address.equals("")) {
                GetAddressText();
            } else {
                FinalVolleyToServer();
            }

        } else {
            Toast.makeText(this, "اتصال با اینترنت برقرار نیست، اطلاعات شما آرشیو شد", Toast.LENGTH_LONG).show();
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    tv_sendData.setText("ذخیره و ارسال اطلاعات");
                }
            });
        }

    }

    public void GetAddressText(){
        tv_sendData.setVisibility(View.INVISIBLE);
        iv_uploading_anim_speed.setVisibility(View.VISIBLE);
        String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat="+latitude+"&lon="+longitude+"&zoom=18&addressdetails=1";
        RequestQueue queue = Volley.newRequestQueue(this);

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
                            FinalVolleyToServer();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            address = "نامعتبر";
                            FinalVolleyToServer();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        address = "نامشخص";
                        FinalVolleyToServer();
                    }
                });
        queue.add(requestTextAddress);

    }

    @SuppressLint("Range")
    private void FinalVolleyToServer() {

        if (checkNet()) {
            RequestQueue requestQueue = Volley.newRequestQueue(this);
            JSONObject postData = new JSONObject();
            Cursor localData = dbHelper.getSpeedTestDataFromLocal(lastLocalId) ;
            localData.moveToFirst() ;

            try {
                postData.put("api_token", api_token);

                postData.put("latitude", localData.getString(localData.getColumnIndex("latitude")));
                postData.put("longitude", localData.getString(localData.getColumnIndex("longitude")));
                postData.put("address", localData.getString(localData.getColumnIndex("comments")));
                postData.put("testDate", System.currentTimeMillis() / 1000);

                postData.put("downSpeed", localData.getString(localData.getColumnIndex("downSpeed")));
                postData.put("upSpeed", localData.getString(localData.getColumnIndex("upSpeed")));
                postData.put("ping", localData.getString(localData.getColumnIndex("ping")));
                postData.put("jitter",localData.getString(localData.getColumnIndex("jitter")));
                postData.put("phoneModel", phoneModel);
                postData.put("apiLevel", androidVersion);

                postData.put("sim1Oprator", localData.getString(localData.getColumnIndex("sim1Oprator")));
                postData.put("sim2Oprator", localData.getString(localData.getColumnIndex("sim2Oprator")));
                postData.put("sim1SignalStrength", localData.getString(localData.getColumnIndex("sim1SignalStrength")));
                postData.put("sim2SignalStrength", localData.getString(localData.getColumnIndex("sim2SignalStrength")));
                postData.put("sim1Tech", localData.getString(localData.getColumnIndex("sim1Tech")));
                postData.put("sim2Tech", localData.getString(localData.getColumnIndex("sim2Tech")));
                postData.put("sim1SiteId", localData.getString(localData.getColumnIndex("sim1SiteId")));
                postData.put("sim2SiteId", localData.getString(localData.getColumnIndex("sim2SiteId")));
                postData.put("sim1Quality", localData.getString(localData.getColumnIndex("sim1Quality")));
                postData.put("sim2Quality", localData.getString(localData.getColumnIndex("sim2Quality")));

                postData.put("activeSim", localData.getString(localData.getColumnIndex("activeSim")));
                postData.put("villageCode", localData.getString(localData.getColumnIndex("villageCode")));


            } catch (JSONException e) {
                Toast.makeText(this, "مشکل در فرمت اطلاعات", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }


            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    postUrl,
                    postData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            iv_uploading_anim_speed.setVisibility(View.INVISIBLE);
                            Toast.makeText(SpeedTestActivity.this, "اطلاعات شما با موفقیت در سرور ذخیره شد", Toast.LENGTH_SHORT).show();
                            dbHelper.ChangeOnlineStatus2(lastLocalId , "speed" , address);
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            iv_uploading_anim_speed.setVisibility(View.INVISIBLE);
                            tv_sendData.setVisibility(View.VISIBLE);
                            Log.d("######## SpeedError: " , error.toString());
                            Toast.makeText(SpeedTestActivity.this, "مشکل در ارسال به سرور . اطلاعات شما آرشیو شد", Toast.LENGTH_SHORT).show();
                        }
                    }
            );

            requestQueue.add(jsonObjectRequest);
        }

    }


    // set Data
    private HashMap getTelephonyData(){
        combinedMap.clear();
        combinedMap.putAll(telephonyData.initOrLessThanAndroid10(1));
        return combinedMap ;
    }

    private void findSpeedTestData(){

        HashMap speedTestData = webAppInterface.getSpeedTestResultFromServer();

        downloadSpeed = speedTestData.get("downloadSpeed").toString();
        uploadSpeed = speedTestData.get("uploadSpeed").toString();
        ping = speedTestData.get("ping").toString();
        jitter = speedTestData.get("jitter").toString();
    }

    private void findActiveDataSim() {
        subscriptionManager = (SubscriptionManager) this.getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "مجوز های لازم را به برنامه نداده اید ", Toast.LENGTH_SHORT).show();
            //return "0";
        }
        int dataSimSlot = 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            dataSimSlot = subscriptionManager.getDefaultDataSubscriptionId();
        }

        SubscriptionInfo subscriptionInfo = subscriptionManager.from(this).getActiveSubscriptionInfo(dataSimSlot);
        if (subscriptionInfo != null) {
            String operatorName = subscriptionInfo.getDisplayName().toString();
            if (operatorName.toLowerCase().contains("mci")){
                tv_speedMci.setBackgroundColor(getColor(R.color.colorPrimary));
                activeOprator = "MCI";
            } else if (operatorName.toLowerCase().contains("irancell")) {
                tv_speedMtn.setBackgroundColor(getColor(R.color.colorPrimary));
                activeOprator = "MTN";
            }else if (operatorName.toLowerCase().contains("rightel")) {
                tv_speedRightel.setBackgroundColor(getColor(R.color.colorPrimary));
                activeOprator = "rightel";
            }
            else if (operatorName.toLowerCase().contains("hiweb")) {
                tv_speedHiweb.setBackgroundColor(getColor(R.color.colorPrimary));
                activeOprator = "hiweb";
            }
            else if (operatorName.toLowerCase().contains("shatel")) {
                tv_speedShatel.setBackgroundColor(getColor(R.color.colorPrimary));
                activeOprator = "shatel";
            }else {
                activeOprator = "not Assigned";
            }
        } else {
            activeOprator = "not Assigned";
        }
    }

    public void setDataSim(View view) {
        activeOprator = view.getTag().toString();
        tv_speedMci.setBackgroundColor(Color.parseColor("#cccccc"));
        tv_speedMtn.setBackgroundColor(Color.parseColor("#cccccc"));
        tv_speedRightel.setBackgroundColor(Color.parseColor("#cccccc"));
        tv_speedHiweb.setBackgroundColor(Color.parseColor("#cccccc"));
        tv_speedShatel.setBackgroundColor(Color.parseColor("#cccccc"));
        tv_speedAdsl.setBackgroundColor(Color.parseColor("#cccccc"));
        view.setBackgroundColor(getColor(R.color.colorPrimary));
    }

    private void getLocationData(){
        gpsTracker = new GpsTracker(this , null , 5000 , 5);
        if (gpsTracker.canGetLocation()) {
            latitude = gpsTracker.getLatitude();
            longitude = gpsTracker.getLongitude();
        }else {
            gpsTracker.showGpsAlertDialog();
        }
    }

    public void VolleyPostObject() {
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        JSONObject postData = new JSONObject();

        try {

            postData.put("latitude", latitude);
            postData.put("longitude", longitude);
            postData.put("address", address);
            postData.put("testDate", System.currentTimeMillis() / 1000);

            postData.put("downSpeed", downloadSpeed);
            postData.put("upSpeed", uploadSpeed);
            postData.put("ping", ping);
            postData.put("jitter", ping);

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
                        Toast.makeText(SpeedTestActivity.this, "اطلاعات شما با موفقیت در سرور ذخیره شد", Toast.LENGTH_SHORT).show();
                        new Handler(Looper.getMainLooper()).post(new Runnable(){
                            @Override
                            public void run() {
                                tv_sendData.setVisibility(View.INVISIBLE);
                            }
                        });

                        gpsTracker.stopUsingGps();

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(SpeedTestActivity.this, "مشکل در ارسال اطلاعات، لطفا مجددا تلاش کنید", Toast.LENGTH_SHORT).show();
                        tv_sendData.setText("ذخیره و ارسال اطلاعات");

                        gpsTracker.stopUsingGps();

                    }
                }
        );

        requestQueue.add(jsonObjectRequest);

    }

    @SuppressLint("Range")
    public void SetLocalUserData() {
        Cursor cursor = dbHelper.GetUserData();

        if (cursor.getCount() > 0) {
            cursor.moveToFirst();
            api_token = cursor.getString(cursor.getColumnIndex("api_token"));

        } else {
            api_token = "NOT_AUTH_USER";
        }
        cursor.close();
    }

    private Boolean checkNet(){
        ConnectivityManager cm = (ConnectivityManager) this.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo nInfo = cm.getActiveNetworkInfo();
        return nInfo != null && nInfo.isAvailable() && nInfo.isConnected();
    }
    
        

}