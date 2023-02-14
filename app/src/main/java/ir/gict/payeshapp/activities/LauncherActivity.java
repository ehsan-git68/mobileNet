package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.R;


public class LauncherActivity extends AppCompatActivity {
//    TextView tv ;
    TextView tv_launcherVersion ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_launcher);
        tv_launcherVersion = findViewById(R.id.tv_launcherVersion) ;
        tv_launcherVersion.setText("Version "+ BuildConfig.VERSION_NAME);
//        tv.setText("dd");
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(LauncherActivity.this , LandingActivity.class));
                finish();
            }
        }, 3000);



    }

}