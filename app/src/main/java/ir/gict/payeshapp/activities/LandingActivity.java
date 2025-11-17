package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;

import android.view.View;
import android.webkit.WebView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.classes.ExcelExporter;
import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.services.GpsTracker;
import ir.gict.payeshapp.R;


public class LandingActivity extends AppCompatActivity {
    TextView  tv_userText;
    int lastVersionCode ;
    String lastVersionApiUrl = "http://gict.ir/api/find_last_version";
    DatabaseHelper dbHelper ;
    Integer localLoginStatus ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (!hasPermissions()) {
            ActivityCompat.requestPermissions(
                    this, new String[]
                            {
                                    Manifest.permission.READ_PHONE_STATE,
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.INTERNET
                            }, PackageManager.PERMISSION_GRANTED
            );
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        tv_userText = findViewById(R.id.tv_userText);
        dbHelper = new DatabaseHelper(this);
        checkLocalUser() ;
        if(GetLastVersionFromLocalDb() < BuildConfig.VERSION_CODE){
            dbHelper.SetLastVersionToLocalDb();

            ShowNewVersionCommentsPopup();

        }

        GpsTracker gpstracker = new GpsTracker(this , null , 5000 , 5);
        if (!gpstracker.canGetLocation()) {
            gpstracker.showGpsAlertDialog();
        }
        if ( IsConnectedToInternet() ){
            VolleyPostObject();
        }
//        Toast.makeText(this, "IsAuthUser(): "+dbHelper.IsAuthUser(), Toast.LENGTH_SHORT).show();
    }

    public void openPointActivity(View view) {
        Intent intent = new Intent(LandingActivity.this, PointActivity.class);
        startActivity(intent);
    }

    public void openDriveTestActivity(View view) {
        Intent intent = new Intent(LandingActivity.this, DriveActivity.class);
        startActivity(intent);
    }

    public boolean hasPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
        ) {
            return false;
        } else {
            return true;
        }
    }

    public void OpenGictWebsite(View view) {
//        Uri uri = Uri.parse("http://gict.ir/payesh_app_results/"); // missing 'http://' will cause crashed
//        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
//        Intent intent = new Intent(LandingActivity.this , TestActivity.class) ;
//        startActivity(intent);
//        SQLiteDatabase database; // Assuming you have access to your SQLite database
//        database = dbHelper.getWritableDatabase(); // Example: DBHelper is your SQLiteOpenHelper subclass
//
//        ExcelExporter.exportToExcel(this, database, "drivetest_nodes" , null);


    }


    public void openArchiveActivity(View view) {
        Intent intent  = new Intent(LandingActivity.this , OfflineDataActivity.class) ;
        intent.putExtra("testType" , "drive") ;
        startActivity(intent);
    }
    public void openSpeedTestActivity(View view) {
        startActivity(new Intent(LandingActivity.this , SpeedTestActivity.class));
    }
    public void appSettings(View view) {
          startActivity(new Intent(LandingActivity.this , SettingsActivity.class));
//        Uri uri = Uri.parse("https://aparat.com/v/a7Yk9");
//        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
//        startActivity(intent);
    }
    public boolean IsConnectedToInternet() {
        //استفاده از کانکت منیجر برای مطمن شدن از دسترسی و عدم دسترسی به اینترنت
        ConnectivityManager cm = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) {
            return true;
        } else {
            return false;
        }
    }
    public void VolleyPostObject() {


        RequestQueue requestQueue = Volley.newRequestQueue(this);

        JSONObject postData = new JSONObject();
        try {
            postData.put("requestCode", "9REl@dhfj%S34");
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                lastVersionApiUrl,
                postData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {

                            if (response.get("code").toString().equals("1")){
                                lastVersionCode = Integer.parseInt(response.get("message").toString()) ;
                                if(BuildConfig.VERSION_CODE < lastVersionCode ){
                                    FetchLastVersion();
                                }

                            }else {
                                Toast.makeText(LandingActivity.this, "خطا در اعتبارسنجی", Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            Toast.makeText(LandingActivity.this, "خطا در ارتباط با سرور", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(LandingActivity.this, "مشکل در ارتباط با سرور، لطفا مجددا تلاش کنید", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(jsonObjectRequest);

    }
    public void FetchLastVersion(){
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(LandingActivity.this);
        alertDialog.setTitle("نصب آخرین نسخه");
        alertDialog.setMessage("نسخه جدیدی از برنامه وجود دارد . آیا این نسخه را دانلود میکنید؟");
        alertDialog.setCancelable(true);
        alertDialog.setPositiveButton(
            "بله",
            new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    Uri uri = Uri.parse("http://gict.ir/images/payeshApp_last_version.apk"); // missing 'http://' will cause crashed
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(intent);
                }
            }
        );

        alertDialog.setNegativeButton("خیر", new DialogInterface.OnClickListener() {public void onClick(DialogInterface dialog, int which) { dialog.cancel(); } });
        alertDialog.show();
    }
    @SuppressLint("Range")
    public void checkLocalUser(){
        Cursor cursor = dbHelper.GetUserData() ;
        if (cursor.getCount() > 0 ){
            localLoginStatus = 1 ;
            cursor.moveToFirst() ;
            tv_userText.setText(cursor.getString(cursor.getColumnIndex("name")));
        }else {
            localLoginStatus = 0 ;
            tv_userText.setText("ورود");
        }
        cursor.close();
    }
    public void ShowUserPage(View view) {
        Intent intent = new Intent(LandingActivity.this , UserPageActivity.class) ;
        intent.putExtra("localLoginStatus" , localLoginStatus) ;
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkLocalUser() ;
    }

    private Integer GetLastVersionFromLocalDb(){
        DatabaseHelper databaseHelper = new DatabaseHelper(this) ;
        return  databaseHelper.GetLastVersionFromLocalDb();
    }
    public void ShowNewVersionCommentsPopup() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.new_version_comments_popup);

        TextView tv_closeComments = dialog.findViewById(R.id.tv_closeComments);
        WebView wv_newVersionComments = dialog.findViewById(R.id.wv_newVersionComments);;
        wv_newVersionComments.loadUrl("http://gict.ir/new_version_comments");

        dialog.show();

        tv_closeComments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.cancel();
            }
        });
    }
}