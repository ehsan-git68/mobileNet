package ir.gict.payeshapp.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.Random;

import ir.gict.payeshapp.R;
import ir.gict.payeshapp.WebAppInterface;
import ir.gict.payeshapp.classes.TelephonyClass;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.services.ForegroundService;
import ir.gict.payeshapp.services.GpsTracker;
import ir.gict.payeshapp.services.GpsTrackerForDrivetest;
import pl.droidsonroids.gif.GifImageView;

public class DriveActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper ;
    TextView   tv_sim1Tech  ,tv_sim1CellId , tv_sim1Oprator , tv_sim1Lac , tv_sim1Asu , tv_sim1Level,tv_sim1Quality   ;
    TextView tv_sim1HomeSimcard,tv_sim1CarrierSimcard,tv_sim1Roaming;
    TextView   tv_sim2Tech  ,tv_sim2CellId , tv_sim2Oprator , tv_sim2Lac , tv_sim2Asu , tv_sim2Level,tv_sim2Quality  ;
    TextView tv_sim2HomeSimcard,tv_sim2CarrierSimcard,tv_sim2Roaming;
    TextView driveText,bt_sim1OpratorDrive  ,tv_sampleCounter ,tv_currentLocation   ;
    TextView  tv_pauseDrivetest ,tv_pauseDrivetestTxt,tv_finishDrivetest,tv_finishDrivetestTxt, tv_restartDrivetest  ;
    TextView hc_DtSignalLevelBarValue,hc_DtSignalLevelTextValue ,hc_DtSignalLevelFrame;
    TextView hc_DtSignalLevelBarValue2,hc_DtSignalLevelTextValue2 ,hc_DtSignalLevelFrame2 ,tv_simChanger;
    Integer sim1SignalStrength = 0  , sim1SiteId = 0, sim1CID = 0, sim1ASU = 0, sim1Lac = 0, sim1SignalQual = 0, sim1Lvl = 0;
    Integer sim2SignalStrength = 0  , sim2SiteId = 0, sim2CID = 0, sim2ASU = 0, sim2Lac = 0, sim2SignalQual = 0, sim2Lvl = 0;
    TextView  tv_speedtestInBgTxt , tv_speedtestInBg;
    Integer sim1Mnc,sim2Mnc , routId, sim1StrengthValue,sim2StrengthValue;
    String sim1Tech,sim1Oprator ,androidVersion,phoneModel,sim1Technology;
    String sim2Tech,sim2Oprator,sim2Technology  ;
    ImageView iv_sim1LogoDrive ,  iv_sampleCounterCircle ,iv_circle_drive , car_stand;
    Boolean iAmTesting = false  , isPaused = false , backgroundSamplingEnabled ;
    GifImageView car_driving , sendDataGif;
    TelephonyClass telephony;
    GpsTrackerForDrivetest gpsTrackerForDrivetest;
    GpsTracker gpsTrackerForCurrentLocation;
    Map sim1TelephonyMap ,sim2TelephonyMap,telephonyDataMap,slotsDataMap ;
    Handler dtHandler ;
    Runnable dtGetDataRunnable ;
    Integer selectedMNC , savedCounter = 0 ;
    Cursor routCursor;
    JSONArray finalJson ;
    WebView map;
    Integer Bound2G1=-90,Bound2G2=-93,Bound3G1=-105,Bound3G2=-113,Bound4G1=-108,Bound4G2=-116 ;
    Integer sim1_ssGoodRang , sim1_ssMidRang,barValue1,sim2_ssGoodRang , sim2_ssMidRang,barValue2;
    ViewGroup.LayoutParams param,param2  ;
    ConstraintLayout cl_sim1Drive,cl_sim2Drive , cl_slot1Data, cl_slot2Data;
    GifImageView giv_loading;
    Boolean isShowCurrentLocation = false ;
    Boolean isBottomCurrentLocationActive = false ;

    private static final String ACTION_STOP_LISTEN = "action_stop_listen";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drive);
        tv_sim1CellId = findViewById(R.id.tv_sim1CellId);
        tv_sim2CellId = findViewById(R.id.tv_sim2CellId);
        tv_sim1Tech = findViewById(R.id.tv_sim1Tech);
        tv_sim2Tech = findViewById(R.id.tv_sim2Tech);
        tv_sim1Quality = findViewById(R.id.tv_sim1Quality);
        tv_sim2Quality = findViewById(R.id.tv_sim2Quality);
        driveText = findViewById(R.id.dt_sendParamTxt);
        iv_circle_drive = findViewById(R.id.iv_circle_drive);

        car_driving = findViewById(R.id.car_driving);
        car_stand = findViewById(R.id.car_stand);
        tv_pauseDrivetest = findViewById(R.id.tv_pauseDrivetest);
        tv_finishDrivetestTxt = findViewById(R.id.tv_finishDrivetestTxt);
        tv_finishDrivetest = findViewById(R.id.tv_finishDrivetest);
        tv_pauseDrivetestTxt = findViewById(R.id.tv_pauseDrivetestTxt);
        tv_restartDrivetest = findViewById(R.id.tv_restartDrivetest);
        iv_sampleCounterCircle = findViewById(R.id.iv_sampleCounterCircle);
        tv_sampleCounter = findViewById(R.id.tv_sampleCounter);
        sendDataGif  = findViewById(R.id.sendDataGif);
        tv_sim1Oprator  = findViewById(R.id.tv_sim1Oprator);
        tv_sim2Oprator  = findViewById(R.id.tv_sim2Oprator);
        tv_sim1Lac  = findViewById(R.id.tv_sim1Lac);
        tv_sim2Lac  = findViewById(R.id.tv_sim2Lac);
        tv_sim1Asu  = findViewById(R.id.tv_sim1Asu);
        tv_sim2Asu  = findViewById(R.id.tv_sim2Asu);
        tv_sim1Level  = findViewById(R.id.tv_sim1Level);
        tv_sim2Level  = findViewById(R.id.tv_sim2Level);
        tv_speedtestInBgTxt  = findViewById(R.id.tv_speedtestInBgTxt);
        tv_speedtestInBg  = findViewById(R.id.tv_speedtestInBg);
        tv_sim1Roaming  = findViewById(R.id.tv_sim1Roaming);
        tv_sim1HomeSimcard  = findViewById(R.id.tv_sim1HomeSimcard);
        tv_sim1CarrierSimcard  = findViewById(R.id.tv_sim1CarrierSimcard);
        tv_sim2Roaming  = findViewById(R.id.tv_sim2Roaming);
        tv_sim2HomeSimcard  = findViewById(R.id.tv_sim2HomeSimcard);
        tv_sim2CarrierSimcard  = findViewById(R.id.tv_sim2CarrierSimcard);
        hc_DtSignalLevelBarValue  = findViewById(R.id.hc_DtSignalLevelBarValue);
        hc_DtSignalLevelTextValue  = findViewById(R.id.hc_DtSignalLevelTextValue);
        hc_DtSignalLevelFrame  = findViewById(R.id.hc_DtSignalLevelFrame);
        hc_DtSignalLevelBarValue2  = findViewById(R.id.hc_DtSignalLevelBarValue2);
        hc_DtSignalLevelTextValue2  = findViewById(R.id.hc_DtSignalLevelTextValue2);
        hc_DtSignalLevelFrame2  = findViewById(R.id.hc_DtSignalLevelFrame2);
        cl_sim1Drive  = findViewById(R.id.cl_sim1Drive);
        cl_sim2Drive  = findViewById(R.id.cl_sim2Drive);
        tv_simChanger  = findViewById(R.id.tv_simChanger);
        giv_loading = findViewById(R.id.giv_loading) ;
        cl_slot1Data = findViewById(R.id.cl_slot1Data) ;
        cl_slot2Data = findViewById(R.id.cl_slot2Data) ;
        tv_currentLocation = findViewById(R.id.tv_currentLocation) ;

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                giv_loading.setVisibility(View.INVISIBLE);
            }
        }, 4000);

        // init gps check and alert
        GpsTracker gpstracker = new GpsTracker(this , map , 5000 ,5 );
        if (!gpstracker.canGetLocation()) {
            gpstracker.showGpsAlertDialog();
        }
        gpstracker.stopUsingGps();

        dbHelper = new DatabaseHelper( this);
        try {
            dbHelper.updateDatabase();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String bgSamplStat = dbHelper.GetSetting("backgroundSampling");

        if (bgSamplStat.equals("1")){backgroundSamplingEnabled = true;}else{backgroundSamplingEnabled = false;}

        telephony = new TelephonyClass(this);

        try {
            setInitialTelephony();
        }catch (Exception e){
            Log.d("$$$$$$ to run init SetTelephony: " ,e.toString() );
        }

        findNumberOfSlots();

        dtHandler = new Handler();
        final int delay = 2000;
        dtGetDataRunnable = new Runnable() {
            public void run() {
                try {
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        setSim1TelephonyData();
                        setSim2TelephonyData();
                    }else {
                        setInitialTelephony();
                    }
                }catch (Exception e){
                    Log.d("$$$$$$ to run SetTelephony: " ,e.toString() );
                }
                dtHandler.postDelayed(this, delay);
            }
        };
        dtHandler.postDelayed(dtGetDataRunnable, delay);

        androidVersion = String.valueOf(Build.VERSION.RELEASE);
        phoneModel = Build.MANUFACTURER + " - " + Build.MODEL;
        routId = new Random().nextInt(999999999);
        tv_sampleCounter.setText("0");

        try {
            ShowMapWhileTesting();
        }catch (Exception e ){
            Log.d("#driveeee" , e.toString()) ;
        }
        tv_currentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isBottomCurrentLocationActive =! isBottomCurrentLocationActive;
                showCurrentLocation("locationBtn");
            }
        });

    }

    public void setSim2TelephonyData(){
        sim2TelephonyMap = telephony.CallbackSim2(2 ); // تعداد سمپل ها به صورت فرضی 2 ارسال شد تا اطلاعات متنی کل سلول ها نیازی به دریافت نداشت
        sim2Oprator = String.valueOf(sim2TelephonyMap.get("sim2Oprator"));
        sim2Technology = String.valueOf(sim2TelephonyMap.get("sim2Tech"));
        sim2Mnc = (int)(sim2TelephonyMap.get("sim2Mnc"));

        tv_sim2Tech.setText(String.valueOf(sim2TelephonyMap.get("sim2Tech")));
        sim2SignalStrength = (int)sim2TelephonyMap.get("sim2SignalStrength");
        tv_sim2CellId.setText("\uf519 : "+String.valueOf(sim2TelephonyMap.get("sim2SiteId")));
        if (String.valueOf(sim2TelephonyMap.get("sim2Tech")) == "4G") {
            tv_sim2Quality.setText("Quality : "+String.valueOf(sim2TelephonyMap.get("sim2Quality")));
        }else {
            tv_sim2Quality.setText("Quality : -");
        }
        sim2Technology = String.valueOf(sim2TelephonyMap.get("sim2Tech"));
        sim2StrengthValue = Integer.valueOf(sim2TelephonyMap.get("sim2SignalStrength").toString());
        if (sim2Technology.equals("4G")) {
            sim2_ssGoodRang = -108 ; sim2_ssMidRang = -116 ;
        } else {
            if (sim2Technology.equals("3G")) {
                sim2_ssGoodRang = -105 ; sim2_ssMidRang = -113 ;
            }else if (sim2Technology.equals("2G")) {
                sim2_ssGoodRang = -90 ; sim2_ssMidRang = -93 ;
            }else { // for No sim
                sim2_ssGoodRang = -90 ; sim2_ssMidRang = -93 ;
            }
        }
        if (sim2StrengthValue >= -140 &&  sim2StrengthValue <= -49){
            hc_DtSignalLevelTextValue2.setText(String.valueOf(sim2StrengthValue));
            barValue2 = Math.round(((float)(sim2StrengthValue+140)/90 *  (float) hc_DtSignalLevelFrame2.getWidth())) ;
        }else {
            hc_DtSignalLevelTextValue2.setText("No Signal");
            barValue2 = 0 ;
        }
        param2 = hc_DtSignalLevelBarValue2.getLayoutParams();
        param2.width = barValue2;
        hc_DtSignalLevelBarValue2.setLayoutParams(param2);
        if (sim2StrengthValue > -140 && sim2StrengthValue < sim2_ssMidRang) {
            hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
        } else if (sim2StrengthValue >= sim2_ssMidRang && sim2StrengthValue < sim2_ssGoodRang) {
            hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.mid_round_background);
        } else if (sim2StrengthValue >= sim2_ssGoodRang && sim2StrengthValue < -49) {
            hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.good_round_background);
        }else {
            hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
        }
        sim2ASU = (int)sim2TelephonyMap.get("sim2Asu");
        sim2Lvl = (int)sim2TelephonyMap.get("sim2Level");
        sim2CID = (int)sim2TelephonyMap.get("sim2CellId");
        sim2Lac = (int)sim2TelephonyMap.get("sim2Lac");
        sim2SiteId = (int)sim2TelephonyMap.get("sim2SiteId");
        sim2Tech = String.valueOf(sim2TelephonyMap.get("sim2Tech"));

        tv_sim2Oprator.setText("oprator : "+sim2Oprator);
        tv_sim2Lac.setText("LAC : "+String.valueOf(sim2Lac));
        tv_sim2Asu.setText("ASU : "+String.valueOf(sim2ASU));
        tv_sim2Level.setText("Level : "+String.valueOf(sim2Lvl));

    }
    public void setSim1TelephonyData() {

        sim1TelephonyMap = telephony.CallbackSim1(2); // تعداد سمپل ها به صورت فرضی 2 ارسال شد تا اطلاعات متنی کل سلول ها نیازی به دریافت نداشت

        sim1Oprator = String.valueOf(sim1TelephonyMap.get("sim1Oprator"));
        sim1Technology = String.valueOf(sim1TelephonyMap.get("sim1Tech"));


        sim1Mnc = (int)(sim1TelephonyMap.get("sim1Mnc"));

        tv_sim1Tech.setText(String.valueOf(sim1TelephonyMap.get("sim1Tech")));
        sim1SignalStrength = (int)sim1TelephonyMap.get("sim1SignalStrength");

        tv_sim1CellId.setText("\uf519 : "+String.valueOf(sim1TelephonyMap.get("sim1SiteId")));
        if (String.valueOf(sim1TelephonyMap.get("sim1Tech")) == "4G") {
            tv_sim1Quality.setText("Quality : "+String.valueOf(sim1TelephonyMap.get("sim1Quality")));
        }else {
            tv_sim1Quality.setText("Quality : -");
        }

        sim1Technology = String.valueOf(sim1TelephonyMap.get("sim1Tech"));
        sim1StrengthValue = Integer.valueOf(sim1TelephonyMap.get("sim1SignalStrength").toString());

        if (sim1Technology.equals("4G")) {
            sim1_ssGoodRang = -108 ; sim1_ssMidRang = -116 ;
        } else {
            if (sim1Technology.equals("3G")) {
                sim1_ssGoodRang = -105 ; sim1_ssMidRang = -113 ;
            }else if (sim1Technology.equals("2G")) {
                sim1_ssGoodRang = -90 ; sim1_ssMidRang = -93 ;
            }else { // for No sim
                sim1_ssGoodRang = -90 ; sim1_ssMidRang = -93 ;
            }
        }


        if (sim1StrengthValue >= -140 &&  sim1StrengthValue <= -49){
            hc_DtSignalLevelTextValue.setText(String.valueOf(sim1StrengthValue));
            barValue1 = Math.round(((float)(sim1StrengthValue+140)/90 *  (float) hc_DtSignalLevelFrame.getWidth())) ;
        }else {
            hc_DtSignalLevelTextValue.setText("No Signal");
            barValue1 = 0 ;
        }

        param = hc_DtSignalLevelBarValue.getLayoutParams();
        param.width = barValue1;
        hc_DtSignalLevelBarValue.setLayoutParams(param);

        if (sim1StrengthValue > -140 && sim1StrengthValue < sim1_ssMidRang) {
            hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
        } else if (sim1StrengthValue >= sim1_ssMidRang && sim1StrengthValue < sim1_ssGoodRang) {
            hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.mid_round_background);
        } else if (sim1StrengthValue >= sim1_ssGoodRang && sim1StrengthValue < -49) {
            hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.good_round_background);
        }else {
            hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
        }


        sim1ASU = (int)sim1TelephonyMap.get("sim1Asu");
        sim1Lvl = (int)sim1TelephonyMap.get("sim1Level");
        sim1CID = (int)sim1TelephonyMap.get("sim1CellId");
        sim1Lac = (int)sim1TelephonyMap.get("sim1Lac");
        sim1SiteId = (int)sim1TelephonyMap.get("sim1SiteId");
        sim1Tech = String.valueOf(sim1TelephonyMap.get("sim1Tech"));

        tv_sim1Oprator.setText("oprator : "+sim1Oprator);
        tv_sim1Lac.setText("LAC : "+String.valueOf(sim1Lac));
        tv_sim1Asu.setText("ASU : "+String.valueOf(sim1ASU));
        tv_sim1Level.setText("Level : "+String.valueOf(sim1Lvl));

    }
    private void findNumberOfSlots(){
        slotsDataMap = telephony.findSlotsData() ;
        tv_sim1HomeSimcard.setText("Home: "+slotsDataMap.get("sim1DisplaySim"));
        tv_sim1CarrierSimcard.setText("Carrier: "+slotsDataMap.get("sim1CarrierName"));
        tv_sim1Roaming.setText("Roaming: "+slotsDataMap.get("sim1IsRoaming"));
        tv_sim2HomeSimcard.setText("Home: "+slotsDataMap.get("sim2DisplaySim"));
        tv_sim2CarrierSimcard.setText("Carrier: "+slotsDataMap.get("sim2CarrierName"));
        tv_sim2Roaming.setText("Roaming: "+slotsDataMap.get("sim2IsRoaming"));


        if (Integer.valueOf(slotsDataMap.get("numOfActiveSimCard").toString()) == 1){
            cl_sim2Drive.setVisibility(View.INVISIBLE);
        }else if(Integer.valueOf(slotsDataMap.get("numOfActiveSimCard").toString()) == 0){
            cl_sim1Drive.setVisibility(View.INVISIBLE);
            cl_sim2Drive.setVisibility(View.INVISIBLE);
        }else {
            cl_sim1Drive.setVisibility(View.VISIBLE);
            cl_sim2Drive.setVisibility(View.VISIBLE);
        }
    }
    private void setInitialTelephony(){
        try {

            telephonyDataMap = telephony.initOrLessThanAndroid10(0);
            Log.d("#######Init Map: " , telephonyDataMap.toString());

            sim1Mnc = (int)(telephonyDataMap.get("sim1Mnc"));
            sim2Mnc = (int)(telephonyDataMap.get("sim2Mnc"));

            switch (sim1Mnc){
                case 11 : sim1Oprator = "MCI";break;
                case 35 : sim1Oprator = "MTN";break;
                case 12 : sim1Oprator = "Hiweb";break;
                case 20 : sim1Oprator = "rightel";break;
                default : sim1Oprator = "unknown";
            }


            tv_sim1Tech.setText(String.valueOf(telephonyDataMap.get("sim1Tech")));
            sim1SignalStrength = (int)telephonyDataMap.get("sim1SignalStrength");

            tv_sim1CellId.setText("\uf519 : "+String.valueOf(telephonyDataMap.get("sim1SiteId")));
            if (String.valueOf(telephonyDataMap.get("sim1Tech")) == "4G") {
                tv_sim1Quality.setText("Quality : "+String.valueOf(telephonyDataMap.get("sim1Quality")));
            }else {
                tv_sim1Quality.setText("Quality : -");
            }

            sim1Technology = String.valueOf(telephonyDataMap.get("sim1Tech"));
            sim1StrengthValue = Integer.valueOf(telephonyDataMap.get("sim1SignalStrength").toString());

            if (sim1Technology.equals("4G")) {
                sim1_ssGoodRang = -108 ; sim1_ssMidRang = -116 ;
            } else {
                if (sim1Technology.equals("3G")) {
                    sim1_ssGoodRang = -105 ; sim1_ssMidRang = -113 ;
                }else if (sim1Technology.equals("2G")) {
                    sim1_ssGoodRang = -90 ; sim1_ssMidRang = -93 ;
                }else { // for No sim
                    sim1_ssGoodRang = -90 ; sim1_ssMidRang = -93 ;
                }
            }


            if (sim1StrengthValue >= -140 &&  sim1StrengthValue <= -49){
                hc_DtSignalLevelTextValue.setText(String.valueOf(sim1StrengthValue));
                barValue1 = Math.round(((float)(sim1StrengthValue+140)/90 *  (float) hc_DtSignalLevelFrame.getWidth())) ;
            }else {
                hc_DtSignalLevelTextValue.setText("No Signal");
                barValue1 = 0 ;
            }

            param = hc_DtSignalLevelBarValue.getLayoutParams();
            param.width = barValue1;
            hc_DtSignalLevelBarValue.setLayoutParams(param);

            if (sim1StrengthValue > -140 && sim1StrengthValue < sim1_ssMidRang) {
                hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
            } else if (sim1StrengthValue >= sim1_ssMidRang && sim1StrengthValue < sim1_ssGoodRang) {
                hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.mid_round_background);
            } else if (sim1StrengthValue >= sim1_ssGoodRang && sim1StrengthValue < -49) {
                hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.good_round_background);
            }else {
                hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
            }


            sim1ASU = (int)telephonyDataMap.get("sim1Asu");
            sim1Lvl = (int)telephonyDataMap.get("sim1Level");
            sim1CID = (int)telephonyDataMap.get("sim1CellId");
            sim1Lac = (int)telephonyDataMap.get("sim1Lac");
            sim1SiteId = (int)telephonyDataMap.get("sim1SiteId");
            sim1Tech = String.valueOf(telephonyDataMap.get("sim1Tech"));

            tv_sim1Oprator.setText("oprator : "+sim1Oprator);
            tv_sim1Lac.setText("LAC : "+String.valueOf(sim1Lac));
            tv_sim1Asu.setText("ASU : "+String.valueOf(sim1ASU));
            tv_sim1Level.setText("Level : "+String.valueOf(sim1Lvl));

            //sim2

            switch (sim2Mnc){
                case 11 : sim2Oprator = "MCI";break;
                case 35 : sim2Oprator = "MTN";break;
                case 12 : sim2Oprator = "Hiweb";break;
                case 20 : sim2Oprator = "rightel";break;
                default : sim2Oprator = "unknown";
            }
            tv_sim2Tech.setText(String.valueOf(telephonyDataMap.get("sim2Tech")));
            sim2SignalStrength = (int)telephonyDataMap.get("sim2SignalStrength");
            tv_sim2CellId.setText("\uf519 : "+String.valueOf(telephonyDataMap.get("sim2SiteId")));
            if (String.valueOf(telephonyDataMap.get("sim2Tech")) == "4G") {
                tv_sim2Quality.setText("Quality : "+String.valueOf(telephonyDataMap.get("sim2Quality")));
            }else {
                tv_sim2Quality.setText("Quality : -");
            }
            sim2Technology = String.valueOf(telephonyDataMap.get("sim2Tech"));
            sim2StrengthValue = Integer.valueOf(telephonyDataMap.get("sim2SignalStrength").toString());
            if (sim2Technology.equals("4G")) {
                sim2_ssGoodRang = -108 ; sim2_ssMidRang = -116 ;
            } else {
                if (sim2Technology.equals("3G")) {
                    sim2_ssGoodRang = -105 ; sim2_ssMidRang = -113 ;
                }else if (sim2Technology.equals("2G")) {
                    sim2_ssGoodRang = -90 ; sim2_ssMidRang = -93 ;
                }else { // for No sim
                    sim2_ssGoodRang = -90 ; sim2_ssMidRang = -93 ;
                }
            }
            if (sim2StrengthValue >= -140 &&  sim2StrengthValue <= -49){
                hc_DtSignalLevelTextValue2.setText(String.valueOf(sim2StrengthValue));
                barValue2 = Math.round(((float)(sim2StrengthValue+140)/90 *  (float) hc_DtSignalLevelFrame2.getWidth())) ;
            }else {
                hc_DtSignalLevelTextValue2.setText("No Signal");
                barValue2 = 0 ;
            }
            param2 = hc_DtSignalLevelBarValue2.getLayoutParams();
            param2.width = barValue2;
            hc_DtSignalLevelBarValue2.setLayoutParams(param2);
            if (sim2StrengthValue > -140 && sim2StrengthValue < sim2_ssMidRang) {
                hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
            } else if (sim2StrengthValue >= sim2_ssMidRang && sim2StrengthValue < sim2_ssGoodRang) {
                hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.mid_round_background);
            } else if (sim2StrengthValue >= sim2_ssGoodRang && sim2StrengthValue < -49) {
                hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.good_round_background);
            }else {
                hc_DtSignalLevelBarValue2.setBackgroundResource(R.drawable.weak_round_background);
            }
            sim2ASU = (int)telephonyDataMap.get("sim2Asu");
            sim2Lvl = (int)telephonyDataMap.get("sim2Level");
            sim2CID = (int)telephonyDataMap.get("sim2CellId");
            sim2Lac = (int)telephonyDataMap.get("sim2Lac");
            sim2SiteId = (int)telephonyDataMap.get("sim2SiteId");
            sim2Tech = String.valueOf(telephonyDataMap.get("sim2Tech"));

            tv_sim2Oprator.setText("oprator : "+sim2Oprator);
            tv_sim2Lac.setText("LAC : "+String.valueOf(sim2Lac));
            tv_sim2Asu.setText("ASU : "+String.valueOf(sim2ASU));
            tv_sim2Level.setText("Level : "+String.valueOf(sim2Lvl));


            // slots Data

            slotsDataMap = telephony.findSlotsData() ;
            tv_sim1HomeSimcard.setText("Home: "+slotsDataMap.get("sim1DisplaySim"));
            tv_sim1CarrierSimcard.setText("Carrier: "+slotsDataMap.get("sim1CarrierName"));
            tv_sim1Roaming.setText("Roaming: "+slotsDataMap.get("sim1IsRoaming"));
            tv_sim2HomeSimcard.setText("Home: "+slotsDataMap.get("sim2DisplaySim"));
            tv_sim2CarrierSimcard.setText("Carrier: "+slotsDataMap.get("sim2CarrierName"));
            tv_sim2Roaming.setText("Roaming: "+slotsDataMap.get("sim2IsRoaming"));


            if (slotsDataMap.get("sim1DisplaySim").toString().toLowerCase().equals("ir-mci")) {
                cl_slot1Data.setBackgroundColor(Color.parseColor("#64B5F6"));
            } else if (slotsDataMap.get("sim1DisplaySim").toString().toLowerCase().equals("irancell")) {
                cl_slot1Data.setBackgroundColor(Color.parseColor("#ffde03"));
            } else if (slotsDataMap.get("sim1DisplaySim").toString().toLowerCase().equals("hiweb")) {
                cl_slot1Data.setBackgroundColor(Color.parseColor("#ff0000"));
            }

            if (slotsDataMap.get("sim2DisplaySim").toString().toLowerCase().equals("ir-mci")) {
                cl_slot2Data.setBackgroundColor(Color.parseColor("#64B5F6"));
            } else if (slotsDataMap.get("sim2DisplaySim").toString().toLowerCase().equals("irancell")) {
                cl_slot2Data.setBackgroundColor(Color.parseColor("#ffde03"));
            } else if (slotsDataMap.get("sim2DisplaySim").toString().toLowerCase().equals("hiweb")) {
                cl_slot2Data.setBackgroundColor(Color.parseColor("#ff0000"));
            }




            if (Integer.valueOf(slotsDataMap.get("numOfActiveSimCard").toString()) == 1){
                cl_sim2Drive.setVisibility(View.INVISIBLE);
            }else if(Integer.valueOf(slotsDataMap.get("numOfActiveSimCard").toString()) == 0){
                cl_sim1Drive.setVisibility(View.INVISIBLE);
                cl_sim2Drive.setVisibility(View.INVISIBLE);
            }

        } catch (Exception e) {

        }



    }

    public void StartDrivetest(View view){
        isPaused = false ;
        if(!iAmTesting){
            startForegroundService();
            iAmTesting = true ;
            gpsTrackerForDrivetest =  new GpsTrackerForDrivetest(
                    this ,
                    androidVersion ,
                    phoneModel ,
                    routId ,
                    tv_sampleCounter ,
                    driveText,
                    car_driving ,
                    map ,
                    tv_simChanger );
            gpsTrackerForDrivetest.getLocation(savedCounter);

            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            iv_circle_drive.setImageResource(R.drawable.newmoon_yellow);
            car_driving.setVisibility(View.VISIBLE);
            car_stand.setVisibility(View.INVISIBLE);
            driveText.setText("یافتن موقعیت شما...");
            iv_sampleCounterCircle.setVisibility(View.VISIBLE);
            tv_sampleCounter.setVisibility(View.VISIBLE);
            tv_pauseDrivetest.setVisibility(View.VISIBLE);
            tv_pauseDrivetestTxt.setVisibility(View.VISIBLE);
            tv_finishDrivetest.setVisibility(View.VISIBLE);
            tv_finishDrivetestTxt.setVisibility(View.VISIBLE);
            if (backgroundSamplingEnabled){
                tv_speedtestInBgTxt.setVisibility(View.VISIBLE);
                tv_speedtestInBg.setVisibility(View.VISIBLE);
            }
            showCurrentLocation("start") ;
        }

    }

    public void PauseDrivetest(View view) {
        tv_pauseDrivetest.setVisibility(View.INVISIBLE);
        tv_pauseDrivetestTxt.setVisibility(View.INVISIBLE);
        iAmTesting = false;
        isPaused = true ;
        savedCounter = Integer.parseInt(tv_sampleCounter.getText().toString()) ;
        gpsTrackerForDrivetest.stopUsingGps();
        iv_circle_drive.setImageResource(R.drawable.newmoon);
        tv_restartDrivetest.setVisibility(View.VISIBLE);
        car_stand.setVisibility(View.INVISIBLE);
        car_driving.setVisibility(View.INVISIBLE);
        driveText.setText("از سر گیری");
        stopForegroundService();
        showCurrentLocation("pause") ;
    }

    public void FinishDrivetest(View view) {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriveActivity.this);
        alertDialog.setTitle("توقف تست");
        alertDialog.setMessage("شما در حال درایوتست هستید . آیا به تست پایان میدهید؟");
        alertDialog.setCancelable(true);
        alertDialog.setPositiveButton(
                "بله",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                        gpsTrackerForDrivetest.stopUsingGps();
                        savedCounter = Integer.parseInt(tv_sampleCounter.getText().toString()) ;
                        if (savedCounter == 0 ){
                            Toast.makeText(DriveActivity.this, "هیچ نمونه ای یافت نشد", Toast.LENGTH_SHORT).show();
                        }
                        Intent intent  = new Intent(DriveActivity.this , OfflineDataActivity.class) ;
                        intent.putExtra("testType" , "drive") ;
                        startActivity(intent);
                        finish();
                    }
                }
        );
        alertDialog.setNegativeButton("خیر", new DialogInterface.OnClickListener() {public void onClick(DialogInterface dialog, int which) { dialog.cancel(); } });
        alertDialog.show();







    }

    public void ShowOfflineArchive(View view) {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriveActivity.this);
        alertDialog.setTitle("توقف تست");
        alertDialog.setMessage("شما در حال درایوتست هستید . آیا به تست پایان میدهید؟");
        alertDialog.setCancelable(true);
        alertDialog.setPositiveButton(
                "بله",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent  = new Intent(DriveActivity.this , OfflineDataActivity.class) ;
                        intent.putExtra("testType" , "drive") ;
                        startActivity(intent);
                    }
                }
        );
        alertDialog.setNegativeButton("خیر", new DialogInterface.OnClickListener() {public void onClick(DialogInterface dialog, int which) { dialog.cancel(); } });
        alertDialog.show();







    }

    @Override
    protected void onPause() {
        super.onPause();
        if(iAmTesting && !backgroundSamplingEnabled){
            gpsTrackerForDrivetest.stopUsingGps();
            finish();
            savedCounter = Integer.parseInt(tv_sampleCounter.getText().toString()) ;
            if (savedCounter > 0 ){
                Toast.makeText(DriveActivity.this, "توقف تست. اطلاعات شما آرشیو شد", Toast.LENGTH_LONG).show();
            }

        }

    }

    public void finishActivity(View view) {
        if (iAmTesting){
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriveActivity.this);
            alertDialog.setTitle("توقف تست");
            alertDialog.setMessage("شما در حال درایوتست هستید . آیا به تست پایان میدهید؟");
            alertDialog.setCancelable(true);
            alertDialog.setPositiveButton(
                    "بله",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    }
            );
            alertDialog.setNegativeButton("خیر", new DialogInterface.OnClickListener() {public void onClick(DialogInterface dialog, int which) { dialog.cancel(); } });
            alertDialog.show();
        }else{
            finish();
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dtHandler.removeCallbacks(dtGetDataRunnable);
        stopForegroundService();
        try {
            gpsTrackerForDrivetest.stopUsingGps();
            gpsTrackerForCurrentLocation.stopUsingGps();
        }catch (Exception e){}

    }

    public void StartSpeedtestInBg(View view) {
        startActivity(new Intent(DriveActivity.this , SpeedTestActivity.class));
    }

    public void ShowMapWhileTesting(){
        map = (WebView) findViewById(R.id.wv_testingMapView) ;
        prepareWebview();
        initWebViewClients();
        map.loadUrl("file:///android_asset/map/index.html");
        map.addJavascriptInterface(new WebAppInterface(this ,null ,null,null ), "Android");

    }

    public JSONArray ConvertCursor2Json(Cursor cursor) {

        JSONArray resultSet = new JSONArray();
        cursor.moveToFirst();
        while (cursor.isAfterLast() == false) {
            int totalColumn = cursor.getColumnCount();
            JSONObject rowObject = new JSONObject();
            for (int i = 0; i < totalColumn; i++) {
                if (cursor.getColumnName(i) != null) {
                    try {
                        rowObject.put(cursor.getColumnName(i),
                                cursor.getString(i));
                    } catch (Exception e) {
                        Log.d("cur2Json: ", e.getMessage());
                    }
                }
            }
            resultSet.put(rowObject);
            cursor.moveToNext();
        }
        cursor.close();
        return resultSet;

    }

    public void prepareWebview() {

        WebSettings webSettings = map.getSettings();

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
        map.setScrollbarFadingEnabled(false);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setGeolocationEnabled(true);
        webSettings.setSupportZoom(false);
        map.setWebViewClient(new WebViewClient() {
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            }
        });

        WebChromeClient webChromeClient = new WebChromeClient();
        map.setWebChromeClient(new WebChromeClient() );
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        map.setHorizontalScrollBarEnabled(false);
        map.setVerticalScrollBarEnabled(false);
        map.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);

//        map.addJavascriptInterface(new WebAppInterface(this), "App");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            map.setWebContentsDebuggingEnabled(true);
        }


    }
    public void initWebViewClients() {

        map.setWebChromeClient(new WebChromeClient());

        map.setWebViewClient(new WebViewClient() {

            public boolean shouldOverrideUrlLoading(WebView view, String loadurl) {
                map.loadUrl(loadurl);

                return true;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode,
                                        String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
            }

            @Override
            public void onPageFinished(WebView view, String url) {

                super.onPageFinished(view, url);
//                helloJs();
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {

                super.onPageStarted(view, url, favicon);
            }
        });
    }
    private void helloJs(Integer simNumber){

        map.evaluateJavascript("javascript:AddMarker("+finalJson+","+simNumber+",`level`,"+Bound2G1+","+Bound2G2+","+Bound3G1+","+Bound3G2+","+Bound4G1+","+Bound4G2+");", null);
    }
    public void startForegroundService() {
        Intent serviceIntent = new Intent(this, ForegroundService.class);
        serviceIntent.putExtra("inputExtra", "در حال انجام درایوتست ...");
        ContextCompat.startForegroundService(this, serviceIntent);

    }
    public void stopForegroundService() {
        Intent intent = new Intent(this, ForegroundService.class);
        stopService(intent);
    }
    public void changeActiveSim(View view){
        routCursor =  dbHelper.ShowSingleTest(routId , "drive");
        finalJson =  ConvertCursor2Json(routCursor);
       if(tv_simChanger.getText().toString().equals("sim1")){
           helloJs(2);
           tv_simChanger.setText("sim2");
       }else if(tv_simChanger.getText().toString().equals("sim2")){
           helloJs(1);
           tv_simChanger.setText("sim1");
       }else {

       }
    }
    private void showCurrentLocation(String requester) {
        if (requester.equals("locationBtn") || (requester.equals("pause") && !isBottomCurrentLocationActive)){
            if (!isShowCurrentLocation){
                tv_currentLocation.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.colorAccent, null));
                gpsTrackerForCurrentLocation = new GpsTracker(this , map , 2000 , 2 ) ;
                Location currentLocation = gpsTrackerForCurrentLocation.getLocation() ;
                map.evaluateJavascript("javascript:addCurrentMarker("+currentLocation.getLatitude()+","+currentLocation.getLongitude()+");", null);
            }else {
                tv_currentLocation.setBackgroundColor(Color.parseColor("#FFFFFF"));
                map.evaluateJavascript("javascript:removeCurrentMarker();", null);
                gpsTrackerForCurrentLocation.stopUsingGps();
            }
            isShowCurrentLocation =! isShowCurrentLocation ;
        }
        if (requester.equals("start") && !isBottomCurrentLocationActive){
            tv_currentLocation.setBackgroundColor(Color.parseColor("#FFFFFF"));
            map.evaluateJavascript("javascript:removeCurrentMarker();", null);
            if (isShowCurrentLocation){isShowCurrentLocation = false;}
            try {
                gpsTrackerForCurrentLocation.stopUsingGps();
            }catch (Exception e){}

        }
    }
    public void backButtonHandler() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriveActivity.this);
        alertDialog.setTitle("خروج از برنامه");
        alertDialog.setMessage("آیا میخواهید از برنامه خارج شوید؟");
        alertDialog.setPositiveButton("بله", new DialogInterface.OnClickListener() {public void onClick(DialogInterface dialog, int which) { finish();

            ;
        } });
        alertDialog.setNegativeButton("خیر", new DialogInterface.OnClickListener() {public void onClick(DialogInterface dialog, int which) { dialog.cancel(); } });
        alertDialog.show();
    }
}