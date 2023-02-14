package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.dataModels.DbDataModel;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.dataModels.TicketsListModel;
import ir.gict.payeshapp.adapters.TicketsTotalRecyclerAdapter;

public class TicketsActivity extends AppCompatActivity {

    List<DbDataModel> items;
    DatabaseHelper dbHelper;
    SQLiteDatabase database ;
    TicketsTotalRecyclerAdapter ticketsRecyclerAdapter;
    RecyclerView rv_allTickets;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tickets);
        rv_allTickets= findViewById(R.id.rv_allTickets);
        dbHelper = new DatabaseHelper(this);
        database = dbHelper.getWritableDatabase();
        Cursor cursor = database.rawQuery("SELECT * FROM tbl_tickets" , null);
        if (cursor.getCount() == 0){
            Toast.makeText(this, "شما هیچ پیامی ارسال نکرده اید", Toast.LENGTH_SHORT).show();
        }else{
            JSONObject offlineJsonData = ConvertCursor2Json(cursor);
            VolleyForList(offlineJsonData) ;
        }
    }

    public void NewTicket(View view) {
        Intent intent = new Intent(TicketsActivity.this  , TicketComposeActivity.class);
        intent.putExtra("intentTicketId" , 0);
        startActivity(intent);

    }

    private JSONObject ConvertCursor2Json(Cursor cursor) {

        JSONObject offlineJsonData = new JSONObject();
        cursor.moveToFirst();
        Integer innerCounter = 0 ;
        while (cursor.isAfterLast() == false) {
            try {
                offlineJsonData.put(innerCounter.toString() ,cursor.getInt(cursor.getColumnIndex("ticketId")) ) ;
            } catch (JSONException e) {
                Toast.makeText(this, "error in conversion", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
            innerCounter = innerCounter + 1 ;
            cursor.moveToNext();
        }
        cursor.close();
        return offlineJsonData;
    }

    private void VolleyForList(JSONObject offlineJsonData){
        if (IsConnectedToInternet()) {
            RequestQueue requestQueue = Volley.newRequestQueue(this);
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    "http://gict.ir/api/all_tickets",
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
                            Toast.makeText(TicketsActivity.this, "مشکل در بازیابی اطلاعات سرور .", Toast.LENGTH_SHORT).show();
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
        ticketsRecyclerAdapter = new TicketsTotalRecyclerAdapter(this ,R.layout.ticket_single_item, items);
        rv_allTickets.setLayoutManager(new GridLayoutManager(this , 1));
        rv_allTickets.setAdapter(ticketsRecyclerAdapter);
    }

    public boolean IsConnectedToInternet() {

        ConnectivityManager cm = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) { return true;}
        else{return false; }
    }

    public void RefreshTickets(View view) {

    }

    public void TicketBack(View view) {
        finish() ;
    }
}