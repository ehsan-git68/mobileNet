package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;


public class SingleRoutStatisticsActivity extends AppCompatActivity {

    Cursor routCursor;
    DatabaseHelper dbHelper ;
    Integer routId ;
    TextView tv_totalSamples , tv_total_2g_value , tv_total_3g_value , tv_total_4g_value , tv_total_unknownTech_value;
    TextView tv_status_good_value , tv_status_mid_value , tv_status_poor_value , tv_status_noSignal_value , tv_status_invalid_value;
    TextView tv_status_2g_good_value , tv_status_2g_mid_value , tv_status_2g_poor_value , tv_status_2g_noSignal_value , tv_status_2g_invalid_value;
    TextView tv_status_3g_good_value , tv_status_3g_mid_value , tv_status_3g_poor_value , tv_status_3g_noSignal_value , tv_status_3g_invalid_value;
    TextView tv_status_4g_good_value , tv_status_4g_mid_value , tv_status_4g_poor_value , tv_status_4g_noSignal_value , tv_status_4g_invalid_value;
    TextView tv_status_rsrq_good_value , tv_status_rsrq_mid_value , tv_status_rsrq_poor_value , tv_status_rsrq_noSignal_value , tv_status_rsrq_invalid_value;
    TextView sr_tvAddress ,sr_tvDate;
    Integer totalSamples = 0 , total2g= 0 ,total3g= 0 ,total4g= 0 , totalUnknownTech= 0 ;
    Integer totalGood = 0 ,totalMid = 0,totalBad = 0 , totalInvalid= 0 , totalNoSignal= 0;
    Integer total2gGood= 0 ,total2gMid= 0 ,total2gBad= 0 , total2gNoSignal= 0, total2gInvalid = 0 ;
    Integer total3gGood= 0 ,total3gMid= 0 ,total3gBad= 0 , total3gNoSignal= 0, total3gInvalid= 0 ;
    Integer total4gGood= 0 ,total4gMid= 0 ,total4gBad= 0 , total4gNoSignal= 0, total4gInvalid= 0 ;
    Integer totalRsrqGood= 0 ,totalRsrqMid= 0 ,totalRsrqBad= 0 , totalRsrqNoSignal= 0, totalRsrqInvalid= 0 ;

    Integer Bound2G1=-90,Bound2G2=-93,Bound3G1=-105,Bound3G2=-113,Bound4G1=-108,Bound4G2=-116 ;
    Integer BoundRsrq1=-16,BoundRsrq2=-18;
    Integer simNumber ;


    @SuppressLint("Range")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_rout_statistics);
        tv_totalSamples = findViewById(R.id.tv_totalSamples);
        tv_total_2g_value = findViewById(R.id.tv_total_2g_value);
        tv_total_3g_value = findViewById(R.id.tv_total_3g_value);
        tv_total_4g_value = findViewById(R.id.tv_total_4g_value);
        tv_total_unknownTech_value = findViewById(R.id.tv_total_unknownTech_value);

        tv_status_good_value = findViewById(R.id.tv_status_good_value);
        tv_status_mid_value = findViewById(R.id.tv_status_mid_value);
        tv_status_poor_value = findViewById(R.id.tv_status_poor_value);
        tv_status_noSignal_value = findViewById(R.id.tv_status_noSignal_value);
        tv_status_invalid_value = findViewById(R.id.tv_status_invalid_value);

        tv_status_2g_good_value = findViewById(R.id.tv_status_2g_good_value);
        tv_status_2g_mid_value = findViewById(R.id.tv_status_2g_mid_value);
        tv_status_2g_poor_value = findViewById(R.id.tv_status_2g_poor_value);
        tv_status_2g_noSignal_value = findViewById(R.id.tv_status_2g_noSignal_value);
        tv_status_2g_invalid_value = findViewById(R.id.tv_status_2g_invalid_value);

        tv_status_3g_good_value = findViewById(R.id.tv_status_3g_good_value);
        tv_status_3g_mid_value = findViewById(R.id.tv_status_3g_mid_value);
        tv_status_3g_poor_value = findViewById(R.id.tv_status_3g_poor_value);
        tv_status_3g_noSignal_value = findViewById(R.id.tv_status_3g_noSignal_value);
        tv_status_3g_invalid_value = findViewById(R.id.tv_status_3g_invalid_value);

        tv_status_4g_good_value = findViewById(R.id.tv_status_4g_good_value);
        tv_status_4g_mid_value = findViewById(R.id.tv_status_4g_mid_value);
        tv_status_4g_poor_value = findViewById(R.id.tv_status_4g_poor_value);
        tv_status_4g_noSignal_value = findViewById(R.id.tv_status_4g_noSignal_value);
        tv_status_4g_invalid_value = findViewById(R.id.tv_status_4g_invalid_value);

        tv_status_rsrq_good_value = findViewById(R.id.tv_status_rsrq_good_value);
        tv_status_rsrq_mid_value = findViewById(R.id.tv_status_rsrq_mid_value);
        tv_status_rsrq_poor_value = findViewById(R.id.tv_status_rsrq_poor_value);
        tv_status_rsrq_noSignal_value = findViewById(R.id.tv_status_rsrq_noSignal_value);
        tv_status_rsrq_invalid_value = findViewById(R.id.tv_status_rsrq_invalid_value);
        sr_tvAddress = findViewById(R.id.sr_tvAddress);
        sr_tvDate = findViewById(R.id.sr_tvDate);


        routId =  getIntent().getIntExtra("routId" , 100);

        Bound2G1 =  getIntent().getIntExtra("Bound2G1" , 100);
        Bound2G2 =  getIntent().getIntExtra("Bound2G2" , 100);
        Bound3G1 =  getIntent().getIntExtra("Bound3G1" , 100);
        Bound3G2 =  getIntent().getIntExtra("Bound3G2" , 100);
        Bound4G1 =  getIntent().getIntExtra("Bound4G1" , 100);
        Bound4G2 =  getIntent().getIntExtra("Bound4G2" , 100);
        Bound4G2 =  getIntent().getIntExtra("Bound4G2" , 100);
        simNumber =  getIntent().getIntExtra("simNumber" , 1);

        dbHelper = new DatabaseHelper(this);

        routCursor =  dbHelper.ShowSingleTest(routId , "drive");
        totalSamples = routCursor.getCount() ;



        routCursor.moveToFirst();

        String oprator = routCursor.getString(routCursor.getColumnIndex("sim"+simNumber+"Oprator"));
        tv_totalSamples.setText("تعداد کل نمونه ها: "+totalSamples +  "  / اپراتور سیم"+ simNumber + ": " + oprator);


        sr_tvAddress.setText(routCursor.getString(routCursor.getColumnIndex("comments")));

        String jalaliDate = ConvertTimestampToMiladi(
                (long) Integer.parseInt(routCursor.getString(routCursor.getColumnIndex("testDate")))
        );

        sr_tvDate.setText(jalaliDate);


        while(routCursor.isAfterLast() == false) {
            @SuppressLint("Range") Integer innerstr = Integer.valueOf(routCursor.getString(routCursor.getColumnIndex("sim"+simNumber+"SignalStrength")));
            @SuppressLint("Range") Integer innerQuality = Integer.valueOf(routCursor.getString(routCursor.getColumnIndex("sim"+simNumber+"Quality")));

            if (routCursor.getString(routCursor.getColumnIndex("sim"+simNumber+"Tech")).equals("2G")) {
                total2g = total2g + 1;
                if (innerstr >= Bound2G1 && innerstr < -48){
                    totalGood = totalGood + 1 ;
                    total2gGood = total2gGood + 1 ;
                }
                else if (innerstr >= Bound2G2 && innerstr < Bound2G1){
                    totalMid = totalMid + 1 ;
                    total2gMid = total2gMid + 1 ;
                }
                else if ( innerstr < Bound2G2){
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
            else if (routCursor.getString(routCursor.getColumnIndex("sim"+simNumber+"Tech")).equals("3G")) {
                total3g = total3g + 1;
                if (innerstr >= Bound3G1 && innerstr < -48){
                    totalGood = totalGood + 1 ;
                    total3gGood = total3gGood + 1 ;
                }
                else if (innerstr >= Bound3G2 && innerstr < Bound3G1){
                    totalMid = totalMid + 1 ;
                    total3gMid = total3gMid + 1 ;
                }
                else if ( innerstr < Bound3G2){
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
            else if (routCursor.getString(routCursor.getColumnIndex("sim"+simNumber+"Tech")).equals("4G")) {
                total4g = total4g + 1;
                if (innerstr >= Bound4G1 && innerstr < -48){
                    totalGood = totalGood + 1 ;
                    total4gGood = total4gGood + 1 ;
                }
                else if (innerstr >= Bound4G2 && innerstr < Bound4G1){
                    totalMid = totalMid + 1 ;
                    total4gMid = total4gMid + 1 ;
                }
                else if ( innerstr < Bound4G2){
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

                // ------------ RSRQ -----------
                if(innerQuality>=BoundRsrq1 && innerQuality<0){totalRsrqGood = totalRsrqGood+1;}

                else if(innerQuality>=BoundRsrq2 && innerQuality<BoundRsrq1){totalRsrqMid = totalRsrqMid+1; }

                else if(innerstr < BoundRsrq2){totalRsrqBad = totalRsrqBad+1;}

                else {totalRsrqInvalid = totalRsrqInvalid+1; }


            }
            else {
                totalUnknownTech = totalUnknownTech + 1 ;
                totalNoSignal = totalNoSignal + 1;
            }

            routCursor.moveToNext();
        }
        routCursor.close();

        //first Table
        tv_total_2g_value.setText(String.valueOf(total2g) +" ("+String.valueOf((total2g/totalSamples)*100)+"%)");
        tv_total_3g_value.setText(String.valueOf(total3g) +" ("+String.valueOf((total3g/totalSamples)*100)+"%)");
        tv_total_4g_value.setText(String.valueOf(total4g) +" ("+String.valueOf((total4g/totalSamples)*100)+"%)");
        tv_total_unknownTech_value.setText(String.valueOf(totalUnknownTech) +" ("+String.valueOf((totalUnknownTech/totalSamples)*100)+"%)");

        //status Table
        totalGood = total2gGood + total3gGood + total4gGood ;
        totalMid = total2gMid + total3gMid + total4gMid ;
        totalBad = total2gBad + total3gBad + total4gBad ;
        totalNoSignal = total2gNoSignal + total3gNoSignal + total4gNoSignal ;
        totalInvalid = total2gInvalid  + total3gInvalid + total4gInvalid ;
        tv_status_good_value.setText(String.valueOf(totalGood)+" ("+String.valueOf((totalGood*100)/totalSamples ) +"%)");
        tv_status_mid_value.setText(String.valueOf(totalMid)+" ("+String.valueOf((totalMid*100)/totalSamples ) +"%)");
        tv_status_poor_value.setText(String.valueOf(totalBad)+" ("+String.valueOf((totalBad*100)/totalSamples ) +"%)");
        tv_status_noSignal_value.setText(String.valueOf(totalNoSignal)+" ("+String.valueOf((totalNoSignal*100)/totalSamples ) +"%)");
        tv_status_invalid_value.setText(String.valueOf(totalInvalid)+" ("+String.valueOf((totalInvalid*100)/totalSamples ) +"%)");

        //2G Table
        if (total2g > 0){
            tv_status_2g_good_value.setText(String.valueOf(total2gGood)+" ("+ String.valueOf((total2gGood*100)/total2g ) +"%)");
            tv_status_2g_mid_value.setText(String.valueOf(total2gMid)+" ("+String.valueOf((total2gMid*100)/total2g )+"%)");
            tv_status_2g_poor_value.setText(String.valueOf(total2gBad)+" ("+String.valueOf((total2gBad*100)/total2g )+"%)");
            tv_status_2g_noSignal_value.setText(String.valueOf(total2gNoSignal)+" ("+String.valueOf((total2gNoSignal*100)/total2g )+"%)");
            tv_status_2g_invalid_value.setText(String.valueOf(total2gInvalid)+" ("+String.valueOf((total2gInvalid*100)/total2g )+"%)");
        }else {
            tv_status_2g_good_value.setText("0 (0%)");tv_status_2g_mid_value.setText("0 (0%)");
            tv_status_2g_poor_value.setText("0 (0%)"); tv_status_2g_noSignal_value.setText("0 (0%)");
            tv_status_2g_invalid_value.setText("0 (0%)");
        }
        //3G Table
        if (total3g > 0){
            tv_status_3g_good_value.setText(String.valueOf(total3gGood)+" ("+ String.valueOf((total3gGood*100)/total3g ) +"%)");
            tv_status_3g_mid_value.setText(String.valueOf(total3gMid)+" ("+String.valueOf((total3gMid*100)/total3g )+"%)");
            tv_status_3g_poor_value.setText(String.valueOf(total3gBad)+" ("+String.valueOf((total3gBad*100)/total3g )+"%)");
            tv_status_3g_noSignal_value.setText(String.valueOf(total3gNoSignal)+" ("+String.valueOf((total3gNoSignal*100)/total3g )+"%)");
            tv_status_3g_invalid_value.setText(String.valueOf(total3gInvalid)+" ("+String.valueOf((total3gInvalid*100)/total3g )+"%)");
        }else {
            tv_status_3g_good_value.setText("0 (0%)");tv_status_3g_mid_value.setText("0 (0%)");
            tv_status_3g_poor_value.setText("0 (0%)"); tv_status_3g_noSignal_value.setText("0 (0%)");
            tv_status_3g_invalid_value.setText("0 (0%)");
        }
        //4G Table

        if (total4g > 0){
            tv_status_4g_good_value.setText(String.valueOf(total4gGood)+" ("+ String.valueOf((total4gGood*100)/total4g ) +"%)");
            tv_status_4g_mid_value.setText(String.valueOf(total4gMid)+" ("+String.valueOf((total4gMid*100)/total4g )+"%)");
            tv_status_4g_poor_value.setText(String.valueOf(total4gBad)+" ("+String.valueOf((total4gBad*100)/total4g )+"%)");
            tv_status_4g_noSignal_value.setText(String.valueOf(total4gNoSignal)+" ("+String.valueOf((total4gNoSignal*100)/total4g )+"%)");
            tv_status_4g_invalid_value.setText(String.valueOf(total4gInvalid)+" ("+String.valueOf((total4gInvalid*100)/total4g )+"%)");
        }else {
            tv_status_4g_good_value.setText("0 (0%)");
            tv_status_4g_mid_value.setText("0 (0%)");
            tv_status_4g_poor_value.setText("0 (0%)");
            tv_status_4g_noSignal_value.setText("0 (0%)");
            tv_status_4g_invalid_value.setText("0 (0%)");
        }

        //RSRQ Table

        if (total4g > 0){
            tv_status_rsrq_good_value.setText(String.valueOf(totalRsrqGood)+" ("+ String.valueOf((totalRsrqGood*100)/total4g ) +"%)");
            tv_status_rsrq_mid_value.setText(String.valueOf(totalRsrqMid)+" ("+String.valueOf((totalRsrqMid*100)/total4g )+"%)");
            tv_status_rsrq_poor_value.setText(String.valueOf(totalRsrqBad)+" ("+String.valueOf((totalRsrqBad*100)/total4g )+"%)");
            tv_status_rsrq_noSignal_value.setText(String.valueOf(totalRsrqNoSignal)+" ("+String.valueOf((totalRsrqNoSignal*100)/total4g )+"%)");
            tv_status_rsrq_invalid_value.setText(String.valueOf(totalRsrqInvalid)+" ("+String.valueOf((totalRsrqInvalid*100)/total4g )+"%)");
        }else {
            tv_status_rsrq_good_value.setText("0 (0%)");
            tv_status_rsrq_mid_value.setText("0 (0%)");
            tv_status_rsrq_poor_value.setText("0 (0%)");
            tv_status_rsrq_noSignal_value.setText("0 (0%)");
            tv_status_rsrq_invalid_value.setText("0 (0%)");
        }


    }

    public void finishSrSActivity(View view) {
        finish();
    }

    private String ConvertTimestampToMiladi(Long time) {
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

}