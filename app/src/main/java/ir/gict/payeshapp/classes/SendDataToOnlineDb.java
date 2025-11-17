package ir.gict.payeshapp.classes;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.activities.DriveActivity;
import ir.gict.payeshapp.trashes.DriveTestActivity;
import ir.gict.payeshapp.activities.OfflineDataActivity;
import ir.gict.payeshapp.helper.DatabaseHelper;
import pl.droidsonroids.gif.GifImageView;

public class SendDataToOnlineDb {

    private Context context;
    DatabaseHelper dbHelper;
    SQLiteDatabase database ;
    Integer UniqueId;
    GifImageView iv_uploading_anim;
    String address , listType, api_token , villageCode , province , provinceID;

    public SendDataToOnlineDb(Context context , Integer UniqueId ,String address, String listType , GifImageView iv_uploading_anim , String villageCode , String province) {
        this.context = context;
        this.iv_uploading_anim = iv_uploading_anim;
        this.UniqueId = UniqueId;
        dbHelper = new DatabaseHelper( context);
        this.villageCode = villageCode ;
        this.address = address ;
        this.listType = listType ;
        this.province = province ;
    }

    public void FetchMapData(){
        if(!isConnected()){
            Toast.makeText(context, "ارتباط با اینترنت برقرار نیست. اطلاعات در آرشیو ذخیره میباشد", Toast.LENGTH_SHORT).show();
        }else {
            iv_uploading_anim.setVisibility(View.VISIBLE);
            database = dbHelper.getReadableDatabase();
            Cursor dbCursor ;
            if (listType.equals("drive")){
                dbCursor = database.rawQuery("SELECT * FROM drivetest_nodes WHERE isStoreOnline= ? and routId = ? ", new String[]{"0", String.valueOf(UniqueId)});
            }else if (listType.equals("point")){
                dbCursor = database.rawQuery("SELECT * FROM drivetest_nodes WHERE isStoreOnline= ? and id = ? ", new String[]{"0",String.valueOf(UniqueId)});
            }else { // for speed test
                dbCursor = database.rawQuery("SELECT * FROM tbl_speedtest WHERE isStoreOnline= ? and id = ? ", new String[]{"0",String.valueOf(UniqueId)});
            }
            if (listType.equals("speed")){
                dbHelper.setVillageCode(UniqueId , villageCode) ;
            }
            if (address.equals("") || address == null){
                FindTextAddressAndGoOn(dbCursor);
            }else {
                SendDataToServer(dbCursor);
            }

        }
    }

    private void SendDataToServer(Cursor dbCursor){
        String postUrl ;
        JSONObject jsonData ;

        if (listType.equals("drive")){
            postUrl = "http://gict.ir/api/drivefeedback";
            jsonData = ConvertCursor2Json(dbCursor);
        }else if (listType.equals("point")){
            postUrl = "http://gict.ir/api/feedback";
            try {
                jsonData = (JSONObject) ConvertCursor2Json(dbCursor).get("0");
            } catch (JSONException e) {
                jsonData=null;
                e.printStackTrace();
            }
        }else {
            postUrl = "http://gict.ir/api/speedtest";
            try {
                jsonData = (JSONObject) ConvertCursor2Json(dbCursor).get("0");
            } catch (JSONException e) {
                jsonData=null;
                e.printStackTrace();
            }
        }

        RequestQueue requestQueue = Volley.newRequestQueue(context);
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                postUrl,
                jsonData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Toast.makeText(context,"اطلاعات شما با موفقیت در سرور ذخیره شد" , Toast.LENGTH_LONG).show();
                        iv_uploading_anim.setVisibility(View.INVISIBLE);
                        dbHelper.ChangeOnlineStatus2(UniqueId , listType , address); // change store status of all point in offline db

                        Intent intent = new Intent(context , OfflineDataActivity.class);
                        intent.putExtra("testType" , listType);
                        context.startActivity(intent);
                        ((Activity)context).finish();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(context, "خطا در ارسال اطلاعات", Toast.LENGTH_LONG).show();
                        iv_uploading_anim.setVisibility(View.INVISIBLE);
                        Log.d("خطا در ارسال اطلاعات: ", error.toString());
                    }
                }
        );

        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                0,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        );

        requestQueue.add(jsonObjectRequest);

        dbCursor.close();
    }

    public void FindTextAddressAndGoOn(Cursor dbCursor){
        dbCursor.moveToFirst();

        @SuppressLint("Range") String latitude = String.valueOf(dbCursor.getString(dbCursor.getColumnIndex("latitude")));
        @SuppressLint("Range") String longitude = String.valueOf(dbCursor.getString(dbCursor.getColumnIndex("longitude")));
        String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat="+latitude+"&lon="+longitude+"&zoom=18&addressdetails=1";
        RequestQueue queue = Volley.newRequestQueue(context);

        JsonObjectRequest requestTextAddress = new JsonObjectRequest(Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String village = "";
                            String residential = "";

                            JSONObject addressObj =  response.getJSONObject("address") ;
                            if (addressObj.has("village")) {village = "-" +addressObj.optString("village");}
                            if (addressObj.has("residential")) {residential = "-" +addressObj.optString("residential");}
                            address = addressObj.getString("state") + "-" +addressObj.getString("county") + village + residential ;
                            SendDataToServer(dbCursor);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            address = "نامعتبر";
                            SendDataToServer(dbCursor);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        address = "نامشخص";
                        SendDataToServer(dbCursor);
                    }
                });
        queue.add(requestTextAddress);
    }

    private JSONObject ConvertCursor2Json(Cursor cursor) {
        SetLocalUserData();
        String appVersion = BuildConfig.VERSION_NAME +"("+ String.valueOf(BuildConfig.VERSION_CODE)+")" ;

        JSONObject resultSet = new JSONObject();
        cursor.moveToFirst();

        while (cursor.isAfterLast() == false) {

            JSONObject rowObject = new JSONObject();
            String allDetailDetector ;
            if (cursor.getPosition() == 0){
                allDetailDetector = "" ;
                try {
                    Log.d("آدرس $#$#$#$#$$#: ", address);

                    rowObject.put("api_token", api_token);
                    rowObject.put("address", address);
                    rowObject.put("appVersion", appVersion);
                    rowObject.put("villageCode", villageCode);
                    rowObject.put("province", ProvinceTableNameDetector());
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(context, "unable to find address", Toast.LENGTH_SHORT).show();
                }
            }else{
                allDetailDetector = "allDetail";
                try {
                    rowObject.put("api_token", "");
                    rowObject.put("allDetail", "");
                    rowObject.put("address", "");
                    rowObject.put("appVersion", "");
                    rowObject.put("villageCode", "");
                    rowObject.put("province", "");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            for (int i = 0; i < cursor.getColumnCount(); i++) {

                if (cursor.getColumnName(i) != null && !cursor.getColumnName(i).equals(allDetailDetector)) {
                    try {
                        rowObject.put(cursor.getColumnName(i), cursor.getString(i));
                    } catch (Exception e) {
                        Log.d("cur2Json: ", e.getMessage());
                    }
                }
            }
            try {
                Log.d("$#$#$#$#$$#: cursor.getPosition():  ", String.valueOf(cursor.getPosition()));
                resultSet.put(String.valueOf(cursor.getPosition()) ,rowObject ) ;
            } catch (JSONException e) {
                e.printStackTrace();
            }
            cursor.moveToNext();
        }
        cursor.close();
        Log.d("$#$#$#$#$$#: resultSet:  ", String.valueOf(resultSet));
        return resultSet;
    }

    @SuppressLint("Range")
    public void SetLocalUserData(){
        Cursor cursor = dbHelper.GetUserData() ;

        if (cursor.getCount() > 0 ){
            cursor.moveToFirst() ;
            api_token = cursor.getString(cursor.getColumnIndex("api_token"));
        }else {
            api_token = "NOT_AUTH_USER";
        }
        cursor.close();
    }

    public boolean isConnected() {
        boolean connected = false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getApplicationContext().getSystemService(DriveActivity.CONNECTIVITY_SERVICE);
            NetworkInfo nInfo = cm.getActiveNetworkInfo();
            connected = nInfo != null && nInfo.isAvailable() && nInfo.isConnected();
            return connected;
        } catch (Exception e) {
            Log.e("Connectivity Exception", e.getMessage());
        }
        return connected;
    }

    private String ProvinceTableNameDetector(){
        if (province.equals("گلستان")){ provinceID = "golestan" ; }
        else if (province.equals("مرکزی")) { provinceID = "markazi" ; }
        else if (province.equals("گیلان")) { provinceID = "gilan" ; }
        else if (province.equals("مازندران")) { provinceID = "mazandaran" ; }
        else if (province.equals("آذربایجان شرقی")) { provinceID = "tabriz" ; }
        else if (province.equals("آذربایجان غربی")) { provinceID = "wa" ; }
        else if (province.equals("کرمانشاه")) { provinceID = "kermanshah" ; }
        else if (province.equals("خوزستان")) { provinceID = "khozestan" ; }
        else if (province.equals("فارس")) { provinceID = "fars" ; }
        else if (province.equals("کرمان")) { provinceID = "kerman" ; }
        else if (province.equals("خراسان رضوی")) { provinceID = "razavi" ; }
        else if (province.equals("اصفهان")) { provinceID = "esfahan" ; }
        else if (province.equals("سیستان و بلوچستان")) { provinceID = "sb" ; }
        else if (province.equals("همدان")) { provinceID = "hamedan" ; }
        else if (province.equals("چهارمحال و بختیاری")) { provinceID = "chb" ; }
        else if (province.equals("لرستان")) { provinceID = "lorestan" ; }
        else if (province.equals("ایلام")) { provinceID = "ilam" ; }
        else if (province.equals("کهگیلویه و بویراحمد")) { provinceID = "kb" ; }
        else if (province.equals("بوشهر")) { provinceID = "boushehr" ; }
        else if (province.equals("زنجان")) { provinceID = "zanjan" ; }
        else if (province.equals("سمنان")) { provinceID = "semnan" ; }
        else if (province.equals("یزد")) { provinceID = "yazd" ; }
        else if (province.equals("هرمزگان")) { provinceID = "hormozgan" ; }
        else if (province.equals("تهران")) { provinceID = "tehran" ; }
        else if (province.equals("اردبیل")) { provinceID = "ardebil" ; }
        else if (province.equals("قم")) { provinceID = "qom" ; }
        else if (province.equals("قزوین")) { provinceID = "qazvin" ; }
        else if (province.equals("خراسان شمالی")) { provinceID = "nkh" ; }
        else if (province.equals("خراسان جنوبی")) { provinceID = "skh" ; }
        else if (province.equals("البرز")) { provinceID = "alborz" ; }
        else if (province.equals("کردستان")) { provinceID = "kordestan" ; }
        else{provinceID = "PROVINCE_NOT_SELECTED" ;}

        return provinceID ;



    }

}
