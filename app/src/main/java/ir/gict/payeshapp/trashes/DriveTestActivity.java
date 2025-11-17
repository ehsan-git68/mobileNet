package ir.gict.payeshapp.trashes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;

import android.content.DialogInterface;
import android.content.Intent;

import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.MenuItem;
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


import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.Random;

import ir.gict.payeshapp.activities.OfflineDataActivity;
import ir.gict.payeshapp.activities.SpeedTestActivity;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.services.ForegroundService;
import ir.gict.payeshapp.services.GpsTracker;
import ir.gict.payeshapp.services.GpsTrackerForDrivetest;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.WebAppInterface;
import pl.droidsonroids.gif.GifImageView;

public class DriveTestActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper ;
    TextView   tv_sim1Tech  ,tv_sim1CellId , tv_sim1Oprator , tv_sim1Lac , tv_sim1Asu , tv_sim1Level  ;
    TextView driveText,bt_sim1OpratorDrive  ,tv_sampleCounter , tv_sim1Quality , tv_sim1TitleIcon  ;
    TextView  tv_pauseDrivetest ,tv_pauseDrivetestTxt,tv_finishDrivetest,tv_finishDrivetestTxt, tv_restartDrivetest  ;
    TextView tv_sim1HomeSimcard,tv_sim1CarrierSimcard,tv_sim1Roaming;
    TextView tv_sim2HomeSimcard,tv_sim2CarrierSimcard,tv_sim2Roaming;
    TextView hc_DtSignalLevelBarValue,hc_DtSignalLevelTextValue ,hc_DtSignalLevelFrame;

    Integer sim1SignalStrength = 0  , sim1SiteId = 0, sim1CID = 0, sim1ASU = 0, sim1Lac = 0, sim1SignalQual = 0, sim1Lvl = 0;
    TextView popupbtn ,tv_speedtestInBgTxt , tv_speedtestInBg;
    Integer sim1Mnc , routId, sim1StrengthValue;
    String sim1Tech , sim1Oprator ,androidVersion, phoneModel, sim1Technology  ;
    ImageView iv_sim1LogoDrive ,  iv_sampleCounterCircle ,iv_circle_drive , car_stand;
    Boolean iAmTesting = false  , isPaused = false , backgroundSamplingEnabled ;
    GifImageView car_driving , sendDataGif;
    TelephonyData4Single telephonyData;
    TelephonyData InitialTelephonyData;
    GpsTrackerForDrivetest gpsTrackerForDrivetest;
    Map telephonyDataMap ;

    Integer initialOpratorIndicator = 0 ;
    Handler dtHandler ;
    Runnable dtGetDataRunnable ;
    Integer selectedMNC , savedCounter = 0 ;
    Cursor routCursor;
    JSONArray finalJson ;
    WebView map;
    Integer Bound2G1=-90,Bound2G2=-93,Bound3G1=-105,Bound3G2=-113,Bound4G1=-108,Bound4G2=-116 ;
    Integer ssGoodRang , ssMidRang,barValue1;
    ViewGroup.LayoutParams param  ;

    private static final String ACTION_STOP_LISTEN = "action_stop_listen";






    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drive_test);
        tv_sim1CellId = findViewById(R.id.tv_sim1CellId);
        tv_sim1Tech = findViewById(R.id.tv_sim1Tech);
        tv_sim1Quality = findViewById(R.id.tv_sim1Quality);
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
        tv_sim1TitleIcon  = findViewById(R.id.tv_sim1TitleIcon);
        tv_sim1Oprator  = findViewById(R.id.tv_sim1Oprator);
        tv_sim1Lac  = findViewById(R.id.tv_sim1Lac);
        tv_sim1Asu  = findViewById(R.id.tv_sim1Asu);
        tv_sim1Level  = findViewById(R.id.tv_sim1Level);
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


        GpsTracker gpstracker = new GpsTracker(this , null , 5000 , 5);
        if (!gpstracker.canGetLocation()) {
            gpstracker.showGpsAlertDialog();
        }
        dbHelper = new DatabaseHelper( this);
        try {
            dbHelper.updateDatabase();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String bgSamplStat = dbHelper.GetSetting("backgroundSampling");

        if (bgSamplStat.equals("1")){backgroundSamplingEnabled = true;}else{backgroundSamplingEnabled = false;}

        popupbtn = findViewById(R.id.tv_sim1TitleTxt);
        popupbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //clicking this button pop up menu will be appear
                popupMenu(v);
            }
        });

        telephonyData = new TelephonyData4Single(this);
        InitialTelephonyData = new TelephonyData(this);
        try {
            setTelephonyData();
        }catch (Exception e){
            Log.d("$$$$$$ to run init SetTelephony: " ,e.toString() );
        }


        dtHandler = new Handler();
        final int delay = 3000;
        dtGetDataRunnable = new Runnable() {
            public void run() {
                try {
                    setTelephonyData();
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

    }

    public void callTelephonyData(){
        telephonyDataMap = telephonyData.FindTelephonyData(35,1000);
    }

    public void setTelephonyData() {
        if (initialOpratorIndicator == 0 ){

            telephonyDataMap = InitialTelephonyData.FindTelephonyData();
            Log.d("$$$$$$$$$$ telephonyDataMap: " ,telephonyDataMap.get("sim1Mnc").toString() );
            sim1Mnc = (int)(telephonyDataMap.get("sim1Mnc"));

            selectedMNC = sim1Mnc ;
            if (sim1Mnc == 11 ){
                Log.d("$$$$$$$$$$ before: " ,telephonyDataMap.get("sim1Mnc").toString() );
                popupbtn.setText("همراه اول");

                popupbtn.setBackgroundColor(Color.parseColor("#64B5F6"));
                tv_sim1TitleIcon.setTextColor(Color.parseColor("#64B5F6"));
            }
            else if(sim1Mnc == 12){
                popupbtn.setText("های وب");
                popupbtn.setBackgroundColor(Color.parseColor("#ff0000"));
                tv_sim1TitleIcon.setTextColor(Color.parseColor("#ff0000"));
            }
            else if(sim1Mnc == 35){
                popupbtn.setText("ایرانسل");
                popupbtn.setBackgroundColor(Color.parseColor("#FFA000"));
                tv_sim1TitleIcon.setTextColor(Color.parseColor("#FFA000"));
            }
            else {}

            initialOpratorIndicator = 1;
        }
        else {
            telephonyDataMap = telephonyData.FindTelephonyData(selectedMNC,1000);
            Log.d("******telephonyDataMap: ",telephonyDataMap.toString());

            sim1Mnc = (int)(telephonyDataMap.get("sim1Mnc"));
        }

        if (sim1Mnc == 11){
            sim1Oprator = "MCI";
        }
        else if (sim1Mnc == 35){
            sim1Oprator = "MTN";
        }
        else if (sim1Mnc == 12){
            sim1Oprator = "Hiweb";
        }
        else {
            sim1Oprator = "Unknown";
        }

        tv_sim1Tech.setText(String.valueOf(telephonyDataMap.get("sim1Tech")));

        sim1SignalStrength = (int)telephonyDataMap.get("sim1SignalStrength");
        Log.d("$$$$$$$$$$ after: " ,telephonyDataMap.get("sim1Mnc").toString() );

        tv_sim1CellId.setText("\uf519 : "+String.valueOf(telephonyDataMap.get("sim1SiteId")));
        if (String.valueOf(telephonyDataMap.get("sim1Tech")) == "4G") {
            tv_sim1Quality.setText("Quality : "+String.valueOf(telephonyDataMap.get("sim1Quality")));
        }else {
            tv_sim1Quality.setText("Quality : -");
        }

        sim1Technology = String.valueOf(telephonyDataMap.get("sim1Tech"));
        sim1StrengthValue = Integer.valueOf(telephonyDataMap.get("sim1SignalStrength").toString());

        if (sim1Technology.equals("4G")) {
            ssGoodRang = -108 ; ssMidRang = -116 ;
        } else {
            if (sim1Technology.equals("3G")) {
                ssGoodRang = -105 ; ssMidRang = -113 ;
            }else if (sim1Technology.equals("2G")) {
                ssGoodRang = -90 ; ssMidRang = -93 ;
            }else { // for No sim
                ssGoodRang = -90 ; ssMidRang = -93 ;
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

        if (sim1StrengthValue > -140 && sim1StrengthValue < ssMidRang) {
            hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.weak_round_background);
        } else if (sim1StrengthValue >= ssMidRang && sim1StrengthValue < ssGoodRang) {
            hc_DtSignalLevelBarValue.setBackgroundResource(R.drawable.mid_round_background);
        } else if (sim1StrengthValue >= ssGoodRang && sim1StrengthValue < -49) {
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

        tv_sim1HomeSimcard.setText("Home: "+String.valueOf(telephonyDataMap.get("sim1DisplaySim")));
        tv_sim1CarrierSimcard.setText("Carrier: "+String.valueOf(telephonyDataMap.get("sim1CarrierName")));
        tv_sim1Roaming.setText("Roaming: "+String.valueOf(telephonyDataMap.get("sim1IsRoaming")));

        tv_sim2HomeSimcard.setText("Home: "+String.valueOf(telephonyDataMap.get("sim2DisplaySim")));
        tv_sim2CarrierSimcard.setText("Carrier: "+String.valueOf(telephonyDataMap.get("sim2CarrierName")));
        tv_sim2Roaming.setText("Roaming: "+String.valueOf(telephonyDataMap.get("sim2IsRoaming")));


    }

    public void StartDrivetest(View view){
        isPaused = false ;
        if(!iAmTesting){
            startForegroundService();
            iAmTesting = true ;
            gpsTrackerForDrivetest =  new GpsTrackerForDrivetest(this ,androidVersion , phoneModel , routId  , tv_sampleCounter , driveText, car_driving , map , null );
//            gpsTrackerForDrivetest =  new GpsTrackerForDrivetest(this ,androidVersion , phoneModel , routId ,selectedMNC , tv_sampleCounter , driveText, car_driving , map);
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
    }

    public void FinishDrivetest(View view) {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        gpsTrackerForDrivetest.stopUsingGps();
        savedCounter = Integer.parseInt(tv_sampleCounter.getText().toString()) ;
        if (savedCounter == 0 ){
            Toast.makeText(this, "هیچ نمونه ای یافت نشد", Toast.LENGTH_SHORT).show();
        }
        Intent intent  = new Intent(DriveTestActivity.this , OfflineDataActivity.class) ;
        intent.putExtra("testType" , "drive") ;
        startActivity(intent);
        finish();
    }

    public void ShowOfflineArchive(View view) {
        Intent intent  = new Intent(DriveTestActivity.this , OfflineDataActivity.class) ;
        intent.putExtra("testType" , "drive") ;
        startActivity(intent);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if(iAmTesting && !backgroundSamplingEnabled){
            gpsTrackerForDrivetest.stopUsingGps();
            finish();
            savedCounter = Integer.parseInt(tv_sampleCounter.getText().toString()) ;
            if (savedCounter > 0 ){
                Toast.makeText(DriveTestActivity.this, "توقف تست. اطلاعات شما آرشیو شد", Toast.LENGTH_LONG).show();
            }

        }

    }

    private void popupMenu(View v) {
            //Creating the instance of PopupMenu
            PopupMenu popup = new PopupMenu(this, v);
            // to inflate the menu resource (defined in XML) into the PopupMenu
            popup.getMenuInflater().inflate(R.menu.popup_menu_items, popup.getMenu());
            //popup with OnMenuItemClickListener
            popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                public boolean onMenuItemClick(MenuItem item) {
                    switch (item.getItemId()) {
                        case R.id.mci_popup_item:
                            selectedMNC = 11;
                            popupbtn.setText("همراه اول");
                            popupbtn.setBackgroundColor(Color.parseColor("#64B5F6"));
                            tv_sim1TitleIcon.setTextColor(Color.parseColor("#64B5F6"));
                            break;
                        case R.id.mtn_popup_item:
                            selectedMNC = 35;
                            popupbtn.setText("ایرانسل");
                            popupbtn.setBackgroundColor(Color.parseColor("#FFA000"));
                            tv_sim1TitleIcon.setTextColor(Color.parseColor("#FFA000"));
                            break;
                        case R.id.hiweb_popup_item:
                            selectedMNC = 12;
                            popupbtn.setText("های وب");
                            popupbtn.setBackgroundColor(Color.parseColor("#ff0000"));
                            tv_sim1TitleIcon.setTextColor(Color.parseColor("#ff0000"));
                            break;
//                    case R.id.auto_popup_item :
//                        break;
                        default:
                            break;

                    }
                    return false;
                }
            });
            popup.show(); //show the popup menu
    }

    public void finishActivity(View view) {
        if (iAmTesting){
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(DriveTestActivity.this);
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
    }

//    public void StartSpeedtestInBg(View view) {
//        startActivity(new Intent(DriveTestActivity.this , SpeedTestActivity.class));
//    }
//    @Override
//    public void onBackPressed() {
//        moveTaskToBack(true);
//        return;
//    }

    public void ShowMapWhileTesting(){
        map = (WebView) findViewById(R.id.wv_testingMapView) ;
        routCursor =  dbHelper.ShowSingleTest(routId , "drive");
        finalJson =  ConvertCursor2Json(routCursor);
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
    private void helloJs(){
        map.evaluateJavascript("javascript:AddMarker("+finalJson+",`level`,"+Bound2G1+","+Bound2G2+","+Bound3G1+","+Bound3G2+","+Bound4G1+","+Bound4G2+");", null);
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


}