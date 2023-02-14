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
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.TelephonyManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TelephonyDataRepeating {
    private Context context;
    public String Strength = "111";

    private TelephonyManager telephonyManager;

    Integer SimNumber;

    CellIdentityGsm gsmCellDetails;
    CellIdentityWcdma wcdmaCellDetails;
    CellIdentityLte lteCellDetails;
    CellSignalStrengthGsm gsmSignalDetails;
    CellSignalStrengthWcdma wcdmaSignalDetails;
    CellSignalStrengthLte lteSignalDetails;
    Integer eNB;
    List<CellInfo> cellInfo ;
    Map telephonyDataMap  = new HashMap();
    TelephonyManager.CellInfoCallback cellInfoCallback ;

    public TelephonyDataRepeating(@Nullable Context context) {
        this.context = context;
    }

    public Map FindTelephonyData() {
        SimNumber = 1;

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return telephonyDataMap;
        }
        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cellInfoCallback =  new TelephonyManager.CellInfoCallback() {
                @Override
                public void onCellInfo(@NonNull List<CellInfo> list) {
                    telephonyDataMap.put("allDetail" , list.toString());

                    try {
                        for (CellInfo info : list) {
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

                                    telephonyDataMap.put("sim" + SimNumberString + "Arfcn", gsmCellDetails.getArfcn());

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

                                    telephonyDataMap.put("sim"+SimNumberString+"SignalStrength" , wcdmaSignalDetails.getDbm());
                                    telephonyDataMap.put("sim"+SimNumberString+"Asu" , wcdmaSignalDetails.getAsuLevel());
                                    telephonyDataMap.put("sim"+SimNumberString+"Level" , wcdmaSignalDetails.getLevel());

                                    telephonyDataMap.put("sim"+SimNumberString+"SiteId" , wcdmaCellDetails.getCid() % 65536);
                                    telephonyDataMap.put("sim"+SimNumberString+"CellId" , wcdmaCellDetails.getCid());
                                    telephonyDataMap.put("sim"+SimNumberString+"Mnc" , wcdmaCellDetails.getMnc());
                                    telephonyDataMap.put("sim"+SimNumberString+"Lac" , wcdmaCellDetails.getLac());
                                    telephonyDataMap.put("sim" + SimNumberString + "Arfcn", wcdmaCellDetails.getUarfcn());


                                    telephonyDataMap.put("sim"+SimNumberString+"Tech" , "3G");
                                    telephonyDataMap.put("sim" + SimNumberString + "Quality", 33333);
                                }
                                else if (info instanceof CellInfoLte) {
                                    lteSignalDetails = ((CellInfoLte) info).getCellSignalStrength();
                                    lteCellDetails = ((CellInfoLte) info).getCellIdentity();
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
                                    telephonyDataMap.put("sim" + SimNumberString + "Arfcn", lteCellDetails.getEarfcn());

                                    telephonyDataMap.put("sim"+SimNumberString+"Tech" , "4G");

                                    //Calculate Quality for 4G
                                    telephonyDataMap.put("sim" + SimNumberString + "Quality", lteSignalDetails.getRsrq());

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
                }

            };
            telephonyManager.requestCellInfoUpdate(context.getMainExecutor(),cellInfoCallback);

        }
        else {
            cellInfo = telephonyManager.getAllCellInfo();

            telephonyDataMap.put("allDetail" , cellInfo.toString());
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
                        }
                        else if (info instanceof CellInfoLte) {
                            lteSignalDetails = ((CellInfoLte) info).getCellSignalStrength();
                            lteCellDetails = ((CellInfoLte) info).getCellIdentity();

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