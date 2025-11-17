package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.classes.TelephonyClass;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.services.GpsTracker;
import ir.gict.payeshapp.R;
import pl.droidsonroids.gif.GifImageView;


public class PointActivity extends AppCompatActivity  {
    String postUrl = "http://gict.ir/api/feedback";
    String sim1Oprator,sim2Oprator,details,androidVersion,phoneModel,address,api_token;
    String sim1Technology , sim2Technology;
    Integer sim1StrengthValue,sim2StrengthValue , barValue1 , barValue2;
    Double latitude,longitude;
    TextView sim1Strength , sim2Strength , sim1Tech , sim2Tech , tv_refreshParametersTxt , tv_refreshParametersBtn;
    TextView hc_signalLevelBarValue,hc_signalLevelTextValue ,hc_signalLevelFram;
    TextView hc_signalLevelBarValue2,hc_signalLevelTextValue2 ,hc_signalLevelFram2;
    ImageView sim1Logo,sim2Logo, iv_send_logo ;
    Button sim1Pr1, sim1Pr2, sim1Pr3, sim1Pr4, sim1Pr5, sim1Pr6, sim1Pr7, sim1Pr8;
    Button sim2Pr1, sim2Pr2, sim2Pr3, sim2Pr4, sim2Pr5, sim2Pr6, sim2Pr7, sim2Pr8;
    ConstraintLayout sim1panel,sim2panel;
    RequestQueue requestQueue;
    ProgressBar progressBar;
    GpsTracker gpsTracker;
    TelephonyClass telephonyData;
    Map telephonyDataMap,sim1TelephonyMapForOfflineAndVolley,sim2TelephonyMapForOfflineAndVolley ;
    Handler handler ;
    Runnable runnable ;
    DatabaseHelper dbHelper ;
    Integer ssGoodRang , ssMidRang ,ssGoodRang2 , ssMidRang2 ;
    ViewGroup.LayoutParams param ,param2 ;
    GifImageView giv_loading1, giv_loading2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_point);

        if (!hasPermissions()) {
            ActivityCompat.requestPermissions(
                    this, new String[]
                            {
                                    Manifest.permission.READ_PHONE_STATE,
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.INTERNET
                            }, PackageManager.PERMISSION_GRANTED
            );
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    finish();
                    startActivity(getIntent());
                }
            }, 2000);

        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        sim1Logo = findViewById(R.id.iv_sim1Logo);
        sim2Logo = findViewById(R.id.iv_sim2Logo);
        sim1Strength = findViewById(R.id.tv_sim1Strength);
        sim2Strength = findViewById(R.id.tv_sim2Strength);
        sim1panel = findViewById(R.id.sim1panel);
        sim2panel = findViewById(R.id.sim2panel);
        sim1Tech = findViewById(R.id.tv_sim1Tech);
        sim2Tech = findViewById(R.id.tv_sim2Tech);
        progressBar = findViewById(R.id.sendProgress);
        hc_signalLevelBarValue = findViewById(R.id.hc_signalLevelBarValue);
        hc_signalLevelTextValue = findViewById(R.id.hc_signalLevelTextValue);
        hc_signalLevelFram = findViewById(R.id.hc_signalLevelFram);
        hc_signalLevelBarValue2 = findViewById(R.id.hc_signalLevelBarValue2);
        hc_signalLevelTextValue2 = findViewById(R.id.hc_signalLevelTextValue2);
        hc_signalLevelFram2 = findViewById(R.id.hc_signalLevelFram2);

        sim1Pr1 = findViewById(R.id.sim1pr1);sim1Pr2 = findViewById(R.id.sim1pr2);
        sim1Pr3 = findViewById(R.id.sim1pr3);sim1Pr4 = findViewById(R.id.sim1pr4);
        sim1Pr5 = findViewById(R.id.sim1pr5);sim1Pr6 = findViewById(R.id.sim1pr6);
        sim1Pr7 = findViewById(R.id.sim1pr7);sim1Pr8 = findViewById(R.id.sim1pr8);

        sim2Pr1 = findViewById(R.id.sim2pr1);sim2Pr2 = findViewById(R.id.sim2pr2);
        sim2Pr3 = findViewById(R.id.sim2pr3);sim2Pr4 = findViewById(R.id.sim2pr4);
        sim2Pr5 = findViewById(R.id.sim2pr5);sim2Pr6 = findViewById(R.id.sim2pr6);
        sim2Pr7 = findViewById(R.id.sim2pr7);sim2Pr8 = findViewById(R.id.sim2pr8);
        tv_refreshParametersTxt = findViewById(R.id.tv_refreshParametersTxt) ;
        tv_refreshParametersBtn = findViewById(R.id.tv_refreshParametersBtn) ;
        giv_loading1 = findViewById(R.id.giv_loading1) ;
        giv_loading2 = findViewById(R.id.giv_loading2) ;

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                giv_loading1.setVisibility(View.INVISIBLE);
                giv_loading2.setVisibility(View.INVISIBLE);
            }
        }, 4000);
        iv_send_logo = findViewById(R.id.iv_send_logo);

        gpsTracker = new GpsTracker(this , null , 5000 , 5); // call gps tracker and start service

        if (!gpsTracker.canGetLocation()) {
            gpsTracker.showGpsAlertDialog(); // show gps Alert dialog
        }

        requestQueue = Volley.newRequestQueue(getApplicationContext());
        androidVersion = String.valueOf(Build.VERSION.RELEASE);
        phoneModel = Build.MANUFACTURER + " - " + Build.MODEL;
        telephonyData = new TelephonyClass(this);
        try {
            setInitialTelephony();
            findNumberOfSlots();
        }catch (Exception e){}

        handler = new Handler();

        final int delay = 2000;
        runnable = new Runnable() {
            public void run() {
                try {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
                        setSim1TelephonyData();
                        setSim2TelephonyData();
                    }else {
                        setInitialTelephony();
                    }

                }catch (Exception e){}
                handler.postDelayed(this, delay);
            }
        };
        handler.postDelayed(runnable, delay);
        dbHelper = new DatabaseHelper(this);
        SetLocalUserData();

    }

    private void setSim1TelephonyData() {
        try {

            telephonyDataMap = telephonyData.CallbackSim1(2); // تعداد سمپل ها به صورت فرضی 2 ارسال شد تا اطلاعات متنی کل سلول ها نیازی به دریافت نداشت);
            sim1Oprator = String.valueOf(telephonyDataMap.get("sim1Oprator"));

            sim1Technology = String.valueOf(telephonyDataMap.get("sim1Tech"));
            sim1StrengthValue = Integer.valueOf(telephonyDataMap.get("sim1SignalStrength").toString());

            if (sim1StrengthValue >= -140 && sim1StrengthValue <= -49) {
                hc_signalLevelTextValue.setText(String.valueOf(sim1StrengthValue));
                barValue1 = Math.round(((float) (sim1StrengthValue + 140) / 90 * (float) hc_signalLevelFram.getWidth()));
            } else {
                hc_signalLevelTextValue.setText("0");
                barValue1 = 0;
            }

            param = hc_signalLevelBarValue.getLayoutParams();
            param.width = barValue1;
            hc_signalLevelBarValue.setLayoutParams(param);


            if (sim1Oprator == "MCI") {
                sim1Logo.setImageResource(R.drawable.mcilogo);
                sim1panel.setBackgroundResource(R.drawable.roundbgmci);
            }
            if (sim1Oprator == "MTN") {
                sim1Logo.setImageResource(R.drawable.mtnlogo);
                sim1panel.setBackgroundResource(R.drawable.roundbgmtn);
            }
            if (sim1Oprator == "Hiweb") {
                sim1Logo.setImageResource(R.drawable.hiweblogo);
                sim1panel.setBackgroundResource(R.drawable.roundbghiweb);
            }


            sim1Strength.setText(String.valueOf(sim1StrengthValue));
            sim1Tech.setText(sim1Technology);
            sim1Pr1.setText("Cid: " + String.valueOf(telephonyDataMap.get("sim1CellId")));
            sim1Pr2.setText("Lac: " + String.valueOf(telephonyDataMap.get("sim1Lac")));
            sim1Pr3.setText("Arfcn: " + String.valueOf(telephonyDataMap.get("sim1Arfcn")));
            sim1Pr4.setText("Level: " + String.valueOf(telephonyDataMap.get("sim1Level")));
            sim1Pr5.setText("Asu: " + String.valueOf(telephonyDataMap.get("sim1Asu")));
            sim1Pr6.setText("Site: " + String.valueOf(telephonyDataMap.get("sim1SiteId")));
            sim1Pr7.setText("Mnc: " + String.valueOf(telephonyDataMap.get("sim1Mnc")));

            if (sim1Technology.equals("4G")) {
                sim1Pr8.setText("rsrq: " + String.valueOf(telephonyDataMap.get("sim1Quality")));
                ssGoodRang = -108;
                ssMidRang = -116;
            } else if (sim1Technology.equals("3G")) {
                sim1Pr8.setText("Ec/No: " + String.valueOf(telephonyDataMap.get("sim1Quality")));
                ssGoodRang = -105;
                ssMidRang = -113;
            } else if (sim1Technology.equals("2G")) {
                sim1Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang = -90;
                ssMidRang = -93;
            } else {// for No sim
                sim1Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang = -90;
                ssMidRang = -93;
            }
            if (sim1StrengthValue > -140 && sim1StrengthValue < ssMidRang) {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
            } else if (sim1StrengthValue >= ssMidRang && sim1StrengthValue < ssGoodRang) {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.mid_round_background);
            } else if (sim1StrengthValue >= ssGoodRang && sim1StrengthValue < -49) {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.good_round_background);
            } else {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
            }
        } catch (Exception e) {
            Log.d("#eeeeeee " , e.toString());
            Log.d("#eeeeeee " , telephonyDataMap.toString());
//            Toast.makeText(this, "مشکل در واکشی اطلاعات", Toast.LENGTH_SHORT).show();
        }
        
    }

    private void setSim2TelephonyData() {
        try {

            telephonyDataMap = telephonyData.CallbackSim2(2 ); // تعداد سمپل ها به صورت فرضی 2 ارسال شد تا اطلاعات متنی کل سلول ها نیازی به دریافت نداشت
            sim2Oprator = String.valueOf(telephonyDataMap.get("sim2Oprator"));
            sim2Technology = String.valueOf(telephonyDataMap.get("sim2Tech"));

            sim2StrengthValue = Integer.valueOf(telephonyDataMap.get("sim2SignalStrength").toString());

            if (sim2StrengthValue >= -140 && sim2StrengthValue <= -49) {
                hc_signalLevelTextValue2.setText(String.valueOf(sim2StrengthValue));
                barValue2 = Math.round(((float) (sim2StrengthValue + 140) / 90 * (float) hc_signalLevelFram.getWidth()));
            } else {
                hc_signalLevelTextValue2.setText("0");
                barValue2 = 0;
            }

            param2 = hc_signalLevelBarValue2.getLayoutParams();
            param2.width = barValue2;
            hc_signalLevelBarValue2.setLayoutParams(param2);

            if (sim2Oprator == "MCI") {
                sim2Logo.setImageResource(R.drawable.mcilogo);
                sim2panel.setBackgroundResource(R.drawable.roundbgmci);
            }
            if (sim2Oprator == "MTN") {
                sim2Logo.setImageResource(R.drawable.mtnlogo);
                sim2panel.setBackgroundResource(R.drawable.roundbgmtn);
            }
            if (sim2Oprator == "Hiweb") {
                sim2Logo.setImageResource(R.drawable.hiweblogo);
                sim2panel.setBackgroundResource(R.drawable.roundbghiweb);
            }

            sim2Strength.setText(String.valueOf(sim2StrengthValue));
            sim2Tech.setText(sim2Technology);
            sim2Pr1.setText("Cid: " + String.valueOf(telephonyDataMap.get("sim2CellId")));
            sim2Pr2.setText("Lac: " + String.valueOf(telephonyDataMap.get("sim2Lac")));
            sim2Pr3.setText("Arfcn: " + String.valueOf(telephonyDataMap.get("sim2Arfcn")));

            sim2Pr4.setText("Level: " + String.valueOf(telephonyDataMap.get("sim2Level")));

            sim2Pr5.setText("Asu: " + String.valueOf(telephonyDataMap.get("sim2Asu")));

            sim2Pr6.setText("Site: " + String.valueOf(telephonyDataMap.get("sim2SiteId")));

            sim2Pr7.setText("Mnc: " + String.valueOf(telephonyDataMap.get("sim2Mnc")));

            if (sim2Technology.equals("4G")) {
                sim2Pr8.setText("rsrq: " + String.valueOf(telephonyDataMap.get("sim2Quality")));
                ssGoodRang2 = -108;
                ssMidRang2 = -116;
            } else if (sim2Technology.equals("3G")) {
                sim2Pr8.setText("Ec/No: " + String.valueOf(telephonyDataMap.get("sim2Quality")));
                ssGoodRang2 = -105;
                ssMidRang2 = -113;
            } else if (sim2Technology.equals("2G")) {
                sim2Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang2 = -90;
                ssMidRang2 = -93;
            } else {// for No sim
                sim2Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang2 = -90;
                ssMidRang2 = -93;
            }

            if (sim2StrengthValue > -140 && sim2StrengthValue < ssMidRang2) {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
            } else if (sim2StrengthValue >= ssMidRang2 && sim2StrengthValue < ssGoodRang2) {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.mid_round_background);
            } else if (sim2StrengthValue >= ssGoodRang2 && sim2StrengthValue < -49) {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.good_round_background);
            } else {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
            }
        } catch (Exception e) {
        }
        
    }

    private void setInitialTelephony(){
        try {
            telephonyDataMap = telephonyData.initOrLessThanAndroid10(0);
            sim1Oprator = String.valueOf(telephonyDataMap.get("sim1Oprator"));
            sim2Oprator = String.valueOf(telephonyDataMap.get("sim2Oprator"));

            sim1Technology = String.valueOf(telephonyDataMap.get("sim1Tech"));
            sim2Technology = String.valueOf(telephonyDataMap.get("sim2Tech"));
            sim1StrengthValue = Integer.valueOf(telephonyDataMap.get("sim1SignalStrength").toString());
            sim2StrengthValue = Integer.valueOf(telephonyDataMap.get("sim2SignalStrength").toString());

            if (sim1StrengthValue >= -140 &&  sim1StrengthValue <= -49){
                hc_signalLevelTextValue.setText(String.valueOf(sim1StrengthValue));
                barValue1 = Math.round(((float)(sim1StrengthValue+140)/90 *  (float) hc_signalLevelFram.getWidth())) ;
            }else {
                hc_signalLevelTextValue.setText("0");
                barValue1 = 0 ;
            }
            if (sim2StrengthValue >= -140 &&  sim2StrengthValue <= -49){
                hc_signalLevelTextValue2.setText(String.valueOf(sim2StrengthValue));
                barValue2 = Math.round(((float)(sim2StrengthValue+140)/90 *  (float) hc_signalLevelFram.getWidth())) ;
            }else {
                hc_signalLevelTextValue2.setText("0");
                barValue2 = 0 ;
            }
            param = hc_signalLevelBarValue.getLayoutParams();
            param.width = barValue1;
            hc_signalLevelBarValue.setLayoutParams(param);
            param2 = hc_signalLevelBarValue2.getLayoutParams();
            param2.width = barValue2;
            hc_signalLevelBarValue2.setLayoutParams(param2);



            if (sim1Oprator == "MCI") {
                sim1Logo.setImageResource(R.drawable.mcilogo);
                sim1panel.setBackgroundResource(R.drawable.roundbgmci);
            }
            if (sim1Oprator == "MTN") {
                sim1Logo.setImageResource(R.drawable.mtnlogo);
                sim1panel.setBackgroundResource(R.drawable.roundbgmtn);
            }
            if (sim1Oprator == "Hiweb") {
                sim1Logo.setImageResource(R.drawable.hiweblogo);
                sim1panel.setBackgroundResource(R.drawable.roundbghiweb);
            }
            if (sim2Oprator == "MCI") {
                sim2Logo.setImageResource(R.drawable.mcilogo);
                sim2panel.setBackgroundResource(R.drawable.roundbgmci);
            }
            if (sim2Oprator == "MTN") {
                sim2Logo.setImageResource(R.drawable.mtnlogo);
                sim2panel.setBackgroundResource(R.drawable.roundbgmtn);
            }
            if (sim2Oprator == "Hiweb") {
                sim2Logo.setImageResource(R.drawable.hiweblogo);
                sim2panel.setBackgroundResource(R.drawable.roundbghiweb);
            }

            sim1Strength.setText(String.valueOf(sim1StrengthValue));
            sim2Strength.setText(String.valueOf(sim2StrengthValue));
            sim1Tech.setText(sim1Technology);
            sim2Tech.setText(sim2Technology);

            sim1Pr1.setText("Cid: " + String.valueOf(telephonyDataMap.get("sim1CellId")));
            sim2Pr1.setText("Cid: " + String.valueOf(telephonyDataMap.get("sim2CellId")));

            sim1Pr2.setText("Lac: " + String.valueOf(telephonyDataMap.get("sim1Lac")));
            sim2Pr2.setText("Lac: " + String.valueOf(telephonyDataMap.get("sim2Lac")));
            sim1Pr3.setText("Arfcn: " + String.valueOf(telephonyDataMap.get("sim1Arfcn")));
            sim2Pr3.setText("Arfcn: " + String.valueOf(telephonyDataMap.get("sim2Arfcn")));

            sim1Pr4.setText("Level: " + String.valueOf(telephonyDataMap.get("sim1Level")));
            sim2Pr4.setText("Level: " + String.valueOf(telephonyDataMap.get("sim2Level")));

            sim1Pr5.setText("Asu: " + String.valueOf(telephonyDataMap.get("sim1Asu")));
            sim2Pr5.setText("Asu: " + String.valueOf(telephonyDataMap.get("sim2Asu")));

            sim1Pr6.setText("Site: " + String.valueOf(telephonyDataMap.get("sim1SiteId")));
            sim2Pr6.setText("Site: " + String.valueOf(telephonyDataMap.get("sim2SiteId")));

            sim1Pr7.setText("Mnc: " + String.valueOf(telephonyDataMap.get("sim1Mnc")));
            sim2Pr7.setText("Mnc: " + String.valueOf(telephonyDataMap.get("sim2Mnc")));

            if (sim1Technology.equals("4G")) {
                sim1Pr8.setText("rsrq: " + String.valueOf(telephonyDataMap.get("sim1Quality")));
                ssGoodRang = -108 ; ssMidRang = -116 ;
            } else if(sim1Technology.equals("3G")){
                sim1Pr8.setText("Ec/No: " + String.valueOf(telephonyDataMap.get("sim1Quality")));
                ssGoodRang = -105 ; ssMidRang = -113 ;
            } else if(sim1Technology.equals("2G")){
                sim1Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang = -90 ; ssMidRang = -93 ;
            } else {// for No sim
                sim1Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang = -90 ; ssMidRang = -93 ;
            }
            if (sim1StrengthValue > -140 && sim1StrengthValue < ssMidRang) {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
            } else if (sim1StrengthValue >= ssMidRang && sim1StrengthValue < ssGoodRang) {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.mid_round_background);
            } else if (sim1StrengthValue >= ssGoodRang && sim1StrengthValue < -49) {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.good_round_background);
            }else {
                hc_signalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
            }

            if (sim2Technology.equals("4G")) {
                sim2Pr8.setText("rsrq: " + String.valueOf(telephonyDataMap.get("sim2Quality")));
                ssGoodRang2 = -108 ; ssMidRang2 = -116 ;
            } else if(sim2Technology.equals("3G")){
                sim2Pr8.setText("Ec/No: " + String.valueOf(telephonyDataMap.get("sim2Quality")));
                ssGoodRang2 = -105 ; ssMidRang2 = -113 ;
            } else if(sim2Technology.equals("2G")){
                sim2Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang2 = -90 ; ssMidRang2 = -93 ;
            } else {// for No sim
                sim2Pr8.setVisibility(View.INVISIBLE);
                ssGoodRang2 = -90 ; ssMidRang2 = -93 ;
            }

            if (sim2StrengthValue > -140 && sim2StrengthValue < ssMidRang2) {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
            } else if (sim2StrengthValue >= ssMidRang2 && sim2StrengthValue < ssGoodRang2) {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.mid_round_background);
            } else if (sim2StrengthValue >= ssGoodRang2 && sim2StrengthValue < -49) {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.good_round_background);
            }else {
                hc_signalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
            }

//            if (Integer.parseInt(String.valueOf(telephonyDataMap.get("simNumber"))) < 3) {
//                sim2panel.setVisibility(View.INVISIBLE);
//            }

        } catch (Exception e) {

        }



    }

    private void findNumberOfSlots(){
        Map slotsDataMap;
        slotsDataMap = telephonyData.findSlotsData() ;

        if (Integer.valueOf(slotsDataMap.get("numOfActiveSimCard").toString()) == 1){
            sim2panel.setVisibility(View.INVISIBLE);
        }else if(Integer.valueOf(slotsDataMap.get("numOfActiveSimCard").toString()) == 0){
            sim1panel.setVisibility(View.INVISIBLE);
            sim2panel.setVisibility(View.INVISIBLE);
        }
    }

    public boolean hasPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
        ) {
            return false;
        } else {
            return true;
        }
    }

    public void ConnectToApi(View view) {

        if (gpsTracker.canGetLocation()) {
            latitude = gpsTracker.getLatitude();
            longitude = gpsTracker.getLongitude();
            if (latitude == 0 || latitude== null)  {
                Toast.makeText(this, "دستگاه شما نتوانست اطلاعات مکانی را به درستی مشخص کند . لطفا مجددا تلاش کنید", Toast.LENGTH_SHORT).show();
            } else {

                if (IsConnectedToInternet()) {
                    GetAddressText();
                } else {
                    Toast.makeText(this, "اتصال با اینترنت برقرار نیست , اطلاعات شما آرشیو میشود", Toast.LENGTH_LONG).show();
                    StoreOfflineAndVolleyOnline();
                }
            }
        } else {
            gpsTracker.showGpsAlertDialog();
        }
    }

    private void GetAddressText(){
        iv_send_logo.setVisibility(View.INVISIBLE);
        progressBar.setVisibility(View.VISIBLE);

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
                            StoreOfflineAndVolleyOnline();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            address = "نامعتبر";
                            StoreOfflineAndVolleyOnline();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        address = "نامشخص";
                        StoreOfflineAndVolleyOnline();
                    }
                });
        queue.add(requestTextAddress);

    }

    private void StoreOfflineAndVolleyOnline() {


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
            sim1TelephonyMapForOfflineAndVolley = telephonyData.CallbackSim1(1);
            sim2TelephonyMapForOfflineAndVolley = telephonyData.CallbackSim2(1);
        }else {
            telephonyDataMap = telephonyData.initOrLessThanAndroid10(1);
        }
        dbHelper = new DatabaseHelper(this);
        if (IsConnectedToInternet()) {
            RequestQueue requestQueue = Volley.newRequestQueue(this);

            JSONObject postData = new JSONObject();
            try {
                postData.put("latitude", latitude);
                postData.put("longitude", longitude);
                postData.put("address", address);
                postData.put("phoneModel", phoneModel);
                postData.put("apiLevel", androidVersion);
                postData.put("api_token" , api_token);
                postData.put("testDate", System.currentTimeMillis() / 1000);
                postData.put("appVersion", BuildConfig.VERSION_NAME + "(" + String.valueOf(BuildConfig.VERSION_CODE) + ")");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    postData.put("sim1Oprator", String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1Oprator")));
                    postData.put("sim2Oprator", String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2Oprator")));
                    postData.put("allDetail", String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("allDetail")));
                    postData.put("sim1SignalStrength", Integer.parseInt(String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1SignalStrength"))));
                    postData.put("sim2SignalStrength", Integer.parseInt(String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2SignalStrength"))));
                    postData.put("sim1Tech", String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1Tech")));
                    postData.put("sim2Tech", String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2Tech")));
                    postData.put("sim1Lac", Integer.parseInt(String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1Lac"))));
                    postData.put("sim2Lac", Integer.parseInt(String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2Lac"))));
                    postData.put("sim1Cid", Integer.parseInt(String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1CellId"))));
                    postData.put("sim2Cid", Integer.parseInt(String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2CellId"))));
                    postData.put("sim1SiteId", Integer.parseInt(String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1SiteId"))));
                    postData.put("sim2SiteId", Integer.parseInt(String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2SiteId"))));
                    postData.put("sim1ASU", Integer.parseInt(String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1Asu"))));
                    postData.put("sim2ASU", Integer.parseInt(String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2Asu"))));

                    postData.put("sim1Quality", Integer.parseInt(String.valueOf(sim1TelephonyMapForOfflineAndVolley.get("sim1Quality"))));
                    postData.put("sim2Quality", Integer.parseInt(String.valueOf(sim2TelephonyMapForOfflineAndVolley.get("sim2Quality"))));
                }else{
                    postData.put("sim1Oprator", String.valueOf(telephonyDataMap.get("sim1Oprator")));
                    postData.put("sim2Oprator", String.valueOf(telephonyDataMap.get("sim2Oprator")));
                    postData.put("allDetail", String.valueOf(telephonyDataMap.get("allDetail")));
                    postData.put("sim1SignalStrength", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim1SignalStrength"))));
                    postData.put("sim2SignalStrength", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim2SignalStrength"))));
                    postData.put("sim1Tech", String.valueOf(telephonyDataMap.get("sim1Tech")));
                    postData.put("sim2Tech", String.valueOf(telephonyDataMap.get("sim2Tech")));
                    postData.put("sim1Lac", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim1Lac"))));
                    postData.put("sim2Lac", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim2Lac"))));
                    postData.put("sim1Cid", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim1CellId"))));
                    postData.put("sim2Cid", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim2CellId"))));
                    postData.put("sim1SiteId", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim1SiteId"))));
                    postData.put("sim2SiteId", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim2SiteId"))));
                    postData.put("sim1ASU", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim1Asu"))));
                    postData.put("sim2ASU", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim2Asu"))));

                    postData.put("sim1Quality", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim1Quality"))));
                    postData.put("sim2Quality", Integer.parseInt(String.valueOf(telephonyDataMap.get("sim2Quality"))));
                }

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
                            progressBar.setVisibility(View.INVISIBLE);
                            iv_send_logo.setVisibility(View.VISIBLE);
                            Toast.makeText(PointActivity.this, "اطلاعات شما با موفقیت در سرور ذخیره شد", Toast.LENGTH_SHORT).show();

                            dbHelper.InsertPointTestToLocalDb(sim1TelephonyMapForOfflineAndVolley,
                                    sim2TelephonyMapForOfflineAndVolley ,
                                    latitude.toString(),
                                    longitude.toString(),
                                    androidVersion,
                                    phoneModel,
                                    1 ,
                                    1,
                                    address);
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            progressBar.setVisibility(View.INVISIBLE);
                            iv_send_logo.setVisibility(View.VISIBLE);

//                        Toast.makeText(MainActivity.this,String.valueOf(postData) , Toast.LENGTH_LONG).show();

                            Toast.makeText(PointActivity.this, "مشکل در ارسال به سرور . اطلاعات شما آرشیو شد", Toast.LENGTH_SHORT).show();
                            dbHelper.InsertPointTestToLocalDb(sim1TelephonyMapForOfflineAndVolley ,sim2TelephonyMapForOfflineAndVolley,latitude.toString(),longitude.toString(),androidVersion,phoneModel,1 , 0,address);

                        }
                    }
            );

            requestQueue.add(jsonObjectRequest);
        }
        else {
            dbHelper.InsertPointTestToLocalDb(sim1TelephonyMapForOfflineAndVolley ,sim2TelephonyMapForOfflineAndVolley,latitude.toString(),longitude.toString(),androidVersion,phoneModel,1 , 0,"آدرس/توضیحات");
        }
        dbHelper.close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gpsTracker.stopUsingGps();
        handler.removeCallbacks(runnable);
        finish();
    }

    public void finishActivity(View view) {
        handler.removeCallbacks(runnable);
        finish();
    }

    public void ShowDetailActivity(View view) {
        Intent intent = new Intent(PointActivity.this, NeighborsActivity.class);
        intent.putExtra("details" , details);
        startActivity(intent);
    }

    public void RefreshData(View view) {
        finish();
        startActivity(getIntent());
    }

    public boolean IsConnectedToInternet() {

        ConnectivityManager cm = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) { return true;}
        else{return false; }
    }

    @SuppressLint("Range")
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

    //--------------------        -------------------------------
    //-------------------- extras -------------------------------
    //--------------------        -------------------------------
    public String getSim1IMSI() {
        String imsi = null;
        TelephonyManager tm = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
        try {
            Method getSubId = TelephonyManager.class.getMethod("getSubscriberId", int.class);
            SubscriptionManager sm = (SubscriptionManager) getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                return "";
            }
            imsi = (String) getSubId.invoke(tm, sm.getActiveSubscriptionInfoForSimSlotIndex(0).getSubscriptionId()); // Sim slot 1 IMSI
            return imsi;
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        return imsi;
    }
    public String getSim2IMSI() {
        String imsi = null;
        TelephonyManager tm = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
        try {
            Method getSubId = TelephonyManager.class.getMethod("getSubscriberId", int.class);
            SubscriptionManager sm = (SubscriptionManager) getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                return "";
            }
            imsi = (String) getSubId.invoke(tm, sm.getActiveSubscriptionInfoForSimSlotIndex(1).getSubscriptionId()); // Sim slot 2 IMSI
            return imsi;
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        return imsi;
    }


}