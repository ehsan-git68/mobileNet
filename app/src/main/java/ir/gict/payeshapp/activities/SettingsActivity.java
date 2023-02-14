package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ScrollView;
import android.widget.Switch;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;


public class SettingsActivity extends AppCompatActivity {
    ScrollView scrollView;
    Switch sw_changeBgSamplingStatus ;
    Switch sw_androidRestrictionsStatus ;
    DatabaseHelper dbHelper ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        scrollView=findViewById(R.id.sv_settings);
        sw_changeBgSamplingStatus = findViewById(R.id.sw_changeBgSamplingStatus);
        sw_androidRestrictionsStatus = findViewById(R.id.sw_androidRestrictionsStatus);
        dbHelper = new DatabaseHelper(this);

        String backgroundSamplingStatus = dbHelper.GetSetting("backgroundSampling");
        if (backgroundSamplingStatus.equals("1")){
            sw_changeBgSamplingStatus.setChecked(true);
        }else{
            sw_changeBgSamplingStatus.setChecked(false);
        }
        sw_changeBgSamplingStatus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    dbHelper.ChangeSetting("backgroundSampling" , "activate");
                }else {
                    dbHelper.ChangeSetting("backgroundSampling" , "deactivate");
                }
            }
        });


        String AndroidRestrictionsStatus = dbHelper.GetSetting("ignoreAndroidRestrictions");
        if (AndroidRestrictionsStatus.equals("1")){
            sw_androidRestrictionsStatus.setChecked(true);
        }else{
            sw_androidRestrictionsStatus.setChecked(false);
        }
        sw_androidRestrictionsStatus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked){
                    dbHelper.ChangeSetting("ignoreAndroidRestrictions" , "activate");
                }else {
                    dbHelper.ChangeSetting("ignoreAndroidRestrictions" , "deactivate");
                }
            }
        });

    }

    public void finishActivity(View view) {
        finish();
    }


    public void ShowVideoHelp(View view) {
        startActivity(new Intent(SettingsActivity.this , VideoPlayerActivity.class));
    }

    public void ShowTickets(View view) {
        startActivity(new Intent(SettingsActivity.this , TicketsActivity.class));
    }

    public void ShowQuestions(View view) {
        startActivity(new Intent(SettingsActivity.this , CommonQuestionsActivity.class));

    }

    public void ShowRestrictionsHelpPopup(View view) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.restrictions_help_popup);
        dialog.show();
    }

    public void openPermissionsPage(View view) {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + this.getPackageName()));
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            this.startActivity(intent);
    }
}