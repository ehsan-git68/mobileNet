package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;


import ir.gict.payeshapp.R;
import ir.gict.payeshapp.trashes.TelephonyDataForTest;

public class TestActivity extends AppCompatActivity {
    TelephonyDataForTest telephonyDataForTest;
    Handler handler;
    Handler handler2;
    Runnable runnable;
    Runnable runnable2;
    TextView tv_test1 ,tv_test2 , tv_test3 ;
    String callbackOutput ,simpleOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);
        tv_test1 = findViewById(R.id.tv_test1);
        tv_test2 = findViewById(R.id.tv_test2);
        tv_test3 = findViewById(R.id.tv_test3);
        handler = new Handler();
        telephonyDataForTest = new TelephonyDataForTest(TestActivity.this);

        final int delay = 1000;
        runnable = new Runnable() {
            public void run() {
                tv_test1.setText(telephonyDataForTest.CallbackSim1());
                tv_test2.setText(telephonyDataForTest.CallbackSim2());
                tv_test3.setText(telephonyDataForTest.SimpleTelephonyData());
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