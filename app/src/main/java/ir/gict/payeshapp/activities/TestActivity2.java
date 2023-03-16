package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.TelephonyManager;
import android.widget.TextView;
import android.telephony.SignalStrength;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import ir.gict.payeshapp.R;

public class TestActivity2 extends AppCompatActivity {
    TextView tv_ping ;
    String url = "http://programchi.ir" ;


    private TextView tvSim1SignalLevel, tvSim2SignalLevel;
    private TelephonyManager telephonyManager;
    private SignalLevelListener signalLevelListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test2);
//        tv_ping = findViewById(R.id.tv_ping) ;
////        tv_ping.setText(ping());
//        signalLevelListener = new SignalLevelListener();
//        telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
//        telephonyManager.listen(signalLevelListener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);

        telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);

// Create a PhoneStateListener to receive updates about the cellular network state
        PhoneStateListener phoneStateListener = new PhoneStateListener() {
            @Override
            public void onServiceStateChanged(ServiceState serviceState) {
                int simSlotIndex = serviceState.getState(); // Get the SIM slot index

                if (simSlotIndex == 0) {
                    // SIM 1 information
                    int state = serviceState.getState();
                    // Handle the state change for SIM 1
                } else if (simSlotIndex == 1) {
                    // SIM 2 information
                    int state = serviceState.getState();
                    // Handle the state change for SIM 2
                }
            }
        };

// Register the PhoneStateListener with the TelephonyManager
        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_SERVICE_STATE);


    }
    public class SignalLevelListener extends PhoneStateListener {
//        @Override
//        public void onSignalStrengthsChanged(SignalStrength signalStrength) {
//            super.onSignalStrengthsChanged(signalStrength);
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                tv_ping.setText(String.valueOf(signalStrength.getEvdoSnr()));
//            }
//        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        telephonyManager.listen(signalLevelListener, PhoneStateListener.LISTEN_NONE);
    }

//    public String ping() {
//            String str = "";
//            try {
//                Process process = Runtime.getRuntime().exec(
//                        "/system/bin/ping -c 8 " + url);
//                BufferedReader reader = new BufferedReader(new InputStreamReader(
//                        process.getInputStream()));
//                int i;
//                char[] buffer = new char[4096];
//                StringBuffer output = new StringBuffer();
//                while ((i = reader.read(buffer)) > 0)
//                    output.append(buffer, 0, i);
//                reader.close();
//                // body.append(output.toString()+"\n");
//                str = output.toString();
//                // Log.d(TAG, str);
//            } catch (IOException e) {
//                // body.append("Error\n");
//                e.printStackTrace();
//            }
//            return str;
//
//    }
}