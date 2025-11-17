package ir.gict.payeshapp.classes;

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

public class TelephonyClass {
    private Context context;
    private TelephonyManager telephonyManager;
    SubscriptionManager subscriptionManager;
    CellIdentityGsm gsmCellDetails;
    CellIdentityWcdma wcdmaCellDetails;
    CellIdentityLte lteCellDetails;
    CellSignalStrengthGsm gsmSignalDetails;
    CellSignalStrengthWcdma wcdmaSignalDetails;
    CellSignalStrengthLte lteSignalDetails;
    Integer eNB;
    List<CellInfo> cellInfo;
    Integer SimNumber; // for android less than 10
    Map telephonyDataMap  ; // for android less than 10

    Map outMap = new HashMap();
    Map outMap2 = new HashMap();
    Map slotsMap = new HashMap();
    TelephonyManager.CellInfoCallback cellInfoCallback;

    public TelephonyClass(@Nullable Context context) {
        this.context = context;
    }


    @SuppressLint("MissingPermission")
    public Map CallbackSim1(Integer sampleCounter ) {

        String SimNum = "1";
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ) {
            cellInfoCallback = new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> cellInfo) {
                    Integer numberOfRegistered = 0;
                    try {
                        if(sampleCounter <=1){
                            outMap.put("allDetail", cellInfo.toString());
                        }else {
                            outMap.put("allDetail" , "");
                        }
                        for (CellInfo info : cellInfo) {

                            if (info.isRegistered()) {
                                numberOfRegistered = numberOfRegistered + 1;
                                if (info instanceof CellInfoGsm) {
                                    gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                                    gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();

                                    if (gsmCellDetails.getMnc() == 11) {
                                        outMap.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (gsmCellDetails.getMnc() == 35) {
                                        outMap.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (gsmCellDetails.getMnc() == 12) {
                                        outMap.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (gsmCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (gsmCellDetails.getMnc() == 8) {
                                        outMap.put("sim" + SimNum + "Oprator", "shatel");
                                    } else {
                                        outMap.put("sim" + SimNum + "Oprator", "unknown");
                                    }

                                    outMap.put("sim" + SimNum + "SignalStrength", gsmSignalDetails.getDbm());
                                    outMap.put("sim" + SimNum + "Asu", gsmSignalDetails.getAsuLevel());
                                    outMap.put("sim" + SimNum + "Level", gsmSignalDetails.getLevel());

                                    outMap.put("sim" + SimNum + "SiteId", gsmCellDetails.getCid());
                                    outMap.put("sim" + SimNum + "CellId", gsmCellDetails.getCid());
                                    outMap.put("sim" + SimNum + "Mnc", gsmCellDetails.getMnc());
                                    outMap.put("sim" + SimNum + "Lac", gsmCellDetails.getLac());

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        outMap.put("sim" + SimNum + "Arfcn", gsmCellDetails.getArfcn());
                                    } else {
                                        outMap.put("sim" + SimNum + "Arfcn", "");
                                    }

                                    outMap.put("sim" + SimNum + "Tech", "2G");
                                    outMap.put("sim" + SimNum + "Quality", 22222);


                                } else if (info instanceof CellInfoWcdma) {
                                    wcdmaSignalDetails = ((CellInfoWcdma) info).getCellSignalStrength();
                                    wcdmaCellDetails = ((CellInfoWcdma) info).getCellIdentity();

                                    if (wcdmaCellDetails.getMnc() == 11) {
                                        outMap.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (wcdmaCellDetails.getMnc() == 35) {
                                        outMap.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (wcdmaCellDetails.getMnc() == 12) {
                                        outMap.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (wcdmaCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (wcdmaCellDetails.getMnc() == 8) {
                                        outMap.put("sim" + SimNum + "Oprator", "shatel");
                                    } else {
                                        outMap.put("sim" + SimNum + "Oprator", "unknown");
                                    }

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                                outMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getEcNo());
                                        String RscpStr = String.valueOf(wcdmaSignalDetails);
                                        String searchRscp = "ss";
                                        if (RscpStr.indexOf(searchRscp.toLowerCase()) != -1) {
                                            Integer rsrqCharIndex = RscpStr.indexOf(searchRscp.toLowerCase()) + 3;
                                            String stringOfRscp = RscpStr.substring(rsrqCharIndex, rsrqCharIndex + 4).trim();
                                            outMap.put("sim" + SimNum + "SignalStrength", Integer.parseInt(stringOfRscp));
                                        } else {
                                            outMap.put("sim" + SimNum + "SignalStrength", wcdmaSignalDetails.getDbm());
                                        }
                                    } else {
                                        outMap.put("sim" + SimNum + "SignalStrength", wcdmaSignalDetails.getDbm());
                                    }
                                    outMap.put("sim" + SimNum + "Asu", wcdmaSignalDetails.getAsuLevel());
                                    outMap.put("sim" + SimNum + "Level", wcdmaSignalDetails.getLevel());

                                    outMap.put("sim" + SimNum + "SiteId", wcdmaCellDetails.getCid() % 65536);
                                    outMap.put("sim" + SimNum + "CellId", wcdmaCellDetails.getCid());
                                    outMap.put("sim" + SimNum + "Mnc", wcdmaCellDetails.getMnc());
                                    outMap.put("sim" + SimNum + "Lac", wcdmaCellDetails.getLac());
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        outMap.put("sim" + SimNum + "Arfcn", wcdmaCellDetails.getUarfcn());
                                    } else {
                                        outMap.put("sim" + SimNum + "Arfcn", "");
                                    }

                                    outMap.put("sim" + SimNum + "Tech", "3G");
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        outMap.put("sim" + SimNum + "Quality", wcdmaSignalDetails.getEcNo());
                                    } else {
                                        outMap.put("sim" + SimNum + "Quality", 0);
                                    }


                                } else if (info instanceof CellInfoLte) {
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


                                    if (lteCellDetails.getMnc() == 11) {
                                        outMap.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (lteCellDetails.getMnc() == 35) {
                                        outMap.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (lteCellDetails.getMnc() == 12) {
                                        outMap.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (lteCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (lteCellDetails.getMnc() == 8) {
                                        outMap.put("sim" + SimNum + "Oprator", "shatel");

                                    } else {
                                        outMap.put("sim" + SimNum + "Oprator", "unknownOprator");
                                    }

                                    String cellidHex = DecToHex(lteCellDetails.getCi());
                                    String eNBHex = cellidHex.substring(0, cellidHex.length() - 2);
                                    eNB = HexToDec(eNBHex);

                                    outMap.put("sim" + SimNum + "SignalStrength", lteSignalDetails.getDbm());
                                    outMap.put("sim" + SimNum + "Asu", lteSignalDetails.getAsuLevel());
                                    outMap.put("sim" + SimNum + "Level", lteSignalDetails.getLevel());

                                    outMap.put("sim" + SimNum + "SiteId", eNB);
                                    outMap.put("sim" + SimNum + "CellId", lteCellDetails.getCi());
                                    outMap.put("sim" + SimNum + "Mnc", lteCellDetails.getMnc());
                                    outMap.put("sim" + SimNum + "Lac", lteCellDetails.getTac());
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        outMap.put("sim" + SimNum + "Arfcn", lteCellDetails.getEarfcn());
                                    } else {
                                        outMap.put("sim" + SimNum + "Arfcn", "");
                                    }
                                    outMap.put("sim" + SimNum + "Tech", "4G");

                                    //Calculate Quality for 4G
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        outMap.put("sim" + SimNum + "Quality", lteSignalDetails.getRsrq());
                                    } else {
                                        String lteSignalStr = String.valueOf(lteSignalDetails);
                                        String searchQuality = "rsrq";
                                        if (lteSignalStr.indexOf(searchQuality.toLowerCase()) != -1) {
                                            Integer rsrqCharIndex = lteSignalStr.indexOf(searchQuality.toLowerCase()) + 5;
                                            String stringOfQuality = lteSignalStr.substring(rsrqCharIndex, rsrqCharIndex + 3).trim();
                                            outMap.put("sim" + SimNum + "Quality", Integer.parseInt(stringOfQuality));
                                        } else {
                                            outMap.put("sim" + SimNum + "Quality", 44444);
                                        }
                                    }
                                } else {
                                    outMap.put("sim" + SimNum + "SignalStrength", 10101);
                                    outMap.put("sim" + SimNum + "Oprator", "technologyNotDetected");
                                    outMap.put("sim" + SimNum + "Tech", "technologyNotDetected");
                                }
                                break;
                            } // end of isRegistered
                        } // end of for
                        if (numberOfRegistered == 0) {
                            outMap.put("sim" + SimNum + "SignalStrength", 0);
                            outMap.put("sim" + SimNum + "Asu", 0);
                            outMap.put("sim" + SimNum + "Level", 0);
                            outMap.put("sim" + SimNum + "SiteId", 0);
                            outMap.put("sim" + SimNum + "CellId", 0);
                            outMap.put("sim" + SimNum + "Mnc", 0);
                            outMap.put("sim" + SimNum + "Lac", 0);
                            outMap.put("sim" + SimNum + "Quality", 0);
                            outMap.put("sim" + SimNum + "Arfcn", 0);
                            outMap.put("sim" + SimNum + "Tech", "unknown");
                            outMap.put("sim" + SimNum + "Oprator", "unknown");
                        }

                    } catch (Exception e) {
                        Log.d("####### this error1: ", e.toString());
                        Toast.makeText(context, "خطایی در دریافت اطلاعات سیم کارت پیش آمده است", Toast.LENGTH_SHORT).show();
                    }
                }
            };
            telephonyManager.createForSubscriptionId(findSubscriptionId(0)).requestCellInfoUpdate(context.getMainExecutor(), cellInfoCallback);
        } else { // Init request or Less than Android 10
//            outMap2 = initOrLessThanAndroid10(sampleCounter);
        }
//        Log.d("###### outMap: " , outMap.toString());
        return outMap;
    }
    @SuppressLint("MissingPermission")
    public Map CallbackSim2( Integer sampleCounter) {
        String SimNum = "2";
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cellInfoCallback = new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> cellInfo) {

                    Integer numberOfRegistered = 0;
                    try {

                        outMap2.put("allDetail", cellInfo.toString());
                        for (CellInfo info : cellInfo) {
                            if (info.isRegistered()) {
                                numberOfRegistered = numberOfRegistered + 1;
                                if (info instanceof CellInfoGsm){
                                    gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                                    gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();

                                    if (gsmCellDetails.getMnc() == 11) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (gsmCellDetails.getMnc() == 35) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (gsmCellDetails.getMnc() == 12) {
                                        outMap2.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (gsmCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (gsmCellDetails.getMnc() == 8) {
                                        outMap.put("sim" + SimNum + "Oprator", "shatel");
                                    } else {
                                        outMap2.put("sim" + SimNum + "Oprator", "unknown");
                                    }

                                    outMap2.put("sim" + SimNum + "SignalStrength", gsmSignalDetails.getDbm());
                                    outMap2.put("sim" + SimNum + "Asu", gsmSignalDetails.getAsuLevel());
                                    outMap2.put("sim" + SimNum + "Level", gsmSignalDetails.getLevel());

                                    outMap2.put("sim" + SimNum + "SiteId", gsmCellDetails.getCid());
                                    outMap2.put("sim" + SimNum + "CellId", gsmCellDetails.getCid());
                                    outMap2.put("sim" + SimNum + "Mnc", gsmCellDetails.getMnc());
                                    outMap2.put("sim" + SimNum + "Lac", gsmCellDetails.getLac());

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        outMap2.put("sim" + SimNum + "Arfcn", gsmCellDetails.getArfcn());
                                    } else {
                                        outMap2.put("sim" + SimNum + "Arfcn", "");
                                    }

                                    outMap2.put("sim" + SimNum + "Tech", "2G");
                                    outMap2.put("sim" + SimNum + "Quality", 22222);


                                }
                                else if (info instanceof CellInfoWcdma) {
                                    wcdmaSignalDetails = ((CellInfoWcdma) info).getCellSignalStrength();
                                    wcdmaCellDetails = ((CellInfoWcdma) info).getCellIdentity();

                                    if (wcdmaCellDetails.getMnc() == 11) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (wcdmaCellDetails.getMnc() == 35) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (wcdmaCellDetails.getMnc() == 12) {
                                        outMap2.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (wcdmaCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (wcdmaCellDetails.getMnc() == 8) {
                                        outMap.put("sim" + SimNum + "Oprator", "shatel");
                                    } else {
                                        outMap2.put("sim" + SimNum + "Oprator", "unknown");
                                    }

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                                outMap2.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getEcNo());
                                        String RscpStr = String.valueOf(wcdmaSignalDetails);
                                        String searchRscp = "ss";
                                        if (RscpStr.indexOf(searchRscp.toLowerCase()) != -1) {
                                            Integer rsrqCharIndex = RscpStr.indexOf(searchRscp.toLowerCase()) + 3;
                                            String stringOfRscp = RscpStr.substring(rsrqCharIndex, rsrqCharIndex + 4).trim();
                                            outMap2.put("sim" + SimNum + "SignalStrength", Integer.parseInt(stringOfRscp));
                                        } else {
                                            outMap2.put("sim" + SimNum + "SignalStrength", wcdmaSignalDetails.getDbm());
                                        }
                                    } else {
                                        outMap2.put("sim" + SimNum + "SignalStrength", wcdmaSignalDetails.getDbm());
                                    }
                                    outMap2.put("sim" + SimNum + "Asu", wcdmaSignalDetails.getAsuLevel());
                                    outMap2.put("sim" + SimNum + "Level", wcdmaSignalDetails.getLevel());

                                    outMap2.put("sim" + SimNum + "SiteId", wcdmaCellDetails.getCid() % 65536);
                                    outMap2.put("sim" + SimNum + "CellId", wcdmaCellDetails.getCid());
                                    outMap2.put("sim" + SimNum + "Mnc", wcdmaCellDetails.getMnc());
                                    outMap2.put("sim" + SimNum + "Lac", wcdmaCellDetails.getLac());
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        outMap2.put("sim" + SimNum + "Arfcn", wcdmaCellDetails.getUarfcn());
                                    } else {
                                        outMap2.put("sim" + SimNum + "Arfcn", "");
                                    }

                                    outMap2.put("sim" + SimNum + "Tech", "3G");
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        outMap2.put("sim" + SimNum + "Quality", wcdmaSignalDetails.getEcNo());
                                    } else {
                                        outMap2.put("sim" + SimNum + "Quality", 0);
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


                                    if (lteCellDetails.getMnc() == 11) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (lteCellDetails.getMnc() == 35) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (lteCellDetails.getMnc() == 12) {
                                        outMap2.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (lteCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (lteCellDetails.getMnc() == 8) {
                                        outMap.put("sim" + SimNum + "Oprator", "shatel");
                                    } else {
                                        outMap2.put("sim" + SimNum + "Oprator", "unknownOprator");
                                    }

                                    String cellidHex = DecToHex(lteCellDetails.getCi());
                                    String eNBHex = cellidHex.substring(0, cellidHex.length() - 2);
                                    eNB = HexToDec(eNBHex);

                                    outMap2.put("sim" + SimNum + "SignalStrength", lteSignalDetails.getDbm());
                                    outMap2.put("sim" + SimNum + "Asu", lteSignalDetails.getAsuLevel());
                                    outMap2.put("sim" + SimNum + "Level", lteSignalDetails.getLevel());

                                    outMap2.put("sim" + SimNum + "SiteId", eNB);
                                    outMap2.put("sim" + SimNum + "CellId", lteCellDetails.getCi());
                                    outMap2.put("sim" + SimNum + "Mnc", lteCellDetails.getMnc());
                                    outMap2.put("sim" + SimNum + "Lac", lteCellDetails.getTac());
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        outMap2.put("sim" + SimNum + "Arfcn", lteCellDetails.getEarfcn());
                                    } else {
                                        outMap2.put("sim" + SimNum + "Arfcn", "");
                                    }
                                    outMap2.put("sim" + SimNum + "Tech", "4G");

                                    //Calculate Quality for 4G
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        outMap2.put("sim" + SimNum + "Quality", lteSignalDetails.getRsrq());
                                    } else {
                                        String lteSignalStr = String.valueOf(lteSignalDetails);
                                        String searchQuality = "rsrq";
                                        if (lteSignalStr.indexOf(searchQuality.toLowerCase()) != -1) {
                                            Integer rsrqCharIndex = lteSignalStr.indexOf(searchQuality.toLowerCase()) + 5;
                                            String stringOfQuality = lteSignalStr.substring(rsrqCharIndex, rsrqCharIndex + 3).trim();
                                            outMap2.put("sim" + SimNum + "Quality", Integer.parseInt(stringOfQuality));
                                        } else {
                                            outMap2.put("sim" + SimNum + "Quality", 44444);
                                        }
                                    }
                                } else {
                                    outMap2.put("sim" + SimNum + "SignalStrength", 10101);
                                    outMap2.put("sim" + SimNum + "Oprator", "technologyNotDetected");
                                    outMap2.put("sim" + SimNum + "Tech", "technologyNotDetected");
                                }
                                break;
                            } // end of isRegistered
                        } // end of for
                        if (numberOfRegistered == 0) {
                            outMap2.put("sim" + SimNum + "SignalStrength", 0);
                            outMap2.put("sim" + SimNum + "Asu", 0);
                            outMap2.put("sim" + SimNum + "Level", 0);
                            outMap2.put("sim" + SimNum + "SiteId", 0);
                            outMap2.put("sim" + SimNum + "CellId", 0);
                            outMap2.put("sim" + SimNum + "Mnc", 0);
                            outMap2.put("sim" + SimNum + "Lac", 0);
                            outMap.put("sim" + SimNum + "Quality", 0);
                            outMap.put("sim" + SimNum + "Arfcn", 0);
                            outMap2.put("sim" + SimNum + "Tech", "unknown");
                            outMap2.put("sim" + SimNum + "Oprator", "unknown");
                        }

                    } catch (Exception e) {
                        Log.d("####### this error2: ", e.toString());
                        Toast.makeText(context, "خطایی در دریافت اطلاعات سیم کارت پیش آمده است", Toast.LENGTH_SHORT).show();
                    }
                }
            };
            telephonyManager.createForSubscriptionId(findSubscriptionId(1)).requestCellInfoUpdate(context.getMainExecutor(), cellInfoCallback);
        } else {
//            outMap2 = initOrLessThanAndroid10(sampleCounter);
        }
//        Log.d("###### outMap2: " , outMap2.toString());
        return outMap2;
    }

    public Map findSlotsData() {
        subscriptionManager = (SubscriptionManager) context.getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        Integer numOfActiveSimCard = subscriptionManager.getActiveSubscriptionInfoCount();
        Integer subId1 = null;
        Integer subId2 = null;
        slotsMap.put("numOfActiveSimCard" ,numOfActiveSimCard );
        switch(numOfActiveSimCard) {
            case 0:
                slotsMap.put( "sim1DisplaySim", "Not Assign");
                slotsMap.put("sim1CarrierName", "Not Assign");
                slotsMap.put( "sim2DisplaySim", "Not Assign");
                slotsMap.put("sim2CarrierName", "Not Assign");
                slotsMap.put("sim1IsRoaming", "0");
                slotsMap.put("sim2IsRoaming", "0");
                break;
            case 2:
                slotsMap.put( "sim1DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getDisplayName());
                slotsMap.put("sim1CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getCarrierName());
                subId1 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getSubscriptionId();
                slotsMap.put("sim1IsRoaming", subscriptionManager.isNetworkRoaming(subId1));
                slotsMap.put( "sim2DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getDisplayName());
                slotsMap.put("sim2CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getCarrierName());
                subId2 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getSubscriptionId();
                slotsMap.put("sim2IsRoaming", subscriptionManager.isNetworkRoaming(subId2));
                break;
            case 1:
                if (subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0) != null){
                    slotsMap.put( "sim1DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getDisplayName());
                    slotsMap.put("sim1CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getCarrierName());
                    subId1 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(0).getSubscriptionId();
                    slotsMap.put("sim1IsRoaming", subscriptionManager.isNetworkRoaming(subId1));
                    slotsMap.put( "sim2DisplaySim", "Not Assign");
                    slotsMap.put("sim2CarrierName", "Not Assign");
                    slotsMap.put("sim2IsRoaming", "0");

                }else{
                    // slot 1 is empty and slot2 is Assigned
                    slotsMap.put( "sim2DisplaySim", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getDisplayName());
                    slotsMap.put("sim2CarrierName", subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getCarrierName());
                    subId2 = subscriptionManager.getActiveSubscriptionInfoForSimSlotIndex(1).getSubscriptionId();
                    slotsMap.put("sim2IsRoaming", subscriptionManager.isNetworkRoaming(subId2));
                    slotsMap.put( "sim1DisplaySim", "Not Assign");
                    slotsMap.put("sim1CarrierName", "Not Assign");
                    slotsMap.put("sim1IsRoaming", "0");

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
        return slotsMap ;
    }

    @SuppressLint("MissingPermission")
    private Map initOrLessThanAndroid1000(Integer simNum , Integer sampleCounter){
        String SimNum = simNum.toString();
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        Map outMap = new HashMap();
        Integer numberOfRegistered = 0 ;
        try {
            cellInfo = telephonyManager.getAllCellInfo();
            if(sampleCounter <=1 && simNum == 1){
                outMap.put("allDetail", cellInfo.toString());
            }else {
                outMap.put("allDetail" , "");
            }
            for (CellInfo info : cellInfo) {
                if (info.isRegistered()){
                    numberOfRegistered = numberOfRegistered+1;
                    if (info instanceof CellInfoGsm) {
                        gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                        gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();

                        if (gsmCellDetails.getMnc() == 11) {
                            outMap.put("sim"+SimNum+"Oprator", "MCI");
                        } else if (gsmCellDetails.getMnc() == 35) {
                            outMap.put("sim"+SimNum+"Oprator", "MTN");
                        } else if (gsmCellDetails.getMnc() == 12) {
                            outMap.put("sim"+SimNum+"Oprator", "Hiweb");
                        } else {
                            outMap.put("sim"+SimNum+"Oprator", "unknown");
                        }

                        outMap.put("sim"+SimNum+"SignalStrength", gsmSignalDetails.getDbm());
                        outMap.put("sim"+SimNum+"Asu", gsmSignalDetails.getAsuLevel());
                        outMap.put("sim"+SimNum+"Level", gsmSignalDetails.getLevel());

                        outMap.put("sim"+SimNum+"SiteId", gsmCellDetails.getCid());
                        outMap.put("sim"+SimNum+"CellId", gsmCellDetails.getCid());
                        outMap.put("sim"+SimNum+"Mnc", gsmCellDetails.getMnc());
                        outMap.put("sim"+SimNum+"Lac", gsmCellDetails.getLac());

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            outMap.put("sim"+SimNum+"Arfcn", gsmCellDetails.getArfcn());
                        }else{
                            outMap.put("sim"+SimNum+"Arfcn", "");
                        }

                        outMap.put("sim"+SimNum+"Tech" , "2G");
                        outMap.put("sim"+SimNum+"Quality", 22222);


                    }
                    else if (info instanceof CellInfoWcdma) {
                        wcdmaSignalDetails = ((CellInfoWcdma) info).getCellSignalStrength();
                        wcdmaCellDetails = ((CellInfoWcdma) info).getCellIdentity();

                        if (wcdmaCellDetails.getMnc() == 11){ outMap.put("sim"+SimNum+"Oprator" , "MCI");
                        }else if(wcdmaCellDetails.getMnc() == 35){ outMap.put("sim"+SimNum+"Oprator" , "MTN");
                        }else if(wcdmaCellDetails.getMnc() == 12){outMap.put("sim"+SimNum+"Oprator" , "Hiweb");
                        }else{outMap.put("sim"+SimNum+"Oprator" , "unknown"); }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                                outMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getEcNo());
                            String RscpStr = String.valueOf(wcdmaSignalDetails);
                            String searchRscp  = "ss";
                            if (RscpStr.indexOf(searchRscp.toLowerCase()) != -1 ) {
                                Integer rsrqCharIndex = RscpStr.indexOf(searchRscp.toLowerCase())+3;
                                String stringOfRscp = RscpStr.substring(rsrqCharIndex,rsrqCharIndex+4).trim();
                                outMap.put("sim"+SimNum+"SignalStrength", Integer.parseInt(stringOfRscp));
                            }else{
                                outMap.put("sim"+SimNum+"SignalStrength" , wcdmaSignalDetails.getDbm());
                            }
                        }else {
                            outMap.put("sim"+SimNum+"SignalStrength" , wcdmaSignalDetails.getDbm());
                        }
                        outMap.put("sim"+SimNum+"Asu" , wcdmaSignalDetails.getAsuLevel());
                        outMap.put("sim"+SimNum+"Level" , wcdmaSignalDetails.getLevel());

                        outMap.put("sim"+SimNum+"SiteId" , wcdmaCellDetails.getCid() % 65536);
                        outMap.put("sim"+SimNum+"CellId" , wcdmaCellDetails.getCid());
                        outMap.put("sim"+SimNum+"Mnc" , wcdmaCellDetails.getMnc());
                        outMap.put("sim"+SimNum+"Lac" , wcdmaCellDetails.getLac());
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) { outMap.put("sim"+SimNum+"Arfcn", wcdmaCellDetails.getUarfcn());
                        }else{ outMap.put("sim"+SimNum+"Arfcn", ""); }

                        outMap.put("sim"+SimNum+"Tech" , "3G");
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            outMap.put("sim"+SimNum+"Quality", wcdmaSignalDetails.getEcNo());
                        }else {
                            outMap.put("sim"+SimNum+"Quality", 0);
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


                        if (lteCellDetails.getMnc() == 11){ outMap.put("sim"+SimNum+"Oprator" , "MCI");
                        }else if(lteCellDetails.getMnc() == 35){ outMap.put("sim"+SimNum+"Oprator" , "MTN");
                        }else if(lteCellDetails.getMnc() == 12){outMap.put("sim"+SimNum+"Oprator" , "Hiweb");
                        }else{outMap.put("sim"+SimNum+"Oprator" , "unknownOprator"); }

                        String cellidHex = DecToHex(lteCellDetails.getCi());
                        String eNBHex = cellidHex.substring(0, cellidHex.length()-2);
                        eNB = HexToDec(eNBHex);

                        outMap.put("sim"+SimNum+"SignalStrength" , lteSignalDetails.getDbm());
                        outMap.put("sim"+SimNum+"Asu" , lteSignalDetails.getAsuLevel());
                        outMap.put("sim"+SimNum+"Level" , lteSignalDetails.getLevel());

                        outMap.put("sim"+SimNum+"SiteId" , eNB);
                        outMap.put("sim"+SimNum+"CellId" , lteCellDetails.getCi());
                        outMap.put("sim"+SimNum+"Mnc" , lteCellDetails.getMnc());
                        outMap.put("sim"+SimNum+"Lac" , lteCellDetails.getTac());
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            outMap.put("sim"+SimNum+"Arfcn", lteCellDetails.getEarfcn());
                        }else{
                            outMap.put("sim"+SimNum+"Arfcn", "");
                        }
                        outMap.put("sim"+SimNum+"Tech" , "4G");

                        //Calculate Quality for 4G
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
                            outMap.put("sim"+SimNum+"Quality", lteSignalDetails.getRsrq());
                        }else{
                            String lteSignalStr = String.valueOf(lteSignalDetails);
                            String searchQuality  = "rsrq";
                            if (lteSignalStr.indexOf(searchQuality.toLowerCase()) != -1 ) {
                                Integer rsrqCharIndex = lteSignalStr.indexOf(searchQuality.toLowerCase())+5;
                                String stringOfQuality = lteSignalStr.substring(rsrqCharIndex,rsrqCharIndex+3).trim();
                                outMap.put("sim"+SimNum+"Quality", Integer.parseInt(stringOfQuality));
                            }else{
                                outMap.put("sim"+SimNum+"Quality", 44444);
                            }
                        }
                    }
                    else{
                        outMap.put("sim"+SimNum+"SignalStrength" , 10101);
                        outMap.put("sim"+SimNum+"Oprator" , "technologyNotDetected");
                        outMap.put("sim"+SimNum+"Tech" , "technologyNotDetected");
                    }
                    break;
                } // end of isRegistered
            } // end of for
            if(numberOfRegistered == 0){
                outMap.put("sim"+SimNum+"SignalStrength" , 0);
                outMap.put("sim"+SimNum+"Asu" , 0);
                outMap.put("sim"+SimNum+"Level" , 0);
                outMap.put("sim"+SimNum+"SiteId" , 0);
                outMap.put("sim"+SimNum+"CellId" , 0);
                outMap.put("sim"+SimNum+"Mnc" , 0);
                outMap.put("sim"+SimNum+"Lac" , 0);
                outMap.put("sim" + SimNum + "Quality", 0);
                outMap.put("sim" + SimNum + "Arfcn", 0);
                outMap.put("sim"+SimNum+"Tech" , "unknown");
                outMap.put("sim"+SimNum+"Oprator" , "unknown");
            }
            Log.d("####### this okkkkkk" , cellInfo.toString());
        }catch (Exception e){
            Log.d("####### this error3: " , e.toString());
            Toast.makeText(context, "خطایی در دریافت اطلاعات سیم کارت پیش آمده است", Toast.LENGTH_SHORT).show();
        }
        return  outMap;
    }
    public Map initOrLessThanAndroid10(Integer sampleCounter) {
        SimNumber = 1;
        telephonyDataMap = new HashMap() ;

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return telephonyDataMap;
        }
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        subscriptionManager = (SubscriptionManager) context.getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE);

        cellInfo = telephonyManager.getAllCellInfo();
        if(sampleCounter <=1 ){
            outMap.put("allDetail", cellInfo.toString());
        }else {
            outMap.put("allDetail" , "");
        }

        try {

            for (CellInfo info : cellInfo) {
                String SimNumberString =  String.valueOf(SimNumber);

                if (info.isRegistered()){
                    telephonyDataMap.put("ts"+ SimNumberString, info.getTimeStamp());

                    if (info instanceof CellInfoGsm) {
                        gsmSignalDetails = ((CellInfoGsm) info).getCellSignalStrength();
                        gsmCellDetails = ((CellInfoGsm) info).getCellIdentity();

                        if (gsmCellDetails.getMnc() == 11) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MCI");
                        } else if (gsmCellDetails.getMnc() == 35) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MTN");
                        } else if (gsmCellDetails.getMnc() == 12) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "Hiweb");
                        } else if (gsmCellDetails.getMnc() == 20) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "rightel");
                        } else if (gsmCellDetails.getMnc() == 8) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "shatel");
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

                        if (wcdmaCellDetails.getMnc() == 11) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MCI");
                        } else if (wcdmaCellDetails.getMnc() == 35) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MTN");
                        } else if (wcdmaCellDetails.getMnc() == 12) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "Hiweb");
                        } else if (wcdmaCellDetails.getMnc() == 20) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "rightel");
                        } else if (wcdmaCellDetails.getMnc() == 8) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "shatel");
                        } else {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "unknown");
                        }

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
                            telephonyDataMap.put("sim" + SimNumberString + "Quality", 0);
                        }


                    }
                    else if (info instanceof CellInfoLte) {
                        lteSignalDetails = ((CellInfoLte) info).getCellSignalStrength();
                        lteCellDetails = ((CellInfoLte) info).getCellIdentity();

                        if (lteCellDetails.getMnc() == 11) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MCI");
                        } else if (lteCellDetails.getMnc() == 35) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "MTN");
                        } else if (lteCellDetails.getMnc() == 12) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "Hiweb");
                        } else if (lteCellDetails.getMnc() == 20) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "rightel");
                        } else if (lteCellDetails.getMnc() == 8) {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "shatel");

                        } else {
                            telephonyDataMap.put("sim" + SimNumberString + "Oprator", "unknownOprator");
                        }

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
            Log.d("####### this error4: " , e.toString());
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
            telephonyDataMap.put("sim1Arfcn" , 0);
            telephonyDataMap.put("sim2Arfcn" , 0);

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
            telephonyDataMap.put("sim2Arfcn" , 0);


        }

        return telephonyDataMap;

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
    // Decimal -> hexadecimal
    public String DecToHex(int dec){
        return String.format("%x", dec);
    }
    // hex -> decimal
    public int HexToDec(String hex){
        return Integer.parseInt(hex, 16);
    }

}