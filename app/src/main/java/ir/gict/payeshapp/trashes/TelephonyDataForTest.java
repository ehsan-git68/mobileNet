package ir.gict.payeshapp.trashes;

import static android.content.Context.TELEPHONY_SERVICE;
import static android.content.Context.TELEPHONY_SUBSCRIPTION_SERVICE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityWcdma;
import android.telephony.CellInfo;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.telephony.gsm.GsmCellLocation;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TelephonyDataForTest {
    String AllDetailTxt;
    String AllDetailTxt1;
    String AllDetailTxt2;
    String AllDetailTxt3;
    private Context context;
    private TelephonyManager telephonyManager;
    private TelephonyManager telephonyManager2;
    List<CellInfo> cellInfo;
    TelephonyManager.CellInfoCallback cellInfoCallback;
    TelephonyManager.CellInfoCallback cellInfoCallback2;

    public TelephonyDataForTest(@Nullable Context context) {
        this.context = context;
    }

    SubscriptionManager subscriptionManager;

//    public String CallbackTelephonyData() {
//
//        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            return null;
//        }
//
//        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            cellInfoCallback =  new TelephonyManager.CellInfoCallback() {
//                @Override
//                public void onCellInfo(@NonNull List<CellInfo> list) {
//                    cellInfo = list ;
//                    AllDetailTxt= "";
//                    for(int i = 0 ;  i<cellInfo.size() ; i++){
//                        String str = cellInfo.get(i).toString();
//                        if (str.contains("mRegistered=YES")){
//                            AllDetailTxt = AllDetailTxt+"\n\n"+str;
//                        }
//                    }
//                }
//            };
//            telephonyManager.createForSubscriptionId(1).requestCellInfoUpdate(context.getMainExecutor(),cellInfoCallback);
//            telephonyManager.createForSubscriptionId(2).requestCellInfoUpdate(context.getMainExecutor(),cellInfoCallback);
//        }else{
//            AllDetailTxt = "Less than Android 10";
//        }
//
////        cellInfo = telephonyManager.getAllCellInfo();
////        AllDetailTxt = "";
////        for(int i = 0 ;  i<cellInfo.size() ; i++){
////            String str = cellInfo.get(i).toString();
////            if (str.contains("mRegistered=YES")){
////                AllDetailTxt = AllDetailTxt+"\n\n"+str;
////            }
////        }
//
//        return AllDetailTxt;
//    }

    public String SimpleTelephonyData() {
        String AllDetailTxt;

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            telephonyManager = telephonyManager.createForSubscriptionId(1);
        }
        cellInfo = telephonyManager.getAllCellInfo();
        AllDetailTxt = "";
        for (int i = 0; i < cellInfo.size(); i++) {
            String str = cellInfo.get(i).toString();
            if (str.contains("mRegistered=YES")) {
                AllDetailTxt = AllDetailTxt + "\n\n" + str;
            }
        }

        return AllDetailTxt;

    }

    @SuppressLint("MissingPermission")
    public String CallbackSim1() {

        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        final String[] ss = {"ttttt"};

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cellInfoCallback = new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> cellInfo) {


                    AllDetailTxt1 = "";
                    for (int i = 0; i < cellInfo.size(); i++) {
                        String str = cellInfo.get(i).toString();
                        if (str.contains("mRegistered=YES")) {
                            AllDetailTxt1 = AllDetailTxt1 + "\n\n" + str;
                        }
                    }
                }
            };
            telephonyManager.createForSubscriptionId(findSubscriptionId(0)).requestCellInfoUpdate(context.getMainExecutor(), cellInfoCallback);
        } else {
            AllDetailTxt1 = "Less than Android 10";
        }
        return AllDetailTxt1;
    }

    public String CallbackSim2() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        final String[] ss = {"kkkkkkk"};
        telephonyManager2 = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cellInfoCallback2 = new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> cellInfo) {
                    AllDetailTxt2 = "";
                    for (int i = 0; i < cellInfo.size(); i++) {
                        String str = cellInfo.get(i).toString();
                        if (str.contains("mRegistered=YES")) {

                            AllDetailTxt2 = AllDetailTxt2 + "\n\n" + str;
                        }
                    }

                }
            };
            telephonyManager2.createForSubscriptionId(findSubscriptionId(1)).requestCellInfoUpdate(context.getMainExecutor(), cellInfoCallback2);

        } else {
            AllDetailTxt2 = "Less than Android 10";
        }
        return AllDetailTxt2;
    }

    public String CallbackTotal() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        telephonyManager2 = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cellInfoCallback2 = new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> list) {
                    cellInfo = list;
                    AllDetailTxt3 = "";
                    for (int i = 0; i < cellInfo.size(); i++) {
                        String str = cellInfo.get(i).toString();
                        if (str.contains("mRegistered=YES")) {
                            AllDetailTxt3 = AllDetailTxt3 + "\n\n" + str;
                        }
                    }
                }
            };
            telephonyManager2.requestCellInfoUpdate(context.getMainExecutor(), cellInfoCallback2);

        } else {
            AllDetailTxt3 = "Less than Android 10";
        }
        return AllDetailTxt3;
    }


    public Integer findSubscriptionId(Integer slotId) {
        subscriptionManager = (SubscriptionManager) context.getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                return 0;
            }
            return subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(slotId).getSubscriptionId();
        }
        return 0 ;
    }

}