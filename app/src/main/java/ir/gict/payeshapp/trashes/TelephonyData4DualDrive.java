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
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.gict.payeshapp.helper.DatabaseHelper;

public class TelephonyData4DualDrive {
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
    SubscriptionManager subscriptionManager ;


    Map telephonyDataMap = new HashMap();
    TelephonyManager.CellInfoCallback cellInfoCallback ;

    public TelephonyData4DualDrive(@Nullable Context context) {
        this.context = context ;
        databaseHelper = new DatabaseHelper(context) ;
        AndroidRestrictionsStatus = databaseHelper.GetSetting("ignoreAndroidRestrictions");

    }

    public Map FindTelephonyData(Integer selectedMnc , Integer sampleCounter){

        SimNumber = 1;

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return telephonyDataMap;
        }

        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);

        subscriptionManager = (SubscriptionManager) context.getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
        Integer numOfActiveSimCard =  subscriptionManager.getActiveSubscriptionInfoCount();
        Integer subId1 = null;
        Integer subId2 = null;
        switch(numOfActiveSimCard) {
            case 0:
                telephonyDataMap.put( "sim1DisplaySim", "Not Assign");
                telephonyDataMap.put("sim1CarrierName", "Not Assign");
                telephonyDataMap.put( "sim2DisplaySim", "Not Assign");
                telephonyDataMap.put("sim2CarrierName", "Not Assign");
                telephonyDataMap.put("sim1IsRoaming", "0");
                telephonyDataMap.put("sim2IsRoaming", "0");
                break;
            case 2:
                telephonyDataMap.put( "sim1DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getDisplayName());
                telephonyDataMap.put("sim1CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getCarrierName());
                subId1 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getSubscriptionId();
                telephonyDataMap.put("sim1IsRoaming", subscriptionManager.isNetworkRoaming(subId1));
                telephonyDataMap.put( "sim2DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getDisplayName());
                telephonyDataMap.put("sim2CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getCarrierName());
                subId2 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getSubscriptionId();
                telephonyDataMap.put("sim2IsRoaming", subscriptionManager.isNetworkRoaming(subId2));
                break;
            case 1:
                if (subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0) != null){
                    telephonyDataMap.put( "sim1DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getDisplayName());
                    telephonyDataMap.put("sim1CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getCarrierName());
                    subId1 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getSubscriptionId();
                    telephonyDataMap.put("sim1IsRoaming", subscriptionManager.isNetworkRoaming(subId1));
                    telephonyDataMap.put( "sim2DisplaySim", "Not Assign");
                    telephonyDataMap.put("sim2CarrierName", "Not Assign");
                    telephonyDataMap.put("sim2IsRoaming", "0");

                }else{
                    // slot 1 is empty and slot2 is Assigned
                    telephonyDataMap.put( "sim2DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getDisplayName());
                    telephonyDataMap.put("sim2CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getCarrierName());
                    subId2 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getSubscriptionId();
                    telephonyDataMap.put("sim2IsRoaming", subscriptionManager.isNetworkRoaming(subId2));
                    telephonyDataMap.put( "sim1DisplaySim", "Not Assign");
                    telephonyDataMap.put("sim1CarrierName", "Not Assign");
                    telephonyDataMap.put("sim1IsRoaming", "0");

                }

                break;
            default:
//                telephonyDataMap.put( "sim1DisplaySim", "Not Assign");
//                telephonyDataMap.put("sim1CarrierName", "Not Assign");
//                telephonyDataMap.put( "sim2DisplaySim", "Not Assign");
//                telephonyDataMap.put("sim2CarrierName", "Not Assign");
//                telephonyDataMap.put("sim1IsRoaming", "0");
//                telephonyDataMap.put("sim2IsRoaming", "0");
        }



        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && AndroidRestrictionsStatus.equals("0")) {
            cellInfoCallback =  new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> cellInfo) {
                    String AllDetailTxt = cellInfo.toString();
                    Log.d("AllDetailTxt" , AllDetailTxt);
                    if(sampleCounter <=1){
                        telephonyDataMap.put("allDetail" , AllDetailTxt);

                    }else {
                        telephonyDataMap.put("allDetail" , "");
                    }
                    try {

                        for (CellInfo info : cellInfo) {

                            String SimNumberString =  String.valueOf(SimNumber);

                            if (info.isRegistered()){

                                if (info instanceof CellInfoGsm) {

                                    gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                                    gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();

                                    if (gsmCellDetails.getMnc() == selectedMnc){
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
                                        SimNumber = SimNumber+1 ;
                                    }



                                }
                                else if (info instanceof CellInfoWcdma) {
                                    wcdmaSignalDetails = ((CellInfoWcdma) info).getCellSignalStrength();
                                    wcdmaCellDetails = ((CellInfoWcdma) info).getCellIdentity();
                                    if(wcdmaCellDetails.getMnc() == selectedMnc){
                                        if (wcdmaCellDetails.getMnc() == 11){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MCI");
                                        }else if(wcdmaCellDetails.getMnc() == 35){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MTN");
                                        }else if(wcdmaCellDetails.getMnc() == 12){telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "Hiweb");
                                        }else{telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "unknown"); }

                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                            String RscpStr = String.valueOf(wcdmaSignalDetails);
                                            String searchRscp  = "ss";
                                            if (RscpStr.indexOf(searchRscp.toLowerCase()) != -1 ) {
                                                Integer rsrqCharIndex = RscpStr.indexOf(searchRscp.toLowerCase())+3;
                                                String stringOfRscp = RscpStr.substring(rsrqCharIndex,rsrqCharIndex+4).trim();
                                                telephonyDataMap.put("sim" + SimNumberString + "SignalStrength", Integer.parseInt(stringOfRscp));
                                            }
                                            else{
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
                                        telephonyDataMap.put("sim" + SimNumberString + "Arfcn", wcdmaCellDetails.getUarfcn());
                                        telephonyDataMap.put("sim"+SimNumberString+"Tech" , "3G");
                                        telephonyDataMap.put("sim" + SimNumberString + "Quality", 33333);
                                        SimNumber = SimNumber+1 ;
                                    }

                                }
                                else if (info instanceof CellInfoLte) {

                                    lteSignalDetails = ((CellInfoLte) info).getCellSignalStrength();
                                    lteCellDetails = ((CellInfoLte) info).getCellIdentity();

                                    if (lteCellDetails.getMnc() == selectedMnc){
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
                                        SimNumber = SimNumber+1 ;
                                    }

                                }
                                else{
                                    telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , 10101);
                                    telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "technologyNotDetected");
                                    telephonyDataMap.put("sim"+SimNumberString+"Tech" , "technologyNotDetected");
                                }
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

                }
            };

            telephonyManager.requestCellInfoUpdate(context.getMainExecutor(),cellInfoCallback);
        }
        else {
            List<CellInfo> cellInfo = telephonyManager.getAllCellInfo();
            String AllDetailTxt = cellInfo.toString();
            telephonyDataMap.put("allDetail" , AllDetailTxt);
            try {
                for (CellInfo info : cellInfo) {
                    String SimNumberString =  String.valueOf(SimNumber);

                    if (info.isRegistered()){
                        if (info instanceof CellInfoGsm) {

                            gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                            gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();
                            if (gsmCellDetails.getMnc() == selectedMnc){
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
                                SimNumber = SimNumber+1 ;
                            }



                        }
                        else if (info instanceof CellInfoWcdma) {
                            wcdmaSignalDetails = ((CellInfoWcdma) info).getCellSignalStrength();
                            wcdmaCellDetails = ((CellInfoWcdma) info).getCellIdentity();
                            if(wcdmaCellDetails.getMnc() == selectedMnc){
                                if (wcdmaCellDetails.getMnc() == 11){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MCI");
                                }else if(wcdmaCellDetails.getMnc() == 35){ telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "MTN");
                                }else if(wcdmaCellDetails.getMnc() == 12){telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "Hiweb");
                                }else{telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "unknown"); }

                                telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getDbm());
                                telephonyDataMap.put("sim"+SimNumberString+"Asu" , wcdmaSignalDetails.getAsuLevel());
                                telephonyDataMap.put("sim"+SimNumberString+"Level" , wcdmaSignalDetails.getLevel());

                                telephonyDataMap.put("sim"+SimNumberString+"SiteId" , wcdmaCellDetails.getCid() % 65536);
                                telephonyDataMap.put("sim"+SimNumberString+"CellId" , wcdmaCellDetails.getCid());
                                telephonyDataMap.put("sim"+SimNumberString+"Mnc" , wcdmaCellDetails.getMnc());
                                telephonyDataMap.put("sim"+SimNumberString+"Lac" , wcdmaCellDetails.getLac());
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) { telephonyDataMap.put("sim" + SimNumberString + "Arfcn", wcdmaCellDetails.getUarfcn());
                                }else{ telephonyDataMap.put("sim" + SimNumberString + "Arfcn", ""); }

                                telephonyDataMap.put("sim"+SimNumberString+"Tech" , "3G");
                                telephonyDataMap.put("sim" + SimNumberString + "Quality", 33333);
                                SimNumber = SimNumber+1 ;
                            }

                        }
                        else if (info instanceof CellInfoLte) {
                            lteSignalDetails = ((CellInfoLte) info).getCellSignalStrength();
                            lteCellDetails = ((CellInfoLte) info).getCellIdentity();
                            if (lteCellDetails.getMnc() == selectedMnc){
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
                                SimNumber = SimNumber+1 ;
                            }

                        }
                        else{
                            telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , 10101);
                            telephonyDataMap.put("sim"+SimNumberString+"Oprator" , "technologyNotDetected");
                            telephonyDataMap.put("sim"+SimNumberString+"Tech" , "technologyNotDetected");
                        }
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