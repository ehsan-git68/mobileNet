package ir.gict.payeshapp.adapters;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.dataModels.DbDataModel;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.classes.SendDataToOnlineDb;
import ir.gict.payeshapp.dataModels.VillagesListModel;
import ir.gict.payeshapp.activities.SingleRoutActivity;
import pl.droidsonroids.gif.GifImageView;
import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;

public class RecyclerListAdapter extends RecyclerView.Adapter<RecyclerListAdapter.MyViewHolder> {

    Context context;
    List<DbDataModel> itemsList;
    int singleItemResourceId;
    DatabaseHelper dbHelper;
    SendDataToOnlineDb sendDataToOnlineDb;
    GifImageView iv_uploading_anim;
    TextView popupSendBtn , tv_addVillKeyTxt , tv_addVillTxt , tv_deleteVillIcon , tv_addProvinceTxt ;
    EditText ed_sendDrivetest , ed_searchVillage;
    String address,listType ;
    Integer UniqueId ;
    ConstraintLayout cl_addVillageDetails ;
    RecyclerView rv_searchVillage  ;
    VillageListRecyclerAdapter villageListRecyclerAdapter ;
    Dialog searchVillageDialog , provincesDialog ;
    Button bt_addProvinceSelector;
    ListView lv_provincesList;


    public RecyclerListAdapter(Context context, int singleItemResourceId, List<DbDataModel> itemsList , String listType ){
        if(itemsList == null){this.itemsList = new ArrayList<DbDataModel>();}else {this.itemsList = itemsList;}
        this.singleItemResourceId = singleItemResourceId;
        this.listType = listType;
        this.context = context;
    }

    @NonNull
    @Override
    public RecyclerListAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView =  LayoutInflater.from(context)
                .inflate(singleItemResourceId ,parent ,false);
        return new MyViewHolder(itemView);
    }
    @Override
    public int getItemViewType(int position)
    {
        return position;
    }
    @Override
    public void onBindViewHolder(@NonNull RecyclerListAdapter.MyViewHolder holder, int position) {
        holder.BindElement(itemsList.get(position) , position);
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        ConstraintLayout singleRoutPanel ;
        TextView deleteSingleRout , showSingleRout ,testDate,storeIcon,tv_commentsTxt;
        TextView tv_storeOnlineSingleRoutTxt , tv_deleteSingleRoutTxt , tv_commentsEditIcon ;



        MyViewHolder(View itemView) {
            super(itemView);
            testDate = itemView.findViewById(R.id.cl_text);
            tv_commentsTxt = itemView.findViewById(R.id.tv_commentsTxt);
            tv_commentsEditIcon = itemView.findViewById(R.id.tv_commentsEditIcon);
            singleRoutPanel = itemView.findViewById(R.id.singleRoutPanel);
            deleteSingleRout = itemView.findViewById(R.id.deleteSingleRout);
            showSingleRout = itemView.findViewById(R.id.sr_MapIcon);
            storeIcon = itemView.findViewById(R.id.storeOnlineSingleRout);
            tv_storeOnlineSingleRoutTxt = itemView.findViewById(R.id.tv_storeOnlineSingleRoutTxt);
            tv_deleteSingleRoutTxt = itemView.findViewById(R.id.tv_deleteSingleRoutTxt);

        }
        void BindElement(DbDataModel item , int position ){
            Integer InnerUniqueId ;
            if(listType.equals("drive")){
                InnerUniqueId = item.getRoutId();
            }else {
                InnerUniqueId = item.getId();
            }
//            Toast.makeText(context, String.valueOf(InnerUniqueId), Toast.LENGTH_SHORT).show();


            String miladiDate = ConvertTimestampToMiladi((long) Integer.parseInt(item.getTestDate()));
            PersianDate pdate = new PersianDate();

            pdate.setGrgDay(Integer.parseInt( miladiDate.substring(0,2) ));
            pdate.setGrgMonth(Integer.parseInt( miladiDate.substring(3,5) ));
            pdate.setGrgYear(Integer.parseInt( miladiDate.substring(6,10) ));
            pdate.setHour(Integer.parseInt( miladiDate.substring(11,13) ));
            pdate.setMinute(Integer.parseInt( miladiDate.substring(14,16) ));
            pdate.setSecond(Integer.parseInt( miladiDate.substring(17,19) ));

            PersianDateFormat pdformater = new PersianDateFormat();
            String jalaliDate = pdformater.format(pdate);
            testDate.setText(jalaliDate);

            if (item.getComments() != null && item.getComments() != ""){
                tv_commentsTxt.setText(item.getComments());
            }

            if (item.getStoreStatus() == 0){
                singleRoutPanel.setBackgroundColor(Color.parseColor("#aa0000"));
            }else{
                storeIcon.setVisibility(View.INVISIBLE);
                tv_storeOnlineSingleRoutTxt.setVisibility(View.INVISIBLE);
                singleRoutPanel.setBackgroundColor(Color.parseColor("#00aa00"));
            }

            singleRoutPanel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ShowSingleRout(InnerUniqueId);
                    }
                });
            showSingleRout.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ShowSingleRout(InnerUniqueId);
                    }
                });

            deleteSingleRout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) { DeleteSingleRout(InnerUniqueId , position);}
            });
            tv_deleteSingleRoutTxt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) { DeleteSingleRout(InnerUniqueId , position); }
            });
            storeIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) { ShowSendPopup(InnerUniqueId , tv_commentsTxt.getText().toString());}
            });

            tv_storeOnlineSingleRoutTxt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) { ShowSendPopup(InnerUniqueId , tv_commentsTxt.getText().toString()); }
            });
            tv_commentsTxt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) { ShowEditCommentsPopup(InnerUniqueId, tv_commentsTxt); }
            });
            tv_commentsEditIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) { ShowEditCommentsPopup(InnerUniqueId , tv_commentsTxt); }
            });

        }
    }

    public void ShowSingleRout(int UniqueId ){
        Intent intent = new Intent(context , SingleRoutActivity.class);
        intent.putExtra("uniqueId" , UniqueId);
        intent.putExtra("testType" , listType);
        intent.putExtra("colorizeType" , "Level");
        context.startActivity(intent);
    }

    @SuppressLint("Range")
    public void ShowSendPopup(int UniqueId , String pre_comments){
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.send_drivetest_to_server);
        dbHelper = new DatabaseHelper(context);


        popupSendBtn = dialog.findViewById(R.id.tv_sendDrivetest);
        iv_uploading_anim = dialog.findViewById(R.id.iv_uploading_anim);
        ed_sendDrivetest = dialog.findViewById(R.id.ed_sendDrivetest);
        cl_addVillageDetails = dialog.findViewById(R.id.cl_addVillageDetails);
        bt_addProvinceSelector = dialog.findViewById(R.id.bt_addProvinceSelector);
        tv_addProvinceTxt = dialog.findViewById(R.id.tv_addProvinceTxt);
        tv_addVillKeyTxt = dialog.findViewById(R.id.tv_addVillKeyTxt);
        tv_addVillTxt = dialog.findViewById(R.id.tv_addVillTxt);
        tv_deleteVillIcon = dialog.findViewById(R.id.tv_deleteVillIcon);
        if (    !pre_comments.equals("آدرس / توضیحات") &&
                !pre_comments.equals("آدرس/توضیحات") &&
                !pre_comments.equals("")     ){

                    ed_sendDrivetest.setText(pre_comments);

        }

        if (listType.equals("drive") || listType.equals("speed")){
            bt_addProvinceSelector.setVisibility(View.VISIBLE);
            tv_addProvinceTxt.setVisibility(View.VISIBLE);
        }else {
            bt_addProvinceSelector.setVisibility(View.INVISIBLE);
            tv_addProvinceTxt.setVisibility(View.INVISIBLE);
        }

//        Cursor cursor = dbHelper.GetUserData() ;
//        if (cursor.getCount() > 0  ){
//            cursor.moveToFirst() ;
//            if (cursor.getString(cursor.getColumnIndex("username")).equals("golestan")){
                cl_addVillageDetails.setVisibility(View.VISIBLE);
//            }else {
//                cl_addVillageDetails.setVisibility(View.GONE);
//            }
            bt_addProvinceSelector.setVisibility(View.GONE);
            tv_addProvinceTxt.setVisibility(View.GONE);
//        }
//        else {
//            cl_addVillageDetails.setVisibility(View.GONE);
//            bt_addProvinceSelector.setVisibility(View.VISIBLE);
//            tv_addProvinceTxt.setVisibility(View.VISIBLE);
//        }

//        cursor.close();
        dialog.show();

        tv_deleteVillIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tv_addVillTxt.setText("افزودن مشخصات روستا");
                tv_deleteVillIcon.setVisibility(View.INVISIBLE);
                tv_addVillKeyTxt.setVisibility(View.INVISIBLE);
            }
        });
        popupSendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dbHelper = new DatabaseHelper(context);
                address = ed_sendDrivetest.getText().toString() ;
                String code = String.valueOf(tv_addVillKeyTxt.getText());
                dbHelper.saveOfflineVillageCode(code ,address ,UniqueId , listType);
                ((Activity) context).finish();
//                thisstartActivity(getIntent());

//                Cursor cursor = dbHelper.GetUserData() ;
//                if ((listType.equals("drive") || listType.equals("speed"))&&
//                        cursor.getCount() == 0 &&
//                        bt_addProvinceSelector.getText().toString().equals("انتخاب کنید")){
//                    Toast.makeText(context, "لطفا استان محل انجام تست را مشخص کنید", Toast.LENGTH_LONG).show();
//                }else {
//                    address = ed_sendDrivetest.getText().toString() ;
//                    sendDataToOnlineDb = new SendDataToOnlineDb(
//                            context ,
//                            UniqueId ,
//                            address ,
//                            listType,
//                            iv_uploading_anim ,
//                            String.valueOf(tv_addVillKeyTxt.getText()),
//                            String.valueOf(bt_addProvinceSelector.getText())
//                    );
//                    sendDataToOnlineDb.FetchMapData();
//                }

            }
        });
        cl_addVillageDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                searchVillageDialog = new Dialog(context);
                searchVillageDialog.setContentView(R.layout.search_for_village);
                ed_searchVillage = searchVillageDialog.findViewById(R.id.ed_searchVillage);
                if (!pre_comments.equals("آدرس / توضیحات"))
                {
                    ed_searchVillage.setText(pre_comments);
                    if (pre_comments.length() > 0) {
                        searchInVillageTable(ed_searchVillage.getText().toString()) ;
                    }
                }

                rv_searchVillage = searchVillageDialog.findViewById(R.id.rv_searchVillage);
                ed_searchVillage.addTextChangedListener(new TextWatcher() {

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (ed_searchVillage.length() > 2) {
//                            VolleyForList(ed_searchVillage.getText().toString());
                            searchInVillageTable(ed_searchVillage.getText().toString()) ;
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable editable) {
                    }

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }
                });

                searchVillageDialog.show();
            }
        });
        bt_addProvinceSelector.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                provincesDialog = new Dialog(context);
                provincesDialog.setContentView(R.layout.select_province_popup);
                lv_provincesList = provincesDialog.findViewById(R.id.lv_provincesList);

                String[] values = new String[] {
                        "آذربایجان شرقی","آذربایجان غربی","اردبیل",
                        "اصفهان","البرز","ایلام",
                        "بوشهر","تهران","چهارمحال و بختیاری",
                        "خراسان جنوبی", "خراسان رضوی", "خراسان شمالی", "خوزستان",
                        "زنجان","سمنان", "سیستان و بلوچستان",
                        "فارس",  "قزوین", "قم", "کردستان",
                        "کرمان", "کرمانشاه", "کهگیلویه و بویراحمد","گلستان"
                        ,"گیلان","لرستان", "مازندران","مرکزی", "هرمزگان",
                        "همدان","یزد"
                };


                ArrayAdapter<String> adapter = new ArrayAdapter<String>(context,
                        android.R.layout.simple_list_item_1, android.R.id.text1, values);

                lv_provincesList.setAdapter(adapter);

                // ListView Item Click Listener
                lv_provincesList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view,int position, long id) {
                        String  itemValue    = (String) lv_provincesList.getItemAtPosition(position);
                        bt_addProvinceSelector.setText(itemValue);
                        provincesDialog.cancel();
                    }
                });

                provincesDialog.show();
            }
        });
    }

    public void ShowEditCommentsPopup(int UniqueId, TextView tv_commentsTxt){
        Dialog comments_dialog = new Dialog(context);
        comments_dialog.setContentView(R.layout.edit_comments_popup);
        DatabaseHelper dbHelper = new DatabaseHelper(context);

        TextView   tv_sendComments ;
        EditText ed_commentsTxt ;
        tv_sendComments = comments_dialog.findViewById(R.id.tv_sendComments);
        ed_commentsTxt = comments_dialog.findViewById(R.id.ed_commentsTxt);
        ed_commentsTxt.setText(dbHelper.GetCommentsOfRout(UniqueId , listType));
        comments_dialog.show();

        tv_sendComments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dbHelper.SetCommentsOfRout(UniqueId ,ed_commentsTxt.getText().toString() , listType );
                comments_dialog.cancel();
                tv_commentsTxt.setText(ed_commentsTxt.getText().toString());
            }
        });

    }

    public void DeleteSingleRout(int UniqueId , int itemPosition){
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("حذف رکورد");
        alertDialog.setMessage("آیا میخواهید این رکورد را برای همیشه پاک کنید؟");
        alertDialog.setPositiveButton("بله", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dbHelper = new DatabaseHelper(context);
                dbHelper.DeleteSingleTest(UniqueId , listType);
                itemsList.remove(itemPosition);
                notifyDataSetChanged();

            }
        });
        alertDialog.setNegativeButton("خیر", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        alertDialog.show();
    }

    private String ConvertTimestampToMiladi(Long time) {
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        cal.setTimeInMillis(time * 1000);
        String miladiDate = DateFormat.format("dd-MM-yyyy hh:mm:ss", cal).toString();
        return miladiDate;
    }

    private void VolleyForList(String searchContent){
        if (IsConnectedToInternet()) {
            RequestQueue requestQueue = Volley.newRequestQueue(context);
            JSONObject postData = new JSONObject();
            try {
                postData.put("requestCode" , 12348765) ;
                postData.put("query" , searchContent) ;
            } catch (JSONException e) {
                e.printStackTrace();
            }

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    "http://gict.ir/api/get_village_data",
                    postData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d("message: " , response.toString());
                            List<VillagesListModel> itemsList ;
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
                                    itemsList.add(new VillagesListModel(
                                            String.valueOf(innerJson.get("Main_Key")),
                                            String.valueOf(innerJson.get("VillageCode")),
                                            String.valueOf(innerJson.get("Village")),
                                            String.valueOf(innerJson.get("City"))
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
                            Toast.makeText(context, "مشکل در بازیابی اطلاعات سرور .", Toast.LENGTH_SHORT).show();
                            Log.d("error: " , error.toString()) ;
                        }
                    }
            );
            requestQueue.add(jsonObjectRequest);
        }else {
            Toast.makeText(context, "اتصال به اینترنت را بررسی کنید", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("Range")
    private void searchInVillageTable(String searchContent){


        dbHelper= new DatabaseHelper(context);
        Cursor villagesListCursor = dbHelper.getVillageList(searchContent) ;
        List<VillagesListModel> itemsList= new ArrayList<>() ;
        itemsList.clear();
        Log.d("#### villagesListCursor:" , String.valueOf(villagesListCursor.getCount()));
        Log.d("#### villagesListCursor:" , String.valueOf(villagesListCursor));

        villagesListCursor.moveToFirst();
        while (villagesListCursor.isAfterLast() == false) {
                itemsList.add(new VillagesListModel(
                        villagesListCursor.getString(villagesListCursor.getColumnIndex("code")),
                        villagesListCursor.getString(villagesListCursor.getColumnIndex("code")).substring(10),
                        villagesListCursor.getString(villagesListCursor.getColumnIndex("name")),
                        villagesListCursor.getString(villagesListCursor.getColumnIndex("city"))
                ));
            villagesListCursor.moveToNext();
        }
        villagesListCursor.close();
        Log.d("#### itemsList:" , String.valueOf(itemsList.size()));

        prepareList(itemsList);

    }

    private void prepareList(List<VillagesListModel> items ){
        villageListRecyclerAdapter = new VillageListRecyclerAdapter(
                context ,
                R.layout.search_village_single,
                items ,
                tv_addVillKeyTxt,
                tv_addVillTxt ,
                tv_deleteVillIcon ,
                searchVillageDialog,
                ed_sendDrivetest
        );

        rv_searchVillage.setLayoutManager(new GridLayoutManager(context , 1));
        rv_searchVillage.setAdapter(villageListRecyclerAdapter);
    }
    private boolean IsConnectedToInternet() {

        ConnectivityManager cm = (ConnectivityManager)  context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) { return true;}
        else{return false; }
    }


}

