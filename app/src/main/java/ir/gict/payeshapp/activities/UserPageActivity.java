package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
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

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import pl.droidsonroids.gif.GifImageView;

public class UserPageActivity extends AppCompatActivity implements View.OnClickListener {
    String localUsername ,localToken  ;
    String postUrlForLogin = "http://gict.ir/api/login_to_account" ;
    EditText et_profileName , et_profilePhone  ;
    EditText et_profilePostalCode , et_profileAddress  , et_profileInsta;
    EditText et_loginUsername , et_loginPassword ,et_profilePassword, et_profilePasswordRepeat ;
    TextView tv_profileProvince ,tv_profileUsername , tv_profileEmail , tv_logoutIcon;
    Integer localLoginStatus ;
    GifImageView gv_downloadingUserData;
    ConstraintLayout cl_login , cl_logout ;
    DatabaseHelper dbHelper ;
    String api_token ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_page);
        gv_downloadingUserData = findViewById(R.id.gv_downloadingUserData);

        cl_login = findViewById(R.id.cl_login);
        cl_logout = findViewById(R.id.cl_logout);
        et_loginPassword = findViewById(R.id.et_loginPassword);

        et_loginUsername = findViewById(R.id.et_loginUsername);
        tv_logoutIcon = findViewById(R.id.tv_logoutIcon);

        dbHelper = new DatabaseHelper(this);


        localLoginStatus = getIntent().getIntExtra("localLoginStatus" , 0) ;

        if(localLoginStatus == 1){
            cl_login.setVisibility(View.GONE);
            cl_logout.setVisibility(View.VISIBLE);

        }
    }

    public void VolleyForLogin(){
        gv_downloadingUserData.setVisibility(View.VISIBLE);
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        JSONObject postData = new JSONObject();
        try {
            postData.put("requestCode", 12348765);
            postData.put("username", et_loginUsername.getText().toString());
            postData.put("password", et_loginPassword.getText().toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                postUrlForLogin,
                postData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            if (response.get("username").equals("No_account1")){
                                Toast.makeText(UserPageActivity.this, "نام کاربری یا پسورد اشتباه است", Toast.LENGTH_SHORT).show();
                            }else {
                                dbHelper.SetUserData(
                                        response.get("name").toString() ,
                                        response.get("username").toString() ,
                                        response.get("api_token").toString()
                                );
                                Log.d("######response: " , response.toString());
                                finish();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        gv_downloadingUserData.setVisibility(View.INVISIBLE);


                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.d("MY_error: " , error.toString()) ;
                        gv_downloadingUserData.setVisibility(View.INVISIBLE);
                        Toast.makeText(UserPageActivity.this, "مشکل در اتصال به سرور", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    public void LoginAttempt(View view) {
        VolleyForLogin();
    }

    @Override
    public void onClick(View view) {

    }


    public void SignOutFromAccount(View view) {
        dbHelper.DeleteUserData();
        finish();
    }

    public void CloseUserActivity(View view) {
        finish();
    }
}