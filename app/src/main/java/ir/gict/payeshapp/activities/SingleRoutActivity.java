package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;


import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
//import org.apache.poi.hssf.util.HSSFRegionUtil;
import org.apache.poi.ss.util.CellRangeAddress;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.WebAppInterface;
import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;

public class SingleRoutActivity extends AppCompatActivity {
    TextView tv_colorizeTxt,tv_colorize , tv_excelExport , tv_excelExportTxt , tv_rootStatus , tv_rootStatusTxt ,tv_formal  ;
    TextView tv_changeBounds,tv_changeBoundsTxt , tv_changeSim ,tv_changeSimTxt ;
    TextView tv_help2GGreenTxt , tv_help2GOrangeTxt , tv_help2GRedTxt ;
    TextView tv_help3GGreenTxt , tv_help3GOrangeTxt , tv_help3GRedTxt ;
    TextView tv_help4GGreenTxt , tv_help4GOrangeTxt , tv_help4GRedTxt  ;
    TextView tv_helpRsrqGreenTxt , tv_helpRsrqOrangeTxt , tv_helpRsrqRedTxt ;
    Cursor routCursor;
    ArrayList itemsArray;
    ListView singleRouteList;
    DatabaseHelper dbHelper ;
    WebView map;
    String colorizeType ,testType , currentColorizeType = "Level"   ;
    Integer uniqueId , simNumber = 1;
    Integer Bound2G1=-90,Bound2G2=-93,Bound3G1=-105,Bound3G2=-113,Bound4G1=-108,Bound4G2=-116 ;
    Integer BoundRsrq1=-16,BoundRsrq2=-18 ;
    private File filePath ;

    Integer totalSamples = 0 , total2g= 0 ,total3g= 0 ,total4g= 0 , totalUnknownTech= 0 ;
    Integer totalGood = 0 ,totalMid = 0,totalBad = 0 , totalInvalid= 0 , totalNoSignal= 0;
    Integer total2gGood= 0 ,total2gMid= 0 ,total2gBad= 0 , total2gNoSignal= 0, total2gInvalid = 0 ;
    Integer total3gGood= 0 ,total3gMid= 0 ,total3gBad= 0 , total3gNoSignal= 0, total3gInvalid= 0 ;
    Integer total4gGood= 0 ,total4gMid= 0 ,total4gBad= 0 , total4gNoSignal= 0, total4gInvalid= 0 ;

    ConstraintLayout sr_helpBar , sr_secondaryHelpBar , sr_thirdHelpBar;

    JSONArray finalJson ;

    @SuppressLint("JavascriptInterface")
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_rout);

        uniqueId =  getIntent().getIntExtra("uniqueId" , 100);
        testType =  getIntent().getStringExtra("testType" );

        currentColorizeType =  getIntent().getStringExtra("colorizeType" );
        filePath = new File(Environment.getExternalStorageDirectory()+"/payesh_"+uniqueId+"_"+new Random().nextInt(999)+".xls");
        dbHelper = new DatabaseHelper(this);

        routCursor =  dbHelper.ShowSingleTest(uniqueId , testType);
        finalJson =  ConvertCursor2Json(routCursor);

        itemsArray = new ArrayList();

        map = (WebView) findViewById(R.id.mapView) ;
        tv_colorizeTxt =  findViewById(R.id.tv_colorizeTxt) ;
        tv_colorize =  findViewById(R.id.tv_colorize) ;
        tv_excelExport =  findViewById(R.id.tv_excelExport) ;
        tv_excelExportTxt =  findViewById(R.id.tv_excelExportTxt) ;
        tv_rootStatus =  findViewById(R.id.tv_rootStatus) ;
        tv_rootStatusTxt =  findViewById(R.id.tv_rootStatusTxt) ;
        tv_formal =  findViewById(R.id.tv_formal) ;
        tv_changeBounds =  findViewById(R.id.tv_changeBounds) ;
        tv_changeBoundsTxt =  findViewById(R.id.tv_changeBoundsTxt) ;
        sr_helpBar =  findViewById(R.id.sr_helpBar) ;
        sr_secondaryHelpBar =  findViewById(R.id.sr_secondaryHelpBar) ;
        sr_thirdHelpBar =  findViewById(R.id.sr_thirdHelpBar) ;

        tv_help2GGreenTxt =  findViewById(R.id.tv_help2GGreenTxt) ;
        tv_help3GGreenTxt =  findViewById(R.id.tv_help3GGreenTxt) ;
        tv_help4GGreenTxt =  findViewById(R.id.tv_help4GGreenTxt) ;
        tv_help2GOrangeTxt =  findViewById(R.id.tv_help2GOrangeTxt) ;
        tv_help3GOrangeTxt =  findViewById(R.id.tv_help3GOrangeTxt) ;
        tv_help4GOrangeTxt =  findViewById(R.id.tv_help4GOrangeTxt) ;
        tv_help2GRedTxt =  findViewById(R.id.tv_help2GRedTxt) ;
        tv_help3GRedTxt =  findViewById(R.id.tv_help3GRedTxt) ;
        tv_help4GRedTxt =  findViewById(R.id.tv_help4GRedTxt) ;

        tv_helpRsrqGreenTxt =  findViewById(R.id.tv_helpRsrqGreenTxt) ;
        tv_helpRsrqOrangeTxt =  findViewById(R.id.tv_helpRsrqOrangeTxt) ;
        tv_helpRsrqRedTxt =  findViewById(R.id.tv_helpRsrqRedTxt) ;
        tv_changeSim =  findViewById(R.id.tv_changeSim) ;
        tv_changeSimTxt =  findViewById(R.id.tv_changeSimTxt) ;

        SetHelpValues();
        prepareWebview();
        initWebViewClients();

        map.loadUrl("file:///android_asset/map/index.html");
        map.addJavascriptInterface(new WebAppInterface(this ,tv_formal ,null,null ), "Android");

        tv_excelExport.setVisibility(View.INVISIBLE);
        tv_excelExportTxt.setVisibility(View.INVISIBLE);
        if(!testType.equals("drive")){
            tv_colorizeTxt.setVisibility(View.INVISIBLE);
            tv_colorize.setVisibility(View.INVISIBLE);
            tv_rootStatus.setVisibility(View.INVISIBLE);
            tv_rootStatusTxt.setVisibility(View.INVISIBLE);
            if (testType.equals("speed")){
                tv_changeBounds.setVisibility(View.INVISIBLE);
                tv_changeBoundsTxt.setVisibility(View.INVISIBLE);
                tv_changeSim.setVisibility(View.INVISIBLE);
                tv_changeSimTxt.setVisibility(View.INVISIBLE);
            }
        }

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
                helloJs();
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {

                super.onPageStarted(view, url, favicon);
            }
        });
    }

    private void helloJs(){
        if (testType.equals("speed")){
            map.evaluateJavascript("javascript:AddSpeedTestMarker("+finalJson+");", null);
        }else{
            map.evaluateJavascript("javascript:AddMarker("+finalJson+","+simNumber+",`"+currentColorizeType+"`,"+Bound2G1+","+Bound2G2+","+Bound3G1+","+Bound3G2+","+Bound4G1+","+Bound4G2+");", null);
        }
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
        Log.d("#######resultSet" , resultSet.toString());
        return resultSet;

    }

    public void finishSrActivity(View view) {
        finish();
    }

    public void showSrStatistics(View view) {
        Intent intent = new Intent(this , SingleRoutStatisticsActivity.class);

        intent.putExtra("routId" , uniqueId);
        intent.putExtra("simNumber" , simNumber);
        intent.putExtra("type" , "level");
        intent.putExtra("Bound2G1" , Bound2G1);
        intent.putExtra("Bound2G2" , Bound2G2);
        intent.putExtra("Bound3G1" , Bound3G1);
        intent.putExtra("Bound3G2" , Bound3G2);
        intent.putExtra("Bound4G1" , Bound4G1);
        intent.putExtra("Bound4G2" , Bound4G2);
        intent.putExtra("BoundRsrq1" , BoundRsrq1);
        intent.putExtra("BoundRsrq2" , BoundRsrq2);


        this.startActivity(intent);
    }

    @SuppressLint("Range")
    public void ExcelExport(View view) {

        ActivityCompat.requestPermissions(this ,new String[]
                {
                    Manifest.permission.WRITE_EXTERNAL_STORAGE ,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                } ,
                PackageManager.PERMISSION_GRANTED);

        Cursor cursor =  dbHelper.ShowSingleTest(uniqueId, testType);


        totalSamples = cursor.getCount() ;

        cursor.moveToFirst();

        String jalaliDate = ConvertTimestampToShamsi((long)cursor.getColumnIndex("testDate") );
        Toast.makeText(this, "String: "+String.valueOf(cursor.getColumnIndex("testDate")), Toast.LENGTH_SHORT).show();
        Toast.makeText(this, "long: "+String.valueOf((long) cursor.getColumnIndex("testDate")), Toast.LENGTH_SHORT).show();
        @SuppressLint("Range") String phoneModel = cursor.getString(cursor.getColumnIndex("phoneModel"));

        while(cursor.isAfterLast() == false) {
            @SuppressLint("Range") Integer innerstr = Integer.valueOf(cursor.getString(cursor.getColumnIndex("sim1SignalStrength")));

            if (cursor.getString(cursor.getColumnIndex("sim1Tech")).equals("2G")) {
                total2g = total2g + 1;
                if (innerstr >= -90 && innerstr < -48){
                    totalGood = totalGood + 1 ;
                    total2gGood = total2gGood + 1 ;
                }
                else if (innerstr >= -93 && innerstr < -90){
                    totalMid = totalMid + 1 ;
                    total2gMid = total2gMid + 1 ;
                }
                else if ( innerstr < -93){
                    totalBad = totalBad + 1 ;
                    total2gBad = total2gBad + 1 ;
                }
                else if(innerstr == 2147483647 || innerstr == 0 || innerstr == null ){
                    totalNoSignal = totalNoSignal + 1 ;
                    total2gNoSignal = total2gNoSignal + 1 ;
                }else if (innerstr >= -48 && innerstr < 100 && innerstr != 0){
                    totalInvalid = totalInvalid + 1 ;
                    total2gInvalid = total2gInvalid + 1 ;
                }else {}
            }
            else if (cursor.getString(cursor.getColumnIndex("sim1Tech")).equals("3G")) {
                total3g = total3g + 1;
                if (innerstr >= -105 && innerstr < -48){
                    totalGood = totalGood + 1 ;
                    total3gGood = total3gGood + 1 ;
                }
                else if (innerstr >= -113 && innerstr < -105){
                    totalMid = totalMid + 1 ;
                    total3gMid = total3gMid + 1 ;
                }
                else if ( innerstr < -113){
                    totalBad = totalBad + 1 ;
                    total3gBad = total3gBad + 1 ;
                }
                else if(innerstr == 2147483647 || innerstr == 0 || innerstr == null ){
                    totalNoSignal = totalNoSignal + 1 ;
                    total3gNoSignal = total3gNoSignal + 1 ;
                }else if (innerstr >= -48 && innerstr < 100 && innerstr != 0){
                    totalInvalid = totalInvalid + 1 ;
                    total3gInvalid = total3gInvalid + 1 ;
                }else {}
            }
            else if (cursor.getString(cursor.getColumnIndex("sim1Tech")).equals("4G")) {
                total4g = total4g + 1;
                if (innerstr >= -108 && innerstr < -48){
                    totalGood = totalGood + 1 ;
                    total4gGood = total4gGood + 1 ;
                }
                else if (innerstr >= -116 && innerstr < -108){
                    totalMid = totalMid + 1 ;
                    total4gMid = total4gMid + 1 ;
                }
                else if ( innerstr < -116){
                    totalBad = totalBad + 1 ;
                    total4gBad = total4gBad + 1 ;
                }
                else if(innerstr == 2147483647 || innerstr == 0 || innerstr == null ){
                    totalNoSignal = totalNoSignal + 1 ;
                    total4gNoSignal = total4gNoSignal + 1 ;
                }else if (innerstr >= -48 && innerstr < 100 && innerstr != 0){
                    totalInvalid = totalInvalid + 1 ;
                    total4gInvalid = total4gInvalid + 1 ;
                }else {}
            }
            else {
                totalUnknownTech = totalUnknownTech + 1 ;
                totalNoSignal = totalNoSignal + 1;
            }

            cursor.moveToNext();
        }

        cursor.close();



        HSSFWorkbook workbook1 = new HSSFWorkbook() ;

        // ------ SHEET1 ----- //
            HSSFSheet sheet1 = workbook1.createSheet();
            workbook1.setSheetName(0 , "Properties");



            HSSFRow row0 = sheet1.createRow(0);
            HSSFCell cell00 = row0.createCell(0);
            cell00.setCellValue("گزارش بررسی پوشش شبکه اپلیکیشن پایش");
            sheet1.addMergedRegion(new CellRangeAddress(0,0,0,3));


            HSSFRow row1 = sheet1.createRow(1);
            HSSFCell cell10 = row1.createCell(0);
            cell10.setCellValue("تعداد کل نمونه ها");
            HSSFCell cell11 = row1.createCell(1);
            cell11.setCellValue(cursor.getCount());

            HSSFRow row2 = sheet1.createRow(2);
            HSSFCell cell20 = row2.createCell(0);
            cell20.setCellValue("مشخصات");
            sheet1.addMergedRegion(new CellRangeAddress(2,2,0,1));

            HSSFRow row3 = sheet1.createRow(3);
            HSSFCell cell30 = row3.createCell(0);cell30.setCellValue("اپراتور");
            HSSFCell cell31 = row3.createCell(1);cell31.setCellValue("اپراتور");

            HSSFRow row4 = sheet1.createRow(4);
            HSSFCell cell40 = row4.createCell(0);cell40.setCellValue("زمان تست");
            HSSFCell cell41 = row4.createCell(1); cell41.setCellValue(jalaliDate);

            HSSFRow row5 = sheet1.createRow(5);
            HSSFCell cell50 = row5.createCell(0);cell50.setCellValue("مدل گوشی");
            HSSFCell cell51 = row5.createCell(1); cell51.setCellValue(phoneModel);

        // ------ SHEET2 ----- //
            HSSFSheet sheet2 = workbook1.createSheet();
            workbook1.setSheetName(1 , "Level");
//            CellRangeAddress table1cellRangeAddress = new CellRangeAddress(4,7,0,5);
//            setRegionBorderWithMedium(table1cellRangeAddress ,workbook1, sheet2);

            HSSFRow Sh2_row0 = sheet2.createRow(0);
            HSSFCell Sh2_cell00 = Sh2_row0.createCell(0);
            Sh2_cell00.setCellValue("گزارش سطح سیگنال دریافتی");
            sheet2.addMergedRegion(new CellRangeAddress(0,0,0,5));

             //Table 1
            HSSFRow Sh2_row4 = sheet2.createRow(4);
            HSSFCell Sh2_cell10 = Sh2_row4.createCell(0);
            Sh2_cell10.setCellValue("کل نمونه ها");
            HSSFCell Sh2_cell11 = Sh2_row4.createCell(1);
            Sh2_cell11.setCellValue(cursor.getCount());
            sheet2.addMergedRegion(new CellRangeAddress(4,4,0,5));

            HSSFRow Sh2_row5 = sheet2.createRow(5);
            HSSFCell Sh2_cell51 = Sh2_row5.createCell(1);Sh2_cell51.setCellValue("کل");
            HSSFCell Sh2_cell52 = Sh2_row5.createCell(2);Sh2_cell52.setCellValue("2G");
            HSSFCell Sh2_cell53 = Sh2_row5.createCell(3);Sh2_cell53.setCellValue("3G");
            HSSFCell Sh2_cell54 = Sh2_row5.createCell(4);Sh2_cell54.setCellValue("4G");
            HSSFCell Sh2_cell55 = Sh2_row5.createCell(5);Sh2_cell55.setCellValue("فاقد سیگنال");
            HSSFRow Sh2_row6 = sheet2.createRow(6);
            HSSFCell Sh2_cell60 = Sh2_row6.createCell(0);Sh2_cell60.setCellValue("نمونه");
            HSSFCell Sh2_cell61 = Sh2_row6.createCell(1);Sh2_cell61.setCellValue(totalSamples);
            HSSFCell Sh2_cell62 = Sh2_row6.createCell(2);Sh2_cell62.setCellValue(String.valueOf(total2g));
            HSSFCell Sh2_cell63 = Sh2_row6.createCell(3);Sh2_cell63.setCellValue(String.valueOf(total3g));
            HSSFCell Sh2_cell64 = Sh2_row6.createCell(4);Sh2_cell64.setCellValue(String.valueOf(total4g));
            HSSFCell Sh2_cell65 = Sh2_row6.createCell(5);Sh2_cell65.setCellValue(String.valueOf(totalUnknownTech));
            HSSFRow Sh2_row7 = sheet2.createRow(7);
            HSSFCell Sh2_cell70 = Sh2_row7.createCell(0);Sh2_cell70.setCellValue("درصد");
            HSSFCell Sh2_cell71 = Sh2_row7.createCell(1);Sh2_cell71.setCellValue("");
            HSSFCell Sh2_cell72 = Sh2_row7.createCell(2);Sh2_cell72.setCellValue(String.valueOf((total2g/totalSamples)*100));
            HSSFCell Sh2_cell73 = Sh2_row7.createCell(3);Sh2_cell73.setCellValue(String.valueOf((total3g/totalSamples)*100));
            HSSFCell Sh2_cell74 = Sh2_row7.createCell(4);Sh2_cell74.setCellValue(String.valueOf((total4g/totalSamples)*100));
            HSSFCell Sh2_cell75 = Sh2_row7.createCell(5);Sh2_cell75.setCellValue(String.valueOf((totalUnknownTech/totalSamples)*100));

            // Table 2
            HSSFRow Sh2_row10 = sheet2.createRow(10);
            HSSFCell Sh2_cell100 = Sh2_row10.createCell(0);
            Sh2_cell100.setCellValue("سطح سیگنال های دریافتی");
            sheet2.addMergedRegion(new CellRangeAddress(10,10,0,5));

            HSSFRow Sh2_row11 = sheet2.createRow(11);
            HSSFCell Sh2_cell111 = Sh2_row11.createCell(1);Sh2_cell111.setCellValue("کل");
            HSSFCell Sh2_cell112 = Sh2_row11.createCell(2);Sh2_cell112.setCellValue("متوسط");
            HSSFCell Sh2_cell113 = Sh2_row11.createCell(3);Sh2_cell113.setCellValue("ضعیف");
            HSSFCell Sh2_cell114 = Sh2_row11.createCell(4);Sh2_cell114.setCellValue("فاقد سیگنال");
            HSSFCell Sh2_cell1115 = Sh2_row11.createCell(5);Sh2_cell1115.setCellValue("نامعتبر");
            HSSFRow Sh2_row12 = sheet2.createRow(12);
            HSSFCell Sh2_cell120 = Sh2_row12.createCell(0);Sh2_cell120.setCellValue("نمونه");
            HSSFCell Sh2_cell121 = Sh2_row12.createCell(1);Sh2_cell121.setCellValue(totalGood);
            HSSFCell Sh2_cell122 = Sh2_row12.createCell(2);Sh2_cell122.setCellValue(String.valueOf(totalMid));
            HSSFCell Sh2_cell123 = Sh2_row12.createCell(3);Sh2_cell123.setCellValue(String.valueOf(totalBad));
            HSSFCell Sh2_cell124 = Sh2_row12.createCell(4);Sh2_cell124.setCellValue(String.valueOf(totalNoSignal));
            HSSFCell Sh2_cell125 = Sh2_row12.createCell(5);Sh2_cell125.setCellValue(String.valueOf(totalInvalid));
            HSSFRow Sh2_row13 = sheet2.createRow(13);
            HSSFCell Sh2_cell130 = Sh2_row13.createCell(0);Sh2_cell130.setCellValue("درصد");
            HSSFCell Sh2_cell131 = Sh2_row13.createCell(1);Sh2_cell131.setCellValue(String.valueOf((totalGood/totalSamples)*100));
            HSSFCell Sh2_cell132 = Sh2_row13.createCell(2);Sh2_cell132.setCellValue(String.valueOf((totalBad/totalSamples)*100));
            HSSFCell Sh2_cell133 = Sh2_row13.createCell(3);Sh2_cell133.setCellValue(String.valueOf((totalMid/totalSamples)*100));
            HSSFCell Sh2_cell134 = Sh2_row13.createCell(4);Sh2_cell134.setCellValue(String.valueOf((totalNoSignal/totalSamples)*100));
            HSSFCell Sh2_cell135 = Sh2_row13.createCell(5);Sh2_cell135.setCellValue(String.valueOf((totalInvalid/totalSamples)*100));


            if (total2g == 0){total2g = total2g+1; }
            if (total3g == 0){total3g = total3g+1; }
            if (total4g == 0){total4g = total4g+1; }


            // Table 3
            HSSFRow Sh2_row16 = sheet2.createRow(16);
            HSSFCell Sh2_cell160 = Sh2_row16.createCell(0);
            Sh2_cell160.setCellValue("RXLEVEL");
            sheet2.addMergedRegion(new CellRangeAddress(16,16,0,5));

            HSSFRow Sh2_row17 = sheet2.createRow(17);
            HSSFCell Sh2_cell171 = Sh2_row17.createCell(1);Sh2_cell171.setCellValue("خوب");
            HSSFCell Sh2_cell172 = Sh2_row17.createCell(2);Sh2_cell172.setCellValue("متوسط");
            HSSFCell Sh2_cell173 = Sh2_row17.createCell(3);Sh2_cell173.setCellValue("ضعیف");
            HSSFCell Sh2_cell174 = Sh2_row17.createCell(4);Sh2_cell174.setCellValue("فاقد سیگنال");
            HSSFCell Sh2_cell175 = Sh2_row17.createCell(5);Sh2_cell175.setCellValue("نامعتبر");
            HSSFRow Sh2_row18 = sheet2.createRow(18);
            HSSFCell Sh2_cell180 = Sh2_row18.createCell(0);Sh2_cell180.setCellValue("نمونه");
            HSSFCell Sh2_cell181 = Sh2_row18.createCell(1);Sh2_cell181.setCellValue(total2gGood);
            HSSFCell Sh2_cell182 = Sh2_row18.createCell(2);Sh2_cell182.setCellValue(String.valueOf(total2gMid));
            HSSFCell Sh2_cell183 = Sh2_row18.createCell(3);Sh2_cell183.setCellValue(String.valueOf(total2gBad));
            HSSFCell Sh2_cell184 = Sh2_row18.createCell(4);Sh2_cell184.setCellValue(String.valueOf(total2gNoSignal));
            HSSFCell Sh2_cell185 = Sh2_row18.createCell(5);Sh2_cell185.setCellValue(String.valueOf(total2gInvalid));
            HSSFRow Sh2_row19 = sheet2.createRow(19);
            HSSFCell Sh2_cell190 = Sh2_row19.createCell(0);Sh2_cell190.setCellValue("درصد");
            HSSFCell Sh2_cell191 = Sh2_row19.createCell(1);Sh2_cell191.setCellValue(String.valueOf((total2gGood*100)/total2g ) +"%");
            HSSFCell Sh2_cell192 = Sh2_row19.createCell(2);Sh2_cell192.setCellValue(String.valueOf((total2gMid*100)/total2g ) +"%");
            HSSFCell Sh2_cell193 = Sh2_row19.createCell(3);Sh2_cell193.setCellValue(String.valueOf((total2gBad*100)/total2g ) +"%");
            HSSFCell Sh2_cell194 = Sh2_row19.createCell(4);Sh2_cell194.setCellValue(String.valueOf((total2gNoSignal*100)/total2g ) +"%");
            HSSFCell Sh2_cell195 = Sh2_row19.createCell(5);Sh2_cell195.setCellValue(String.valueOf((total2gInvalid*100)/total2g ) +"%");

            // Table 4
            HSSFRow Sh2_row22 = sheet2.createRow(22);
            HSSFCell Sh2_cell220 = Sh2_row22.createCell(0);
            Sh2_cell220.setCellValue("RSCP");
            sheet2.addMergedRegion(new CellRangeAddress(22,22,0,5));

            HSSFRow Sh2_row23 = sheet2.createRow(23);
            HSSFCell Sh2_cell231 = Sh2_row23.createCell(1);Sh2_cell231.setCellValue("خوب");
            HSSFCell Sh2_cell232 = Sh2_row23.createCell(2);Sh2_cell232.setCellValue("متوسط");
            HSSFCell Sh2_cell233 = Sh2_row23.createCell(3);Sh2_cell233.setCellValue("ضعیف");
            HSSFCell Sh2_cell234 = Sh2_row23.createCell(4);Sh2_cell234.setCellValue("فاقد سیگنال");
            HSSFCell Sh2_cell235 = Sh2_row23.createCell(5);Sh2_cell235.setCellValue("نامعتبر");
            HSSFRow Sh2_row24 = sheet2.createRow(24);
            HSSFCell Sh2_cell240 = Sh2_row24.createCell(0);Sh2_cell240.setCellValue("نمونه");
            HSSFCell Sh2_cell241 = Sh2_row24.createCell(1);Sh2_cell241.setCellValue(total3gGood);
            HSSFCell Sh2_cell242 = Sh2_row24.createCell(2);Sh2_cell242.setCellValue(String.valueOf(total3gMid));
            HSSFCell Sh2_cell243 = Sh2_row24.createCell(3);Sh2_cell243.setCellValue(String.valueOf(total3gBad));
            HSSFCell Sh2_cell244 = Sh2_row24.createCell(4);Sh2_cell244.setCellValue(String.valueOf(total3gNoSignal));
            HSSFCell Sh2_cell245 = Sh2_row24.createCell(5);Sh2_cell245.setCellValue(String.valueOf(total3gInvalid));
            HSSFRow Sh2_row25 = sheet2.createRow(25);
            HSSFCell Sh2_cell250 = Sh2_row25.createCell(0);Sh2_cell250.setCellValue("درصد");
            HSSFCell Sh2_cell251 = Sh2_row25.createCell(1);Sh2_cell251.setCellValue(String.valueOf((total3gGood*100)/total3g ) +"%");
            HSSFCell Sh2_cell252 = Sh2_row25.createCell(2);Sh2_cell252.setCellValue(String.valueOf((total3gMid*100)/total3g ) +"%");
            HSSFCell Sh2_cell253 = Sh2_row25.createCell(3);Sh2_cell253.setCellValue(String.valueOf((total3gBad*100)/total3g ) +"%");
            HSSFCell Sh2_cell254 = Sh2_row25.createCell(4);Sh2_cell254.setCellValue(String.valueOf((total3gNoSignal*100)/total3g ) +"%");
            HSSFCell Sh2_cell255 = Sh2_row25.createCell(5);Sh2_cell255.setCellValue(String.valueOf((total3gInvalid*100)/total3g ) +"%");

            // Table 5
            HSSFRow Sh2_row28 = sheet2.createRow(28);
            HSSFCell Sh2_cell280 = Sh2_row28.createCell(0);
            Sh2_cell280.setCellValue("RSRP");
            sheet2.addMergedRegion(new CellRangeAddress(28,28,0,5));

            HSSFRow Sh2_row29 = sheet2.createRow(29);
            HSSFCell Sh2_cell291 = Sh2_row29.createCell(1);Sh2_cell291.setCellValue("خوب");
            HSSFCell Sh2_cell292 = Sh2_row29.createCell(2);Sh2_cell292.setCellValue("متوسط");
            HSSFCell Sh2_cell293 = Sh2_row29.createCell(3);Sh2_cell293.setCellValue("ضعیف");
            HSSFCell Sh2_cell294 = Sh2_row29.createCell(4);Sh2_cell294.setCellValue("فاقد سیگنال");
            HSSFCell Sh2_cell295 = Sh2_row29.createCell(5);Sh2_cell295.setCellValue("نامعتبر");
            HSSFRow Sh2_row30 = sheet2.createRow(30);
            HSSFCell Sh2_cell300 = Sh2_row30.createCell(0);Sh2_cell300.setCellValue("نمونه");
            HSSFCell Sh2_cell301 = Sh2_row30.createCell(1);Sh2_cell301.setCellValue(total4gGood);
            HSSFCell Sh2_cell302 = Sh2_row30.createCell(2);Sh2_cell302.setCellValue(String.valueOf(total4gMid));
            HSSFCell Sh2_cell303 = Sh2_row30.createCell(3);Sh2_cell303.setCellValue(String.valueOf(total4gBad));
            HSSFCell Sh2_cell304 = Sh2_row30.createCell(4);Sh2_cell304.setCellValue(String.valueOf(total4gNoSignal));
            HSSFCell Sh2_cell305 = Sh2_row30.createCell(5);Sh2_cell305.setCellValue(String.valueOf(total4gInvalid));
            HSSFRow Sh2_row31 = sheet2.createRow(31);
            HSSFCell Sh2_cell310 = Sh2_row31.createCell(0);Sh2_cell310.setCellValue("درصد");
            HSSFCell Sh2_cell311 = Sh2_row31.createCell(1);Sh2_cell311.setCellValue(String.valueOf((total4gGood*100)/total4g ) +"%");
            HSSFCell Sh2_cell312 = Sh2_row31.createCell(2);Sh2_cell312.setCellValue(String.valueOf((total4gMid*100)/total4g ) +"%");
            HSSFCell Sh2_cell313 = Sh2_row31.createCell(3);Sh2_cell313.setCellValue(String.valueOf((total4gBad*100)/total4g ) +"%");
            HSSFCell Sh2_cell314 = Sh2_row31.createCell(4);Sh2_cell314.setCellValue(String.valueOf((total4gNoSignal*100)/total4g ) +"%");
            HSSFCell Sh2_cell315 = Sh2_row31.createCell(5);Sh2_cell315.setCellValue(String.valueOf((total4gInvalid*100)/total4g ) +"%");


        try {
            Toast.makeText(this, "excel_try", Toast.LENGTH_SHORT).show();
            if (!filePath.exists()){
                Toast.makeText(this, String.valueOf(filePath), Toast.LENGTH_SHORT).show();
                filePath.createNewFile();
                FileOutputStream fileOutputStream = new FileOutputStream(filePath);
                workbook1.write(fileOutputStream);
                if (fileOutputStream!=null){
                    Toast.makeText(this, "excel_fileOutputStream", Toast.LENGTH_SHORT).show();
                    fileOutputStream.flush();
                    fileOutputStream.close();
                }
            }

        }catch (Exception e){
            Toast.makeText(this, e.getMessage().toString(), Toast.LENGTH_LONG).show();

        }



    }

    private String ConvertTimestampToShamsi(Long time) {
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        cal.setTimeInMillis(time * 1000);
        String miladiDate = DateFormat.format("dd-MM-yyyy hh:mm:ss", cal).toString();
        PersianDate pdate = new PersianDate();

        pdate.setGrgDay(Integer.parseInt( miladiDate.substring(0,2) ));
        pdate.setGrgMonth(Integer.parseInt( miladiDate.substring(3,5) ));
        pdate.setGrgYear(Integer.parseInt( miladiDate.substring(6,10) ));
        pdate.setHour(Integer.parseInt( miladiDate.substring(11,13) ));
        pdate.setMinute(Integer.parseInt( miladiDate.substring(14,16) ));
        pdate.setSecond(Integer.parseInt( miladiDate.substring(17,19) ));

        PersianDateFormat pdformater = new PersianDateFormat();

        String jalaliDate = pdformater.format(pdate);

        return jalaliDate;
    }

    public void ChangeColorizeType(View view) {

        if (currentColorizeType.equals("Level")){
            tv_colorizeTxt.setText("تکنولوژی");
            currentColorizeType = "Generation" ;
            tv_changeBounds.setVisibility(View.INVISIBLE);
            tv_changeBoundsTxt.setVisibility(View.INVISIBLE);
            sr_secondaryHelpBar.setVisibility(View.VISIBLE);
            sr_helpBar.setVisibility(View.INVISIBLE);
            helloJs();
        }else if (currentColorizeType.equals("Generation")) {
            tv_colorizeTxt.setText("RSRQ");
            currentColorizeType = "Quality" ;
            tv_changeBounds.setVisibility(View.INVISIBLE);
            tv_changeBoundsTxt.setVisibility(View.INVISIBLE);
            sr_secondaryHelpBar.setVisibility(View.INVISIBLE);
            sr_helpBar.setVisibility(View.INVISIBLE);
            sr_thirdHelpBar.setVisibility(View.VISIBLE);
            helloJs();
        } else {
            tv_colorizeTxt.setText("سطح سیگنال");
            currentColorizeType = "Level" ;
            tv_changeBounds.setVisibility(View.VISIBLE);
            tv_changeBoundsTxt.setVisibility(View.VISIBLE);
            sr_secondaryHelpBar.setVisibility(View.INVISIBLE);
            sr_helpBar.setVisibility(View.VISIBLE);
            sr_thirdHelpBar.setVisibility(View.INVISIBLE);
            helloJs();

        }
        routCursor.close();

    }

    public void ChangeSimcard(View view) {

        if (simNumber==1){
            tv_changeSimTxt.setText("سیم2");
            simNumber = 2 ;
            helloJs();
        }else if (simNumber==2) {
            tv_changeSimTxt.setText("سیم1");
            simNumber = 1 ;
            helloJs();
        } else {}

    }

    private void setRegionBorderWithMedium(CellRangeAddress region,HSSFWorkbook workbook, HSSFSheet sheet) {
//        HSSFRegionUtil.setBorderBottom(1,region , sheet , workbook);
//        HSSFRegionUtil.setBorderLeft(1 ,region , sheet , workbook);
//        HSSFRegionUtil.setBorderRight(1 ,region , sheet , workbook);
//        HSSFRegionUtil.setBorderTop(1 ,region , sheet , workbook);


    }

    private void ShowBoundsPopup(View v) {

        PopupMenu popup = new PopupMenu(this,v );
        popup.getMenuInflater().inflate(R.menu.menu_signal_strength_bounds, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.tanzim :
                        Bound2G1 = -90 ; Bound2G2 = -93 ;
                        Bound3G1 = -105 ; Bound3G2 = -113 ;
                        Bound4G1 = -108 ; Bound4G2 = -116 ;

                        break;
                    case R.id.signalStrength_st1:
                        Bound2G1 = -80 ; Bound2G2 = -90 ;
                        Bound3G1 = -85 ; Bound3G2 = -102 ;
                        Bound4G1 = -90 ; Bound4G2 = -106 ;
                        break;
                    case R.id.signalStrength_st2:
                        Bound2G1 = -70 ; Bound2G2 = -73 ;
                        Bound3G1 = -75 ; Bound3G2 = -95 ;
                        Bound4G1 = -80 ; Bound4G2 = -100 ;
                        break;
//                    case R.id.auto_popup_item :
//                        break;
                    default:
                        break;

                }
                helloJs();
                SetHelpValues();
                sr_helpBar.setVisibility(View.VISIBLE);

                return false;
            }
        });


        popup.show();//show the popup menu

    }

    public void ChangeBounds(View view) {
        ShowBoundsPopup(view) ;
    }

    public void CloseHelp(View view) {
        sr_helpBar.setVisibility(View.INVISIBLE);
    }

    public void CloseGenHelp(View view) { sr_secondaryHelpBar.setVisibility(View.INVISIBLE); }

    public void CloseQualityHelp(View view) { sr_thirdHelpBar.setVisibility(View.INVISIBLE); }

    public void SetHelpValues() {
        tv_help2GGreenTxt.setText(" > " + String.valueOf(Bound2G1));
        tv_help2GOrangeTxt.setText(String.valueOf(Bound2G1-1) + " to " + String.valueOf(Bound2G2));
        tv_help2GRedTxt.setText(" < " + String.valueOf(Bound2G2));

        tv_help3GGreenTxt.setText(" > " + String.valueOf(Bound3G1));
        tv_help3GOrangeTxt.setText(String.valueOf(Bound3G1-1) + " to " + String.valueOf(Bound3G2));
        tv_help3GRedTxt.setText(" < " + String.valueOf(Bound3G2));

        tv_help4GGreenTxt.setText(" > " + String.valueOf(Bound4G1));
        tv_help4GOrangeTxt.setText(String.valueOf(Bound4G1-1) + " to " + String.valueOf(Bound4G2));
        tv_help4GRedTxt.setText(" < " + String.valueOf(Bound4G2));

        tv_helpRsrqGreenTxt.setText(" > " + String.valueOf(BoundRsrq1));
        tv_helpRsrqOrangeTxt.setText(String.valueOf(BoundRsrq1) + " to " + String.valueOf(BoundRsrq2));
        tv_helpRsrqRedTxt.setText(" < " + String.valueOf(BoundRsrq2));
    }

}