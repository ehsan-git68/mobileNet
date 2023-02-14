package ir.gict.payeshapp.services;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Service;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;
import android.webkit.WebView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.classes.TelephonyData4Single;
import pl.droidsonroids.gif.GifImageView;

public class GpsTrackerForDrivetest extends Service implements LocationListener {


    private Context context;
    private LocationManager locationManager;

    private Location location;
    private double latitude = 0.0;
    private double longitude = 0.0;

    private boolean isGpsEnabled = false;
    private boolean isNetworkEnabled = false;
    private boolean canGetLocation = false;


    public static final int TIME_BW_UPDATES = 1000 *2;
    public static final int MIN_DISTANCE_FOR_UPDATE = 2;
    private TelephonyData4Single telephonyData ;
    private DatabaseHelper databaseHelper;

    Map telephonyMapData;
    private String androidVersion ;
    private String phoneModel;
    private Integer routId ;
    private  TextView tv_sampleCounter;
    private  GifImageView gf_testStatus;
    private  TextView tv_testStatus;
    private Integer sampleCounter , selectedMNC ;
    private WebView map ;


    public GpsTrackerForDrivetest(Context context , String androidVersion , String phone_Model , Integer routID ,Integer selectedMNC , TextView tv_sampleCounter, TextView tv_testStatus , GifImageView gf_testStatus , WebView map) {
        this.context = context;
        this.androidVersion = androidVersion;
        this.phoneModel = phone_Model;
        this.routId = routID;
        this.tv_sampleCounter = tv_sampleCounter;
        this.gf_testStatus = gf_testStatus;
        this.tv_testStatus = tv_testStatus;
        this.sampleCounter = sampleCounter;
        this.selectedMNC = selectedMNC ;
        this.map = map ;

        getLocation(0);
    }

    public Location getLocation(Integer counter) throws SecurityException{
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        telephonyData = new TelephonyData4Single(context);
        databaseHelper = new DatabaseHelper(context);
        sampleCounter = counter;


        if (!isGpsEnabled && !isNetworkEnabled) {
            canGetLocation = false;
            // no provider enabled
        } else {
            canGetLocation = true;
            // first , get location using gps
            if(!hasPermissions()){
                location = null;
                return location;
            }

            if (isGpsEnabled ) {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        TIME_BW_UPDATES, MIN_DISTANCE_FOR_UPDATE, this);
                if (locationManager != null) {
                    location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                        gf_testStatus.setImageResource(R.drawable.car_driving);
                        tv_testStatus.setText("در حال تست...");
                    }
                }
            }
            if (isNetworkEnabled && location == null) {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        TIME_BW_UPDATES,
                        MIN_DISTANCE_FOR_UPDATE,
                        this);
                if (locationManager != null) {
                    location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();

                    }
                }
            }


        }

        return location;
    }

    public double getLatitude() {
        if (location != null) {
            latitude = location.getLatitude();
        }
        return latitude;
    }

    public double getLongitude() {
        if (location != null) {
            longitude = location.getLongitude();
        }
        return longitude;
    }

    public boolean canGetLocation() {
        return this.canGetLocation;
    }
    public boolean hasPermissions(){
        return (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED);
    }

    public void showGpsAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("GPS")
                .setMessage("GPS دستگاه شما روشن نیست . به تنظیمات می روید؟")
                .setPositiveButton("تنظیمات", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        Intent intent = new Intent();
                        intent.setAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        context.startActivity(intent);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        dialog.cancel();
                    }
                });
        builder.show();
    }

    public void stopUsingGps() throws SecurityException{
        if (locationManager != null && hasPermissions()) {
            locationManager.removeUpdates(this);
        }
    }

    @Override
    public void onLocationChanged(Location location) {

        if(location != null){
            if (routId != 11 ){
                gf_testStatus.setImageResource(R.drawable.car_driving);
                tv_testStatus.setText("در حال تست...");
                try {
                    sampleCounter = sampleCounter+1;
                    telephonyMapData = telephonyData.FindTelephonyData(selectedMNC ,  sampleCounter);
                    databaseHelper.InsertDrivetestToLocalDb(telephonyMapData, String.valueOf(location.getLatitude()) ,String.valueOf(location.getLongitude()),androidVersion,phoneModel,routId);
                    helloJs(telephonyMapData , String.valueOf(location.getLatitude()) , String.valueOf(location.getLongitude()) );
                    tv_sampleCounter.setText(String.valueOf(sampleCounter));
                }catch (Exception e ){
                    Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "MyError is : "+e.getMessage());
                }
            }else {
                gf_testStatus.setImageResource(R.drawable.findlocation);
                tv_testStatus.setText("یافتن موقعیت شما...");
            }
        } else {

        }
    }

    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {

    }

    @Override
    public void onProviderEnabled(String provider) {
        Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "provider enabled : " + provider);
    }

    @Override
    public void onProviderDisabled(String provider) {
        Log.i(GpsTrackerForDrivetest.class.getSimpleName(), "provider disabled : " + provider);

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void helloJs(Map telephonyMapData , String lat , String lng){
        Log.d("######map" , telephonyMapData.toString()) ;
        map.evaluateJavascript("javascript:AddSingleMarker("+MakeJsonForMap(telephonyMapData , lat ,lng)+",`level`);", null);
    }
    private JSONObject MakeJsonForMap(Map telephonyMapData , String lat , String lng){
        JSONObject finalJson  = new JSONObject();
        try {
            finalJson.put("latitude" , lat );
            finalJson.put("longitude" , lng );

            finalJson.put("sim1Oprator" , String.valueOf(telephonyMapData.get("sim1Oprator")) );
            finalJson.put("sim1SignalStrength" , (int)(telephonyMapData.get("sim1SignalStrength")) );
            finalJson.put("sim1Tech" , String.valueOf(telephonyMapData.get("sim1Tech")) );
            finalJson.put("sim1SiteId" , (int)(telephonyMapData.get("sim1SiteId")) );
            finalJson.put("sim1Quality" , (int)(telephonyMapData.get("sim1Quality")) );

            finalJson.put("sim2Oprator" , String.valueOf(0) );
            finalJson.put("sim2SignalStrength" , 0 );
            finalJson.put("sim2Tech" , String.valueOf(0) );
            finalJson.put("sim2SiteId" , 0 );
            finalJson.put("sim2Quality" , 0 );
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.d("######finalJson" , finalJson.toString()) ;

        return  finalJson ;
    }

}
