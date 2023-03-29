package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.Handler;
import android.telephony.SubscriptionManager;
import android.widget.TextView;


import ir.gict.payeshapp.R;
import ir.gict.payeshapp.classes.TelephonyDataForTest;

public class TestActivity extends AppCompatActivity {
    TelephonyDataForTest telephonyDataForTest;
    Handler handler;
    Runnable runnable;
    TextView tv_callBack ,tv_simple ;
    String callbackOutput ,simpleOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);
        tv_callBack = findViewById(R.id.tv_testtext);
        tv_simple = findViewById(R.id.tv_testtext2);
        handler = new Handler();
        telephonyDataForTest = new TelephonyDataForTest(TestActivity.this);
        final int delay = 1000;
        runnable = new Runnable() {
            public void run() {
                tv_callBack.setText(telephonyDataForTest.CallbackTelephonyData());
//                tv_simple.setText(telephonyDataForTest.SimpleTelephonyData());
                handler.postDelayed(this, delay);
            }
        };
        handler.postDelayed(runnable, delay);

//        SubscriptionManager.from(this).addOnSubscriptionsChangedListener(mSubscriptionListener);
    }

//    private final SubscriptionManager.OnSubscriptionsChangedListener mSubscriptionListener = new SubscriptionManager.OnSubscriptionsChangedListener() {
//        @Override
//        public void onSubscriptionsChanged() {
//            tv_callBack.setText(telephonyDataForTest.CallbackTelephonyData());
//            tv_simple.setText(telephonyDataForTest.SimpleTelephonyData());
//        }
//    };

}