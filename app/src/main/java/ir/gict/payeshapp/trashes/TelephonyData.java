package ir.gict.payeshapp.trashes;

import static android.content.Context.TELEPHONY_SERVICE;
import static android.content.Context.TELEPHONY_SUBSCRIPTION_SERVICE;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityWcdma;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TelephonyData {
    private Context context;
    public String Strength = "111";

    private TelephonyManager telephonyManager;
    SubscriptionManager subscriptionManager ;

    Integer SimNumber;

    CellIdentityGsm gsmCellDetails;
    CellIdentityWcdma wcdmaCellDetails;
    CellIdentityLte lteCellDetails;
    CellSignalStrengthGsm gsmSignalDetails;
    CellSignalStrengthWcdma wcdmaSignalDetails;
    CellSignalStrengthLte lteSignalDetails;
    Integer eNB;
    List<CellInfo> cellInfo ;
    Map telephonyDataMap  ;
    TelephonyManager.CellInfoCallback cellInfoCallback ;

    public TelephonyData(@Nullable Context context) {
        this.context = context;
    }

    public Map FindTelephonyData() {
        SimNumber = 1;
        telephonyDataMap = new HashMap() ;

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return telephonyDataMap;
        }
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        subscriptionManager = (SubscriptionManager) context.getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
//        int dataSimSlot = 0;
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
//            dataSimSlot = subscriptionManager.getDefaultDataSubscriptionId();
//        }
//        SubscriptionInfo subscriptionInfo = subscriptionManager.from(context).getActiveSubscriptionInfo(dataSimSlot);
//        if (subscriptionInfo != null) {
//            String operatorName = subscriptionInfo.getDisplayName().toString();
//            String simSerialNumber = subscriptionInfo.getIccId();
//            Log.d("Data SIM Info", "Operator Name: " + operatorName + ", SIM Serial Number: " + simSerialNumber);
//        } else {
//            Log.d("Data SIM Info", "No active data SIM found.");
//        }
        // ممکن است در صورت نبودن سیم کارت دچار خطا شویم
//        Log.i(TelephonyData.class.getSimpleName(), "getActiveSubscriptionInfoCount: "+ subscriptionManager.getActiveSubscriptionInfoCount());

//        Log.i(TelephonyData.class.getSimpleName(), "isNetworkRoaming: "+ subscriptionManager.getSubscriptionIds(1));
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            Log.i(TelephonyData.class.getSimpleName(), "getAccessibleSubscriptionInfoList: "+ subscriptionManager.getAccessibleSubscriptionInfoList());
//            Log.i(TelephonyData.class.getSimpleName(), "getCompleteActiveSubscriptionInfoList: "+ subscriptionManager.getCompleteActiveSubscriptionInfoList());
//        }
//        Log.i(TelephonyData.class.getSimpleName(), "DisplayName: "+ subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getDisplayName());
//        Log.i(TelephonyData.class.getSimpleName(), "CarrierName: "+ subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getCarrierName());
//
//
//        if (subscriptionManager.getActiveSubscriptionInfoCount() > 1){
//            Log.i(TelephonyData.class.getSimpleName(), "getActiveSubscriptionInfoForSimSlotIndex2: "+ subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getDisplayName());
//            Log.i(TelephonyData.class.getSimpleName(), "getActiveSubscriptionInfoForSimSlotIndex2: "+ subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getCarrierName());
//        }
//
//        Log.i(TelephonyData.class.getSimpleName(), "getActiveSubscriptionInfo: "+ subscriptionManager.getActiveSubscriptionInfo(2));

        cellInfo = telephonyManager.getAllCellInfo();
        telephonyDataMap.put("allDetail" , cellInfo.toString());
//        Log.i(TelephonyData.class.getSimpleName(), "getLine1Number: "+ telephonyManager.getLine1Number());
//        Log.i(TelephonyData.class.getSimpleName(), "getNetworkOperator: "+ telephonyManager.getNetworkOperator());
//        Log.i(TelephonyData.class.getSimpleName(), "getNetworkOperatorName: "+ telephonyManager.getNetworkOperatorName());
//        Log.i(TelephonyData.class.getSimpleName(), "getSimOperator: "+ telephonyManager.getSimOperator());
//        Log.i(TelephonyData.class.getSimpleName(), "getSimOperatorName: "+ telephonyManager.getSimOperatorName());
//        Log.i(TelephonyData.class.getSimpleName(), "isNetworkRoaming: "+ telephonyManager.isNetworkRoaming());
//        Log.i(TelephonyData.class.getSimpleName(), "getPhoneCount: "+ telephonyManager.getPhoneCount());
//        Log.i(TelephonyData.class.getSimpleName(), "getCellLocation: "+ telephonyManager.getCellLocation());
//        Log.i(TelephonyData.class.getSimpleName(), "getNetworkType: "+ telephonyManager.getNetworkType());
//        Log.i(TelephonyData.class.getSimpleName(), "getCallState: "+ telephonyManager.getCallState());
//
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            Log.i(TelephonyData.class.getSimpleName(), "getSimState1: "+ telephonyManager.getSimState(0));
//            Log.i(TelephonyData.class.getSimpleName(), "getSimState2: "+ telephonyManager.getSimState(1));
//            Log.i(TelephonyData.class.getSimpleName(), "getNetworkSpecifier: "+ telephonyManager.getNetworkSpecifier());
//            Log.i(TelephonyData.class.getSimpleName(), "getCarrierConfig: "+ telephonyManager.getCarrierConfig());
//        }
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//            Log.i(TelephonyData.class.getSimpleName(), "getSimCarrierIdName: "+ telephonyManager.getSimCarrierIdName());
//        }
//
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            Log.i(TelephonyData.class.getSimpleName(), "getCarrierIdFromSimMccMnc: "+ telephonyManager.getCarrierIdFromSimMccMnc());
//            Log.i(TelephonyData.class.getSimpleName(), "getSimSpecificCarrierIdName: "+ telephonyManager.getSimSpecificCarrierIdName());
//        }
//
//        Log.i(TelephonyData.class.getSimpleName(), "getPhoneCount: "+ telephonyManager.isNetworkRoaming());

        try {

                for (CellInfo info : cellInfo) {
                    String SimNumberString =  String.valueOf(SimNumber);

                    if (info.isRegistered()){

                        if (info instanceof CellInfoGsm) {
                            gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                            gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();

                            if (gsmCellDetails.getMnc() == 11) {
                                telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MCI");
                            } else if (gsmCellDetails.getMnc() == 35) {
                                telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MTN");
                            } else if (gsmCellDetails.getMnc() == 12) {
                                telephonyDataMap.put("sim" + SimNumberString + "Oprator", "Hiweb");
                            } else {
                                telephonyDataMap.put("sim" + SimNumberString + "Oprator", "unknown");
                            }

                            telephonyDataMap.put("sim" + SimNumberString + "SignalStrength", gsmSignalDetails.getDbm());
                            telephonyDataMap.put("sim" + SimNumberString + "Asu", gsmSignalDetails.getAsuLevel());
                            telephonyDataMap.put("sim" + SimNumberString + "Level", gsmSignalDetails.getLevel());

                            telephonyDataMap.put("sim" + SimNumberString + "SiteId", gsmCellDetails.getCid());
                            telephonyDataMap.put("sim" + SimNumberString + "CellId", gsmCellDetails.getCid());
                            telephonyDataMap.put("sim" + SimNumberString + "Mnc", gsmCellDetails.getMnc());
                            telephonyDataMap.put("sim" + SimNumberString + "Lac", gsmCellDetails.getLac());

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                telephonyDataMap.put("sim" + SimNumberString + "Arfcn", gsmCellDetails.getArfcn());
                            }else{
                                telephonyDataMap.put("sim" + SimNumberString + "Arfcn", "");
                            }

                            telephonyDataMap.put("sim"+SimNumberString+"Tech" , "2G");
                            telephonyDataMap.put("sim" + SimNumberString + "Quality", 22222);


                        }
                        else if (info instanceof CellInfoWcdma) {
                            wcdmaSignalDetails = ((CellInfoWcdma) info).getCellSignalStrength();
                            wcdmaCellDetails = ((CellInfoWcdma) info).getCellIdentity();

                            if (wcdmaCellDetails.getMnc() == 11){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MCI");
                            }else if(wcdmaCellDetails.getMnc() == 35){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MTN");
                            }else if(wcdmaCellDetails.getMnc() == 12){telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "Hiweb");
                            }else{telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "unknown"); }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                                telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getEcNo());
                                String RscpStr = String.valueOf(wcdmaSignalDetails);
                                String searchRscp  = "ss";
                                if (RscpStr.indexOf(searchRscp.toLowerCase()) != -1 ) {
                                    Integer rsrqCharIndex = RscpStr.indexOf(searchRscp.toLowerCase())+3;
                                    String stringOfRscp = RscpStr.substring(rsrqCharIndex,rsrqCharIndex+4).trim();
                                    telephonyDataMap.put("sim" + SimNumberString + "SignalStrength", Integer.parseInt(stringOfRscp));
                                }else{
                                    telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getDbm());
                                }
                            }else {
                                telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getDbm());
                            }
                            telephonyDataMap.put("sim"+SimNumberString+"Asu" , wcdmaSignalDetails.getAsuLevel());
                            telephonyDataMap.put("sim"+SimNumberString+"Level" , wcdmaSignalDetails.getLevel());

                            telephonyDataMap.put("sim"+SimNumberString+"SiteId" , wcdmaCellDetails.getCid() % 65536);
                            telephonyDataMap.put("sim"+SimNumberString+"CellId" , wcdmaCellDetails.getCid());
                            telephonyDataMap.put("sim"+SimNumberString+"Mnc" , wcdmaCellDetails.getMnc());
                            telephonyDataMap.put("sim"+SimNumberString+"Lac" , wcdmaCellDetails.getLac());
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) { telephonyDataMap.put("sim" + SimNumberString + "Arfcn", wcdmaCellDetails.getUarfcn());
                            }else{ telephonyDataMap.put("sim" + SimNumberString + "Arfcn", ""); }

                            telephonyDataMap.put("sim"+SimNumberString+"Tech" , "3G");
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                telephonyDataMap.put("sim" + SimNumberString + "Quality", wcdmaSignalDetails.getEcNo());
                            }else {
                                telephonyDataMap.put("sim" + SimNumberString + "Quality", "-");
                            }


                        }
                        else if (info instanceof CellInfoLte) {
                            lteSignalDetails = ((CellInfoLte) info).getCellSignalStrength();
                            lteCellDetails = ((CellInfoLte) info).getCellIdentity();

//                            Toast.makeText(context, "getTimingAdvance: "+lteSignalDetails.getTimingAdvance(), Toast.LENGTH_SHORT).show();
//
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                                Toast.makeText(context, "getRssnr: "+lteSignalDetails.getRssnr(), Toast.LENGTH_SHORT).show();
//                            }
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                                Toast.makeText(context, "getBandwidth: "+lteCellDetails.getBandwidth(), Toast.LENGTH_SHORT).show();
//                            }
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                                Toast.makeText(context, "getBands: "+lteCellDetails.getBands(), Toast.LENGTH_SHORT).show();
//                            }


                            if (lteCellDetails.getMnc() == 11){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MCI");
                            }else if(lteCellDetails.getMnc() == 35){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MTN");
                            }else if(lteCellDetails.getMnc() == 12){telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "Hiweb");
                            }else{telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "unknownOprator"); }

                            String cellidHex = DecToHex(lteCellDetails.getCi());
                            String eNBHex = cellidHex.substring(0, cellidHex.length()-2);
                            eNB = HexToDec(eNBHex);

                            telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , lteSignalDetails.getDbm());
                            telephonyDataMap.put("sim"+SimNumberString+"Asu" , lteSignalDetails.getAsuLevel());
                            telephonyDataMap.put("sim"+SimNumberString+"Level" , lteSignalDetails.getLevel());

                            telephonyDataMap.put("sim"+SimNumberString+"SiteId" , eNB);
                            telephonyDataMap.put("sim"+SimNumberString+"CellId" , lteCellDetails.getCi());
                            telephonyDataMap.put("sim"+SimNumberString+"Mnc" , lteCellDetails.getMnc());
                            telephonyDataMap.put("sim"+SimNumberString+"Lac" , lteCellDetails.getTac());
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                telephonyDataMap.put("sim" + SimNumberString + "Arfcn", lteCellDetails.getEarfcn());
                            }else{
                                telephonyDataMap.put("sim" + SimNumberString + "Arfcn", "");
                            }
                            telephonyDataMap.put("sim"+SimNumberString+"Tech" , "4G");

                            //Calculate Quality for 4G
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
                                telephonyDataMap.put("sim" + SimNumberString + "Quality", lteSignalDetails.getRsrq());
                            }else{
                                String lteSignalStr = String.valueOf(lteSignalDetails);
                                String searchQuality  = "rsrq";
                                if (lteSignalStr.indexOf(searchQuality.toLowerCase()) != -1 ) {
                                    Integer rsrqCharIndex = lteSignalStr.indexOf(searchQuality.toLowerCase())+5;
                                    String stringOfQuality = lteSignalStr.substring(rsrqCharIndex,rsrqCharIndex+3).trim();
                                    telephonyDataMap.put("sim" + SimNumberString + "Quality", Integer.parseInt(stringOfQuality));
                                }else{
                                    telephonyDataMap.put("sim" + SimNumberString + "Quality", 44444);
                                }
                            }
                        }
                        else{
                            telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , 10101);
                            telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "technologyNotDetected");
                            telephonyDataMap.put("sim"+SimNumberString+"Tech" , "technologyNotDetected");
                        }
                        SimNumber = SimNumber + 1 ;
                    } // end of isRegistered
                } // end of for

            }catch (Exception e){
            Toast.makeText(context, "خطایی در دریافت اطلاعات سیم کارت پیش آمده است", Toast.LENGTH_SHORT).show();
        }

        telephonyDataMap.put("simNumber" , SimNumber);

        if(SimNumber == 1){
                telephonyDataMap.put("sim1SignalStrength" , 0);
                telephonyDataMap.put("sim1Asu" , 0);
                telephonyDataMap.put("sim1Level" , 0);
                telephonyDataMap.put("sim1SiteId" , 0);
                telephonyDataMap.put("sim1CellId" , 0);
                telephonyDataMap.put("sim1Mnc" , 0);
                telephonyDataMap.put("sim1Lac" , 0);
                telephonyDataMap.put("sim1Tech" , "unknown");
                telephonyDataMap.put("sim1Oprator" , "unknown");
                telephonyDataMap.put("sim2SignalStrength" , 0);
                telephonyDataMap.put("sim2Asu" , 0);
                telephonyDataMap.put("sim2Level" , 0);
                telephonyDataMap.put("sim2SiteId" , 0);
                telephonyDataMap.put("sim2CellId" , 0);
                telephonyDataMap.put("sim2Mnc" , 0);
                telephonyDataMap.put("sim2Lac" , 0);
                telephonyDataMap.put("sim2Tech" , "unknown");
                telephonyDataMap.put("sim2Oprator" , "unknown");
                telephonyDataMap.put("sim1Quality" , 0);
                telephonyDataMap.put("sim2Quality" , 0);

            }
        if(SimNumber == 2){
                telephonyDataMap.put("sim2SignalStrength" , 0);
                telephonyDataMap.put("sim2Asu" , 0);
                telephonyDataMap.put("sim2Level" , 0);
                telephonyDataMap.put("sim2SiteId" , 0);
                telephonyDataMap.put("sim2CellId" , 0);
                telephonyDataMap.put("sim2Mnc" , 0);
                telephonyDataMap.put("sim2Lac" , 0);
                telephonyDataMap.put("sim2Tech" , "unknown");
                telephonyDataMap.put("sim2Oprator" , "unknown");
                telephonyDataMap.put("sim2Quality" , 0);

            }

        return telephonyDataMap;

    }

    // Decimal -> hexadecimal
    public String DecToHex(int dec){
        return String.format("%x", dec);
    }
    // hex -> decimal
    public int HexToDec(String hex){
        return Integer.parseInt(hex, 16);
    }
}