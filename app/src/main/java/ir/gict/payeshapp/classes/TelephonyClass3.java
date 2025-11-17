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

public class TelephonyClass3 {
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

    public TelephonyClass3(@Nullable Context context) {
        this.context = context;
    }


    @SuppressLint("MissingPermission")
    public Map CallbackSim3( Integer sampleCounter) {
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
                                if (info instanceof CellInfoGsm) {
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


                                } else if (info instanceof CellInfoWcdma) {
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
                                        outMap2.put("sim" + SimNum + "Oprator", "MCI");
                                    } else if (lteCellDetails.getMnc() == 35) {
                                        outMap2.put("sim" + SimNum + "Oprator", "MTN");
                                    } else if (lteCellDetails.getMnc() == 12) {
                                        outMap2.put("sim" + SimNum + "Oprator", "Hiweb");
                                    } else if (wcdmaCellDetails.getMnc() == 20) {
                                        outMap.put("sim" + SimNum + "Oprator", "rightel");
                                    } else if (wcdmaCellDetails.getMnc() == 8) {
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
                        Log.d("####### this error", e.toString());
                        Toast.makeText(context, "خطایی در دریافت اطلاعات سیم کارت پیش آمده است", Toast.LENGTH_SHORT).show();
                    }
                }
            };
            telephonyManager.createForSubscriptionId(2).requestCellInfoUpdate(context.getMainExecutor(), cellInfoCallback);
        } else {
//            outMap2 = initOrLessThanAndroid10(sampleCounter);
        }
//        Log.d("###### outMap2: " , outMap2.toString());
        return outMap2;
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