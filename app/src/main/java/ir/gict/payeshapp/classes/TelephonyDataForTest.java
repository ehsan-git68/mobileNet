package ir.gict.payeshapp.classes;

import static android.content.Context.TELEPHONY_SERVICE;

import android.Manifest;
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
import android.telephony.TelephonyManager;
import android.telephony.gsm.GsmCellLocation;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TelephonyDataForTest {
    String AllDetailTxt;
    private Context context;
    private TelephonyManager telephonyManager;
    List<CellInfo> cellInfo;
    TelephonyManager.CellInfoCallback cellInfoCallback ;

    public TelephonyDataForTest(@Nullable Context context) {
        this.context = context;
    }

    public String CallbackTelephonyData() {

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }

        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cellInfoCallback =  new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> list) {
                    cellInfo = list ;
                    AllDetailTxt = list.toString();

                }
            };
            telephonyManager.requestCellInfoUpdate(context.getMainExecutor(),cellInfoCallback);
        }else{
            AllDetailTxt = "Lessthan Android 10";
        }

        return AllDetailTxt;

    }
    public String SimpleTelephonyData() {

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        cellInfo = telephonyManager.getAllCellInfo();
        AllDetailTxt = cellInfo.toString();

        return AllDetailTxt;

    }



}