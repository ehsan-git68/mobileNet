package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;


import java.util.List;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.dataModels.DbDataModel;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.adapters.RecyclerListAdapter;

public class OfflineDataActivity extends AppCompatActivity {

    Button btn_showDrive , btn_showPoint;
    List<DbDataModel> items;
    DatabaseHelper dbHelper;
    RecyclerListAdapter recyclerAdapter;
    RecyclerView offlineDataList;
    String testType ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        dbHelper = new DatabaseHelper(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_data);
//        offlineDataList = findViewById(R.id.lv_offlineDataList);
        offlineDataList = findViewById(R.id.localDbRecyclerView);
        btn_showDrive = findViewById(R.id.btn_showDrive);
        btn_showPoint = findViewById(R.id.btn_showPoint);

        testType =getIntent().getStringExtra("testType" );
        if(testType.equals("drive")){
            btn_showPoint.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showPoint.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showDrive.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.colorAccent, null));
            btn_showDrive.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));

        }else{
            btn_showPoint.setBackgroundColor(ResourcesCompat.getColor(getResources(), R.color.colorAccent, null));
            btn_showPoint.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
            btn_showDrive.setBackgroundColor(Color.parseColor("#1DB7AE"));
            btn_showDrive.setTextColor(ResourcesCompat.getColor(getResources(), R.color.colorPrimaryDark, null));
        }
        PrepareList(testType);

    }

    public void startDrivetestActivity(View view) {
        startActivity(new Intent(OfflineDataActivity.this , DriveTestActivity.class));
        finish();
    }

    public void PrepareList(String testType){

        items= dbHelper.ShowDriveTestData(testType);
        if (items.size() == 0){
            Toast.makeText(this, "شما هیچ تستی انجام نداده اید", Toast.LENGTH_SHORT).show();
        }
        recyclerAdapter = new RecyclerListAdapter(this, R.layout.archive_single_item ,items , testType );
        offlineDataList.setLayoutManager(new GridLayoutManager(this , 1));
        offlineDataList.setAdapter(recyclerAdapter);

    }

    public void PointType(View view) {
        PrepareList("point");
        btn_showPoint.setBackgroundColor(Color.parseColor("#FDD835"));
        btn_showDrive.setBackgroundColor(Color.parseColor("#1DB7AE"));
    }

    public void DriveType(View view) {
        PrepareList("drive");
        btn_showPoint.setBackgroundColor(Color.parseColor("#1DB7AE"));
        btn_showDrive.setBackgroundColor(Color.parseColor("#FDD835"));

    }




}