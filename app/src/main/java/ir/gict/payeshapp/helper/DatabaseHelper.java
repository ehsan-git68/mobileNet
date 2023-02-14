package ir.gict.payeshapp.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.dataModels.DbDataModel;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static String dbName = "payesh-feedback.db";
    private static String dbPath = "" ;
    private static int dbVersion = 19 ;
    private SQLiteDatabase mDatabase ;
    private Context cntx ;
    private boolean needUpdate = false;
    private Long testDate;
    public List<DbDataModel> itemsList;

    public DatabaseHelper(@Nullable Context context) {

        super(context, dbName, null, dbVersion);
        if(Build.VERSION.SDK_INT >= 17)
            dbPath = context.getApplicationInfo().dataDir+"/databases/";
        else
            dbPath = "data/data/"+ context.getPackageName() +"/databases/";
        this.cntx = context ;
        copyDatabase();
        this.getReadableDatabase();
    }
    private void copyDatabase() {
        if(!checkDatabase()){
            this.getReadableDatabase();
            try {
                copyDbFile();
            }catch (IOException e ){
                throw new Error("Error ");
            }
        }
    }
    private void copyDbFile() throws IOException {
        InputStream inputStream = cntx.getAssets().open(dbName) ;
        OutputStream outputStream = new FileOutputStream(dbPath+dbName) ;
        byte[] buffering = new byte[1024];
        int length ;
        while ((length = inputStream.read(buffering))>0)
            outputStream.write(buffering , 0  , length);
        outputStream.flush();
        outputStream.close();
        inputStream.close();
    }
    private boolean checkDatabase() {
        File dbFile = new File(dbPath+dbName) ;
        if(dbFile.exists()){return true;} else {return false ;}
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion)  {

        if(newVersion > oldVersion){
            sqLiteDatabase.execSQL("DROP TABLE IF EXISTS tbl_settings");
            sqLiteDatabase.execSQL("CREATE TABLE  tbl_settings (id INTEGER DEFAULT 1 ,backgroundSampling INTEGER (4) DEFAULT 0,ignoreAndroidRestrictions INTEGER (4) DEFAULT 0 )");
            sqLiteDatabase.execSQL("INSERT INTO tbl_settings (id,backgroundSampling ) VALUES( 1,0 );");
            sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS tbl_tickets (id INTEGER ,ticketId INTEGER DEFAULT 0 )");
            sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS tbl_user_data (id INTEGER PRIMARY KEY AUTOINCREMENT ,username VARCHAR (255), name VARCHAR (255) , api_token VARCHAR (255) , is_login VARCHAR (255) )");
            try {
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD comments VARCHAR;");

            }catch (SQLiteException e ){}
            try {
                sqLiteDatabase.execSQL("ALTER TABLE tbl_settings ADD lastInstalledVersion INTEGER (4);");

            }catch (SQLiteException e ){}


            try {
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD sim1DisplaySim VARCHAR(256);");
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD sim2DisplaySim VARCHAR(256);");
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD sim1CarrierSim VARCHAR(256);");
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD sim2CarrierSim VARCHAR(256);");
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD sim1IsRoaming VARCHAR(256);");
                sqLiteDatabase.execSQL("ALTER TABLE drivetest_nodes ADD sim2IsRoaming VARCHAR(256);");

            }catch (SQLiteException e ){}


            needUpdate = true;


        }

    }
    public void updateDatabase() throws IOException{
        if(needUpdate) {
            File dbFile = new File(dbPath + dbName);
            if (dbFile.exists()) {
                dbFile.delete();
            }
            copyDatabase();
            needUpdate = false;
        }
    }
    public void InsertDrivetestToLocalDb(Map telephonyMapData, String latitude ,String longitude ,String SDK_INT , String phoneModel, Integer routId ){
        testDate = System.currentTimeMillis() / 1000;
        ContentValues cv = new ContentValues();
        cv.put("routId" , routId);
        cv.put("isStoreOnline" , 0);
        cv.put("phoneModel" , phoneModel);
        cv.put("apiLevel" , SDK_INT);
        cv.put("imei1" , "imei1");
        cv.put("imsi1" , "imsi1");
        cv.put("testDate" , testDate );
        cv.put("latitude" , latitude );
        cv.put("longitude" , longitude );
        cv.put("allDetail" ,String.valueOf(telephonyMapData.get("allDetail")));

        cv.put("sim1Oprator" , String.valueOf(telephonyMapData.get("sim1Oprator")) );
        cv.put("sim1SignalStrength" , (int)(telephonyMapData.get("sim1SignalStrength")) );
        cv.put("sim1Tech" , String.valueOf(telephonyMapData.get("sim1Tech")) );
        cv.put("sim1Lac" , (int)(telephonyMapData.get("sim1Lac")) );
        cv.put("sim1Cid" , (int)(telephonyMapData.get("sim1CellId")) );
        cv.put("sim1SiteId" , (int)(telephonyMapData.get("sim1SiteId")) );
        cv.put("sim1ASU" , (int)(telephonyMapData.get("sim1Asu")) );
        cv.put("sim1Lvl" , (int)(telephonyMapData.get("sim1Level")) );
        cv.put("sim1Quality" , (int)(telephonyMapData.get("sim1Quality")) );

        cv.put("sim2Oprator" , String.valueOf(0) );
        cv.put("sim2SignalStrength" , 0 );
        cv.put("sim2Tech" , String.valueOf(0) );
        cv.put("sim2Lac" ,0 );
        cv.put("sim2Cid" , 0 );
        cv.put("sim2SiteId" , 0 );
        cv.put("sim2ASU" , 0 );
        cv.put("sim2Lvl" , 0 );
        cv.put("sim2Quality" , 0 );

//        cv.put("sim2Oprator" , String.valueOf(telephonyMapData.get("sim2Oprator")) );
//        cv.put("sim2SignalStrength" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2SignalStrength"))) );
//        cv.put("sim2Tech" , String.valueOf(telephonyMapData.get("sim2Tech")) );
//        cv.put("sim2Lac" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2Lac"))) );
//        cv.put("sim2Cid" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2CellId"))) );
//        cv.put("sim2SiteId" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2SiteId"))) );
//        cv.put("sim2ASU" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2Asu"))) );
//        cv.put("sim2Lvl" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2Level"))) );
//        cv.put("sim2Quality" , Integer.parseInt(String.valueOf(telephonyMapData.get("sim2Quality"))) );

        cv.put("sim1DisplaySim" , String.valueOf(telephonyMapData.get("sim1DisplaySim")) );
        cv.put("sim2DisplaySim" , String.valueOf(telephonyMapData.get("sim2DisplaySim")) );
        cv.put("sim1CarrierSim" , String.valueOf(telephonyMapData.get("sim1CarrierName")) );
        cv.put("sim2CarrierSim" , String.valueOf(telephonyMapData.get("sim2CarrierName")) );
        cv.put("sim1IsRoaming" , String.valueOf(telephonyMapData.get("sim1IsRoaming")) );
        cv.put("sim2IsRoaming" , String.valueOf(telephonyMapData.get("sim2IsRoaming")) );




        SQLiteDatabase db = getWritableDatabase();
        db.insert("drivetest_nodes" ,null, cv);
        cv.clear();
        if(db.isOpen()) db.close();
    }
    public void InsertPointTestToLocalDb(Map telephonyMapData, String latitude ,String longitude ,String SDK_INT , String phoneModel, Integer routId , Integer onlineStatus ,String comments){
        testDate = System.currentTimeMillis() / 1000;
        ContentValues cv = new ContentValues();
        cv.put("routId" , routId);
        cv.put("isStoreOnline" , onlineStatus);
        cv.put("phoneModel" , phoneModel);
        cv.put("apiLevel" , SDK_INT);
        cv.put("imei1" , "imei1");
        cv.put("imsi1" , "imsi1");
        cv.put("testDate" , testDate );
        cv.put("latitude" , latitude );
        cv.put("longitude" , longitude );
        cv.put("comments" , comments);
        cv.put("allDetail" ,String.valueOf(telephonyMapData.get("allDetail")));

        cv.put("sim1Oprator" , String.valueOf(telephonyMapData.get("sim1Oprator")) );
        cv.put("sim1SignalStrength" , (int)(telephonyMapData.get("sim1SignalStrength")) );
        cv.put("sim1Tech" , String.valueOf(telephonyMapData.get("sim1Tech")) );
        cv.put("sim1Lac" , (int)(telephonyMapData.get("sim1Lac")) );
        cv.put("sim1Cid" , (int)(telephonyMapData.get("sim1CellId")) );
        cv.put("sim1SiteId" , (int)(telephonyMapData.get("sim1SiteId")) );
        cv.put("sim1ASU" , (int)(telephonyMapData.get("sim1Asu")) );
        cv.put("sim1Lvl" , (int)(telephonyMapData.get("sim1Level")) );
        cv.put("sim1Quality" , (int)(telephonyMapData.get("sim1Quality")) );

        cv.put("sim2Oprator" , String.valueOf(telephonyMapData.get("sim2Oprator")) );
        cv.put("sim2SignalStrength" , (int)telephonyMapData.get("sim2SignalStrength") );
        cv.put("sim2Tech" , String.valueOf(telephonyMapData.get("sim2Tech")) );
        cv.put("sim2Lac" , (int)telephonyMapData.get("sim2Lac") );
        cv.put("sim2Cid" , (int)telephonyMapData.get("sim2CellId") );
        cv.put("sim2SiteId" , (int)telephonyMapData.get("sim2SiteId") );
        cv.put("sim2ASU" , (int)telephonyMapData.get("sim2Asu") );
        cv.put("sim2Lvl" , (int)telephonyMapData.get("sim2Level") );
        cv.put("sim2Quality" , (int)telephonyMapData.get("sim2Quality") );


        SQLiteDatabase db = getWritableDatabase();
        db.insert("drivetest_nodes" ,null, cv);
        cv.clear();
        if(db.isOpen()) db.close();
    }
    public void ChangeOnlineStatus(Integer routID , Integer pointID){

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isStoreOnline",1);
        if ( routID == 1){
            db.update("drivetest_nodes", cv,  "isStoreOnline = ? ", new String[] {"0"});
        }else {
            db.update("drivetest_nodes", cv,  "isStoreOnline = ? AND routId = ? AND id = ?", new String[] {"0" , String.valueOf(routID) , String.valueOf(pointID)});
        }
        cv.clear();
        if(db.isOpen()) db.close();
//        Toast.makeText(cntx, "Change Online Status To 1", Toast.LENGTH_SHORT).show();
    }
    public void ChangeOnlineStatus2(Integer UniqueId , String testType , String comments){

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isStoreOnline",1);
        cv.put("comments",comments);

        if (testType.equals("drive")){
            db.update("drivetest_nodes", cv,  "routId = ? ", new String[] {String.valueOf(UniqueId)});
        }else {
            db.update("drivetest_nodes", cv,  "id = ? ", new String[] {String.valueOf(UniqueId)});
        }

        cv.clear();
        if(db.isOpen()) db.close();
//        Toast.makeText(cntx, "Change Online Status To 1", Toast.LENGTH_SHORT).show();
    }
    public List<DbDataModel> ShowDriveTestData(String testType) {
        itemsList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res ;
        if (testType.equals("drive") ){
            res= db.rawQuery(   "SELECT routId, COUNT(id) , testDate , isStoreOnline , comments" +
                                    " FROM drivetest_nodes " +
                                    "WHERE routId <> ?"+
                                    "GROUP BY routId " +
                                    "ORDER BY testDate " +
                                    "DESC",
                    new String[] {"1"}  );
        }else { // point test
            res= db.rawQuery(   "SELECT id , routId, testDate , isStoreOnline, comments" +
                                    " FROM drivetest_nodes " +
                                    "WHERE routId = ? "+
                                    "ORDER BY testDate " +
                                    "DESC",
                    new String[] {"1"} );
        }
        itemsList.clear();
        res.moveToFirst();
        while(res.isAfterLast() == false) {
            if (res.getString(res.getColumnIndex("routId")) != null){
                itemsList.add(new DbDataModel(
                        res.getInt(0),
                        res.getString(res.getColumnIndex("testDate")) ,
                        res.getInt(res.getColumnIndex("routId")) ,
                        res.getInt(res.getColumnIndex("isStoreOnline")),
                        res.getString(res.getColumnIndex("comments"))

                ));
//                array_list.add(res.getString(res.getColumnIndex("testDate")));
//            array_list.add(res.getString(res.getColumnIndex("testDate")) +"-"+ res.getString(res.getColumnIndex("sim1SignalStrength"))+"-"+ res.getString(res.getColumnIndex("isStoreOnline"))+"-"+ res.getString(res.getColumnIndex("routId"))+"-"+ res.getString(res.getColumnIndex("latitude"))+"-"+ res.getString(res.getColumnIndex("longitude")));
            }
            res.moveToNext();
        }
        res.close();
        return itemsList;
    }
    public Cursor ShowSingleDriveRout(Integer uniqueId ,  String testType ){
        Cursor routCursor ;
        SQLiteDatabase db = this.getReadableDatabase();
        if (testType.equals("drive")){
             routCursor = db.rawQuery("SELECT *  FROM drivetest_nodes WHERE routId=?", new String[] {String.valueOf(uniqueId)} );
        }else {
             routCursor = db.rawQuery("SELECT *  FROM drivetest_nodes WHERE id=?", new String[] {String.valueOf(uniqueId)} );
        }
        return routCursor;

//        Map singleRouteItems = new HashMap();
//        singleRouteItems.clear();
//        routCursor.moveToFirst();
//        while(routCursor.isAfterLast() == false) {
//            singleRouteItems.put("testDate["+routCursor.getPosition()+"]" , routCursor.getColumnIndex("testDate"));
//            singleRouteItems.put("sim1SignalStrength["+routCursor.getPosition()+"]" , routCursor.getColumnIndex("sim1SignalStrength"));
//            singleRouteItems.put("sim2SignalStrength["+routCursor.getPosition()+"]" , routCursor.getColumnIndex("sim2SignalStrength"));
//            singleRouteItems.put("isStoreOnline["+routCursor.getPosition()+"]" , routCursor.getColumnIndex("isStoreOnline"));
//            routCursor.moveToNext();
//        }
//        return singleRouteItems;

    }
    public void DeleteSingleDriveRout(Integer uniqueId , String testType){

        SQLiteDatabase db = getWritableDatabase();
        if (testType.equals("drive")){
            db.delete("drivetest_nodes" ,"routId = ?" , new String[] {String.valueOf(uniqueId)});

        }else {
            db.delete("drivetest_nodes" ,"id = ?" , new String[] {String.valueOf(uniqueId)});

        }
        if(db.isOpen()) db.close();
    }
    public void DeleteTicketArchive(Integer ticketId){

        SQLiteDatabase db = getWritableDatabase();
        int deleteSingle = db.delete("tbl_tickets" ,"ticketId = ?" , new String[] {String.valueOf(ticketId)});
        if(db.isOpen()) db.close();
    }
    public void ChangeSetting(String ChangeRequestType , String changeDetail ){

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();

            if (changeDetail.equals("activate")){
                cv.put(ChangeRequestType , 1);
                db.update("tbl_settings", cv,  null, null);
            }else {
                cv.put(ChangeRequestType , 0);
                db.update("tbl_settings", cv,  null, null);
            }

        cv.clear();
        if(db.isOpen()) db.close();
    }
    public String GetSetting(String ChangeRequestType ){

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM tbl_settings WHERE id= ? ", new String[]{"1"});
        cursor.moveToFirst();
        String result =  cursor.getString(cursor.getColumnIndex(ChangeRequestType));
        cursor.close();
        if(db.isOpen()) db.close();
        return result;

    }
    public Integer GetLastVersionFromLocalDb(){

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT lastInstalledVersion FROM tbl_settings WHERE id= ? ", new String[]{"1"});
        cursor.moveToFirst();
        Integer result =  cursor.getInt(cursor.getColumnIndex("lastInstalledVersion"));
        cursor.close();
        if(db.isOpen()) db.close();
        return result;

    }
    public void SetLastVersionToLocalDb(){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("lastInstalledVersion" , BuildConfig.VERSION_CODE);
        db.update("tbl_settings", cv,  null, null);
        cv.clear();
        if(db.isOpen()) db.close();
    }
    @Override
    public synchronized void close() {
        if(mDatabase != null){
            mDatabase.close();
        }
        super.close();
    }
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.disableWriteAheadLogging();
    }
    //user
    public Cursor GetUserData(){

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM tbl_user_data ", null);
        return cursor;
    }
    public boolean IsAuthUser(){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM tbl_user_data ", null);
        if (cursor.getCount() == 0){
            return false ;
        }else {
            return true ;
        }
    }
    public void SetUserData(String name , String username , String api_token ){
        ContentValues cv = new ContentValues();
        cv.put("name" , name);
        cv.put("username" , username);
        cv.put("api_token" , api_token);
        SQLiteDatabase db = getWritableDatabase();
        db.insert("tbl_user_data" ,null, cv);
        cv.clear();
        db.close();
    }
    public void EditUserData(String name){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv  = new ContentValues();
        cv.put("name" , name);
        db.update("tbl_user_data", cv,  null, null);
        cv.clear();
        db.close();
    }
    public void DeleteUserData(){
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("delete from tbl_user_data");
        db.close();
    }

    public String GetCommentsOfRout(Integer uniqueId , String listType){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor ;
        if (listType.equals("drive")) {
             cursor = db.rawQuery("SELECT * FROM drivetest_nodes WHERE routId= ? ", new String[]{String.valueOf(uniqueId)});
        }else {
             cursor = db.rawQuery("SELECT * FROM drivetest_nodes WHERE id= ? ", new String[]{String.valueOf(uniqueId)});
        }
        cursor.moveToFirst();
        String result =  cursor.getString(cursor.getColumnIndex("comments"));
        cursor.close();
        if(db.isOpen()) db.close();
        return result;
    }
    public void SetCommentsOfRout(Integer uniqueId , String comments, String listType){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv  = new ContentValues();
        cv.put("comments" , comments);
        if (listType.equals("drive")) {
            db.update("drivetest_nodes", cv, "routId = ? ", new String[]{String.valueOf(uniqueId)});
        }else {
            db.update("drivetest_nodes", cv, "id = ? ", new String[]{String.valueOf(uniqueId)});
        }
        cv.clear();
        db.close();
    }

}

