package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.adapters.TicketSingleRecyclerAdapter;
import ir.gict.payeshapp.dataModels.TicketsListModel;

public class TicketComposeActivity extends AppCompatActivity {
    String SendTicketUrl = "http://gict.ir/api/new_ticket" ;
    String singleTicketArchieUrl = "http://gict.ir/api/single_ticket_archive" ;
    Integer intentTicketId ,isNewTicket = 0 ,randomTicketId;

    EditText et_messageText ;
    DatabaseHelper dbHelper ;
    SQLiteDatabase database ;

    TicketSingleRecyclerAdapter singleTicketRecyclerAdapter ;
    RecyclerView rv_ticket ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compose_ticket);
        intentTicketId =  getIntent().getIntExtra("intentTicketId" , 0);

        et_messageText = findViewById(R.id.et_messageText);
        rv_ticket= findViewById(R.id.rv_ticket);

        if (intentTicketId == 0 ){
            isNewTicket = 1 ;
        }else {
            isNewTicket = 0 ;
            VolleyForList(intentTicketId);
        }
    }



    private void VolleyForList(Integer ticketId){
        if (IsConnectedToInternet()) {
            JSONObject offlineJsonData = new JSONObject();
            try {
                offlineJsonData.put("0" , ticketId) ;
            } catch (JSONException e) {
                e.printStackTrace();
            }
            RequestQueue requestQueue = Volley.newRequestQueue(this);
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    singleTicketArchieUrl,
                    offlineJsonData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                            Log.d("message: " , response.toString());
                            List<TicketsListModel> itemsList ;
                            itemsList = new ArrayList<>();

                            itemsList.clear();
                            for(int i=0 ; i <response.length() ; i++){
                                JSONObject innerJson = new JSONObject();
                                try {
                                    innerJson = (JSONObject) response.get(String.valueOf(i));
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                try {
                                    itemsList.add(new TicketsListModel(
                                            Integer.parseInt(String.valueOf(innerJson.get("ticketId"))),
                                            Integer.parseInt(String.valueOf(innerJson.get("relatedTicket"))),
                                            String.valueOf(innerJson.get("ticketTitle")),
                                            String.valueOf(innerJson.get("ticketText")),
                                            String.valueOf(innerJson.get("ticketSender")),
                                            String.valueOf(innerJson.get("ticketTimestamp"))
                                    ));
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            prepareList(itemsList);
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(TicketComposeActivity.this, "مشکل در بازیابی اطلاعات سرور .", Toast.LENGTH_SHORT).show();
                            Log.d("error: " , error.toString()) ;
                        }
                    }
            );
            requestQueue.add(jsonObjectRequest);
        }else {
            Toast.makeText(this, "اتصال به اینترنت را بررسی کنید", Toast.LENGTH_SHORT).show();
        }
    }

    private void prepareList(List<TicketsListModel> items ){
        singleTicketRecyclerAdapter = new TicketSingleRecyclerAdapter(this ,R.layout.ticket_single_archive, items);
        rv_ticket.setLayoutManager(new GridLayoutManager(this , 1));
        rv_ticket.setAdapter(singleTicketRecyclerAdapter);
    }




    public void SingleTicketBack(View view) {
        startActivity(new Intent(TicketComposeActivity.this , TicketsActivity.class));
        finish();
    }

    public void SendTicket(View view) {

        if (IsConnectedToInternet()) {
            RequestQueue requestQueue1 = Volley.newRequestQueue(this);
            randomTicketId = new Random().nextInt(999999999 - 1000 + 1) + 1000 ;
            JSONObject postData = new JSONObject();
            try {
                postData.put("ticketId", randomTicketId);
                postData.put("relatedTicket", intentTicketId );
                postData.put("ticketTitle", "عنوان" );
                postData.put("ticketText", et_messageText.getText() );
                postData.put("ticketSender", Build.MANUFACTURER + " - " + Build.MODEL );
                postData.put("ticketTimestamp", String.valueOf(System.currentTimeMillis() / 1000 ) );

            }catch (JSONException e){
                e.printStackTrace();
            }

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    SendTicketUrl,
                    postData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            if (isNewTicket == 1){
                                dbHelper = new DatabaseHelper(TicketComposeActivity.this);
                                database = dbHelper.getWritableDatabase();
                                ContentValues cv = new ContentValues();
                                cv.put("ticketId" , randomTicketId);
                                database.insert("tbl_tickets" ,null ,cv);
                                cv.clear();
                                if(database.isOpen()) database.close();
                                VolleyForList(randomTicketId);
                                isNewTicket = 0 ;
                                intentTicketId = randomTicketId ;
                            }else {
                                VolleyForList(intentTicketId);
                            }
                            et_messageText.setText("");


                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(TicketComposeActivity.this, "مشکل در ارسال به سرور .", Toast.LENGTH_SHORT).show();
                            Log.d("errrr: ", error.toString());
                        }
                    }
            );

            requestQueue1.add(jsonObjectRequest);


        }else {
            Toast.makeText(this, "اتصال به اینترنت را بررسی کنید", Toast.LENGTH_SHORT).show();
        }



    }

    public boolean IsConnectedToInternet() {

        ConnectivityManager cm = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) { return true;}
        else{return false; }
    }
}