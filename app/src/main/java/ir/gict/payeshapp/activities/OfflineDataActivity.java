package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;


import java.util.List;

import ir.gict.payeshapp.classes.ExcelExporter;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.dataModels.DbDataModel;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.adapters.RecyclerListAdapter;
import ir.gict.payeshapp.trashes.DriveTestActivity;
import pl.droidsonroids.gif.GifImageView;

public class OfflineDataActivity extends AppCompatActivity {

    Button btn_showDrive , btn_showPoint , btn_showSpeed;
    List<DbDataModel> items;
    DatabaseHelper dbHelper;
    RecyclerListAdapter recyclerAdapter;
    RecyclerView offlineDataList;
    String testType ;
    GifImageView loadingGif;
;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        dbHelper = new DatabaseHelper(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_data);
//        offlineDataList = findViewById(R.id.lv_offlineDataList);
        offlineDataList = findViewById(R.id.localDbRecyclerView);
        btn_showDrive = findViewById(R.id.btn_showDrive);
        btn_showPoint = findViewById(R.id.btn_showPoint);
        btn_showSpeed = findViewById(R.id.btn_showSpeed);
        loadingGif = findViewById(R.id.loadingGif);

        testType =getIntent().getStringExtra("testType" );
        if(testType.equals("drive")){
            btn_showPoint.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showPoint.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showDrive.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.colorAccent, null));
            btn_showDrive.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showSpeed.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showSpeed.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));

        }else if (testType.equals("speed")){
            btn_showPoint.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showPoint.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showDrive.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showDrive.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showSpeed.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.colorAccent, null));
            btn_showSpeed.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
        }else {
            btn_showPoint.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.colorAccent, null));
            btn_showPoint.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showDrive.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showDrive.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showSpeed.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showSpeed.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
        }
        PrepareList();

    }

    public void startDrivetestActivity(View view) {
        startActivity(new Intent(OfflineDataActivity.this , DriveActivity.class));
        finish();
    }

    public void PrepareList(){
        if (testType.equals("speed")){
            items= dbHelper.showOfflineSpeedTestList();
        }else {
            items= dbHelper.ShowDriveTestData(testType);
        }

        if (items.size() == 0){
            Toast.makeText(this, "شما هیچ تستی انجام نداده اید", Toast.LENGTH_SHORT).show();
        }
        recyclerAdapter = new RecyclerListAdapter(this, R.layout.archive_single_item ,items , testType );
        offlineDataList.setLayoutManager(new GridLayoutManager(this , 1));
        offlineDataList.setAdapter(recyclerAdapter);

    }

    public void PointType(View view) {
        testType = "point" ;
        PrepareList();
        btn_showPoint.setBackgroundColor(Color.parseColor("#FDD835"));
        btn_showDrive.setBackgroundColor(Color.parseColor("#1DB7AE"));
        btn_showSpeed.setBackgroundColor(Color.parseColor("#1DB7AE"));
    }

    public void DriveType(View view) {
        testType = "drive" ;
        PrepareList();
        btn_showPoint.setBackgroundColor(Color.parseColor("#1DB7AE"));
        btn_showDrive.setBackgroundColor(Color.parseColor("#FDD835"));
        btn_showSpeed.setBackgroundColor(Color.parseColor("#1DB7AE"));

    }

    public void speedType(View view) {
        testType = "speed" ;
        PrepareList();
        btn_showPoint.setBackgroundColor(Color.parseColor("#1DB7AE"));
        btn_showDrive.setBackgroundColor(Color.parseColor("#1DB7AE"));
        btn_showSpeed.setBackgroundColor(Color.parseColor("#FDD835"));

    }

    public void deleteAllTest(View view) {

    }

    public void exportAllTest(View view) {
        SQLiteDatabase database; // Assuming you have access to your SQLite database
        database = dbHelper.getWritableDatabase(); // Example: DBHelper is your SQLiteOpenHelper subclass
        if(testType.equals("drive")){
            ExcelExporter.exportToExcel(this,database,"drivetest_nodes" , loadingGif);
        }else if(testType.equals("speed")){
            ExcelExporter.exportToExcel(this,database,"tbl_speedtest" , loadingGif);
        }else {}
    }
}