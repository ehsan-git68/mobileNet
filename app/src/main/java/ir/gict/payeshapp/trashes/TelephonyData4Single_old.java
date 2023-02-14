package ir.gict.payeshapp.trashes;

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
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.gict.payeshapp.helper.DatabaseHelper;

public class TelephonyData4Single_old {
    private Context context ;
    public String Strength = "111";

    private TelephonyManager telephonyManager;

    Integer SimNumber ,eNB;

    CellIdentityGsm gsmCellDetails;
    CellIdentityWcdma wcdmaCellDetails;
    CellIdentityLte lteCellDetails;
    CellSignalStrengthGsm gsmSignalDetails;
    CellSignalStrengthWcdma wcdmaSignalDetails;
    CellSignalStrengthLte lteSignalDetails;
    DatabaseHelper databaseHelper ;
    String AndroidRestrictionsStatus;

    Map telephonyDataMap = new HashMap();
    TelephonyManager.CellInfoCallback cellInfoCallback ;

    public TelephonyData4Single_old(@Nullable Context context) {
        this.context = context ;
        databaseHelper = new DatabaseHelper(context) ;
        AndroidRestrictionsStatus = databaseHelper.GetSetting("ignoreAndroidRestrictions");

    }

    public Map FindTelephonyData(){


        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return telephonyDataMap;
        }

        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
//        Toast.makeText(context, "AndroidRestrictionsStatus: "+AndroidRestrictionsStatus, Toast.LENGTH_SHORT).show();
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && AndroidRestrictionsStatus == "0") {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && AndroidRestrictionsStatus.equals("0")) {
            telephonyManager.requestCellInfoUpdate(context.getMainExecutor(), new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> list) {
                    String AllDetailTxt = list.toString();
                    Log.d("AllDetailTxt" , AllDetailTxt);

                }
            });

        }
        else {
            List<CellInfo> cellInfo = telephonyManager.getAllCellInfo();
            String AllDetailTxt = cellInfo.toString();
            telephonyDataMap.put("allDetail" , AllDetailTxt);
        }
        return telephonyDataMap;
    }

}