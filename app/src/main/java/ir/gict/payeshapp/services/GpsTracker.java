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
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import android.util.Log;
import android.webkit.WebView;

import ir.gict.payeshapp.trashes.TelephonyData;


public class GpsTracker extends Service implements LocationListener {


    private Context context;
    private LocationManager locationManager;

    private Location location;
    private double latitude = 0.0;
    private double longitude = 0.0;

    private boolean isGpsEnabled = false;
    private boolean isNetworkEnabled = false;
    private boolean canGetLocation = false;


//    public static final int TIME_BW_UPDATES = 1000 * 5; //  milliseconds
//    public static final int MIN_DISTANCE_FOR_UPDATE = 5;     // meter

    Integer TIME_BW_UPDATES ; //  milliseconds
    Integer MIN_DISTANCE_FOR_UPDATE ;     // meter

    TelephonyData telephonyData ;
    WebView map ;


    public GpsTracker(Context context , WebView map , Integer TIME_BW_UPDATES ,Integer MIN_DISTANCE_FOR_UPDATE) {
        this.context = context;
        this.map = map;
        this.TIME_BW_UPDATES = TIME_BW_UPDATES;
        this.MIN_DISTANCE_FOR_UPDATE = MIN_DISTANCE_FOR_UPDATE;
        getLocation();
    }

    public Location getLocation() throws SecurityException{
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        telephonyData = new TelephonyData(context);


        if (!isGpsEnabled && !isNetworkEnabled) {
            canGetLocation = false;
            // no provider enabled
        } else {
            canGetLocation = true;
            // first , get location using network provider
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
            if (map != null){
                map.evaluateJavascript("javascript:addCurrentMarker("+location.getLatitude()+","+location.getLongitude()+");", null);
            }

        } else {
            Log.i(GpsTracker.class.getSimpleName(), "location = null");
        }
    }

    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {

    }

    @Override
    public void onProviderEnabled(String provider) {
        Log.i(GpsTracker.class.getSimpleName(), "provider enabled : " + provider);
    }

    @Override
    public void onProviderDisabled(String provider) {
        Log.i(GpsTracker.class.getSimpleName(), "provider disabled : " + provider);

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
