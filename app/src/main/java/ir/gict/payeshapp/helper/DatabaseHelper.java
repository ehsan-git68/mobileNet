package ir.gict.payeshapp.helper;

import android.annotation.SuppressLint;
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
import java.util.Random;

import ir.gict.payeshapp.BuildConfig;
import ir.gict.payeshapp.dataModels.DbDataModel;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static String dbName = "payesh-feedback.db";
    private static String dbPath = "" ;
    private static int dbVersion = 21 ;
    private SQLiteDatabase mDatabase ;
    private Context cntx ;
    private boolean needUpdate = false;
    private Long testDate;
    public List<DbDataModel> itemsList;

    // db set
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
            sqLiteDatabase.execSQL(
                    "CREATE TABLE IF NOT EXISTS tbl_speedtest (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT ,isStoreOnline INTEGER (4), phoneModel VARCHAR (255) ," +
                            " apiLevel VARCHAR (255) , testDate VARCHAR (255)  , comments VARCHAR (255) , villageCode VARCHAR (255) ," +
                            " latitude VARCHAR (255)  , longitude VARCHAR (255) ,downSpeed VARCHAR (255) , upSpeed VARCHAR (255)  ," +
                            " ping VARCHAR (255) , jitter VARCHAR (255) , sim1Oprator VARCHAR (255)  , sim1SignalStrength VARCHAR (255) ," +
                            " sim1Tech VARCHAR (255) , sim1SiteId VARCHAR (255)  , sim1Quality VARCHAR (255) ,sim2Oprator VARCHAR (255) ," +
                            " sim2SignalStrength VARCHAR (255)  , sim2Tech VARCHAR (255) , sim2SiteId VARCHAR (255) , sim2Quality VARCHAR (255) , activeSim VARCHAR (255)" +
                            ")" +
                            "");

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
    //end of db set



    public void InsertDrivetestToLocalDb(
            Map combinedMap,
            String latitude ,
            String longitude ,
            String SDK_INT ,
            String phoneModel,
            Integer routId ,
            Integer simCounter){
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
        cv.put("allDetail" ,String.valueOf(combinedMap.get("allDetail")));

        cv.put("sim1Oprator" , String.valueOf(combinedMap.get("sim1Oprator")) );
        cv.put("sim1SignalStrength" , (int)(combinedMap.get("sim1SignalStrength")) );
        cv.put("sim1Tech" , String.valueOf(combinedMap.get("sim1Tech")) );
        cv.put("sim1Lac" , (int)(combinedMap.get("sim1Lac")) );
        cv.put("sim1Cid" , (int)(combinedMap.get("sim1CellId")) );
        cv.put("sim1SiteId" , (int)(combinedMap.get("sim1SiteId")) );
        cv.put("sim1ASU" , (int)(combinedMap.get("sim1Asu")) );
        cv.put("sim1Lvl" , (int)(combinedMap.get("sim1Level")) );
        cv.put("sim1Quality" , (int)(combinedMap.get("sim1Quality")) );

        if(simCounter >1){
            cv.put("sim2Oprator" , String.valueOf(combinedMap.get("sim2Oprator")) );
            cv.put("sim2SignalStrength" , (int)(combinedMap.get("sim2SignalStrength")) );
            cv.put("sim2Tech" , String.valueOf(combinedMap.get("sim2Tech")) );
            cv.put("sim2Lac" , (int)(combinedMap.get("sim2Lac")) );
            cv.put("sim2Cid" , (int)(combinedMap.get("sim2CellId")) );
            cv.put("sim2SiteId" , (int)(combinedMap.get("sim2SiteId")) );
            cv.put("sim2ASU" , (int)(combinedMap.get("sim2Asu")) );
            cv.put("sim2Lvl" , (int)(combinedMap.get("sim2Level")) );
            cv.put("sim2Quality" , (int)(combinedMap.get("sim2Quality")) );
            cv.put("sim2DisplaySim" , String.valueOf(combinedMap.get("sim2DisplaySim")) );
            cv.put("sim2CarrierSim" , String.valueOf(combinedMap.get("sim2CarrierName")) );
            cv.put("sim2IsRoaming" , String.valueOf(combinedMap.get("sim2IsRoaming")) );
        }


        cv.put("sim1DisplaySim" , String.valueOf(combinedMap.get("sim1DisplaySim")) );
        cv.put("sim1CarrierSim" , String.valueOf(combinedMap.get("sim1CarrierName")) );
        cv.put("sim1IsRoaming" , String.valueOf(combinedMap.get("sim1IsRoaming")) );

        SQLiteDatabase db = getWritableDatabase();
        db.insert("drivetest_nodes" ,null, cv);
        cv.clear();
        if(db.isOpen()) db.close();
    }

    public void InsertPointTestToLocalDb(Map sim1Telephony,Map sim2Telephony, String latitude ,String longitude ,String SDK_INT , String phoneModel, Integer routId , Integer onlineStatus ,String comments){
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
        cv.put("allDetail" ,String.valueOf(sim1Telephony.get("allDetail")));

        cv.put("sim1Oprator" , String.valueOf(sim1Telephony.get("sim1Oprator")) );
        cv.put("sim1SignalStrength" , (int)(sim1Telephony.get("sim1SignalStrength")) );
        cv.put("sim1Tech" , String.valueOf(sim1Telephony.get("sim1Tech")) );
        cv.put("sim1Lac" , (int)(sim1Telephony.get("sim1Lac")) );
        cv.put("sim1Cid" , (int)(sim1Telephony.get("sim1CellId")) );
        cv.put("sim1SiteId" , (int)(sim1Telephony.get("sim1SiteId")) );
        cv.put("sim1ASU" , (int)(sim1Telephony.get("sim1Asu")) );
        cv.put("sim1Lvl" , (int)(sim1Telephony.get("sim1Level")) );
        cv.put("sim1Quality" , (int)(sim1Telephony.get("sim1Quality")) );

        cv.put("sim2Oprator" , String.valueOf(sim2Telephony.get("sim2Oprator")) );
        cv.put("sim2SignalStrength" , (int)sim2Telephony.get("sim2SignalStrength") );
        cv.put("sim2Tech" , String.valueOf(sim1Telephony.get("sim2Tech")) );
        cv.put("sim2Lac" , (int)sim2Telephony.get("sim2Lac") );
        cv.put("sim2Cid" , (int)sim2Telephony.get("sim2CellId") );
        cv.put("sim2SiteId" , (int)sim2Telephony.get("sim2SiteId") );
        cv.put("sim2ASU" , (int)sim2Telephony.get("sim2Asu") );
        cv.put("sim2Lvl" , (int)sim2Telephony.get("sim2Level") );
        cv.put("sim2Quality" , (int)sim2Telephony.get("sim2Quality") );

        SQLiteDatabase db = getWritableDatabase();
        db.insert("drivetest_nodes" ,null, cv);
        cv.clear();
        if(db.isOpen()) db.close();
    }


    public Integer GetLastVersionFromLocalDb(){

        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT lastInstalledVersion FROM tbl_settings WHERE id= ? ", new String[]{"1"});
        cursor.moveToFirst();
        @SuppressLint("Range") Integer result =  cursor.getInt(cursor.getColumnIndex("lastInstalledVersion"));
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

    // setting and ticketing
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
        @SuppressLint("Range") String result =  cursor.getString(cursor.getColumnIndex(ChangeRequestType));
        cursor.close();
        if(db.isOpen()) db.close();
        return result;

    }
    // End of setting and ticketing


    //accounting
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
    // End of accounting

    public String GetCommentsOfRout(Integer uniqueId , String listType){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor ;
        if (listType.equals("drive")) {
             cursor = db.rawQuery("SELECT comments FROM drivetest_nodes WHERE routId= ? ", new String[]{String.valueOf(uniqueId)});
        }else if (listType.equals("drive")) {
             cursor = db.rawQuery("SELECT comments FROM drivetest_nodes WHERE id= ? ", new String[]{String.valueOf(uniqueId)});
        }else { // for speed test
            cursor = db.rawQuery("SELECT comments FROM tbl_speedtest WHERE id= ? ", new String[]{String.valueOf(uniqueId)});
        }
        cursor.moveToFirst();
        @SuppressLint("Range") String result =  cursor.getString(cursor.getColumnIndex("comments"));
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
        }else if (listType.equals("point")){
            db.update("drivetest_nodes", cv, "id = ? ", new String[]{String.valueOf(uniqueId)});
        } else if (listType.equals("speed")) {
            db.update("tbl_speedtest", cv, "id = ? ", new String[]{String.valueOf(uniqueId)});
        }else {

        }
        cv.clear();
        db.close();
    }

    // speed Test
    public Integer InsertSpeedTestToLocalDb(
            Map combinedMap,
            String activeOprator ,
            String latitude ,
            String longitude ,
            String downloadSpeed,
            String uploadSpeed,
            String ping,
            String jitter,
            String androidVersion ,
            String phoneModel,
            String comments,
            String villageCode ){
        testDate = System.currentTimeMillis() / 1000;
        ContentValues cv = new ContentValues();
        cv.put("uid",new Random().nextInt(999999999));

        cv.put("isStoreOnline" , 0);
        cv.put("phoneModel" , phoneModel);
        cv.put("apiLevel" , androidVersion);
        cv.put("testDate" , testDate );
        cv.put("latitude" , latitude );
        cv.put("longitude" , longitude );
        cv.put("comments" , comments );
        cv.put("villageCode" , villageCode );

        cv.put("activeSim" , activeOprator );

        cv.put("downSpeed" , downloadSpeed );
        cv.put("upSpeed" , uploadSpeed );
        cv.put("ping" , ping );
        cv.put("jitter" , jitter );

        cv.put("sim1Oprator" , String.valueOf(combinedMap.get("sim1Oprator")) );
        cv.put("sim1SignalStrength" , (int)(combinedMap.get("sim1SignalStrength")) );
        cv.put("sim1Tech" , String.valueOf(combinedMap.get("sim1Tech")) );
        cv.put("sim1SiteId" , (int)(combinedMap.get("sim1SiteId")) );
        cv.put("sim1Quality" , (int)(combinedMap.get("sim1Quality")) );

        cv.put("sim2Oprator" , String.valueOf(combinedMap.get("sim2Oprator")) );
        cv.put("sim2SignalStrength" , (int)(combinedMap.get("sim2SignalStrength")) );
        cv.put("sim2Tech" , String.valueOf(combinedMap.get("sim2Tech")) );
        cv.put("sim2SiteId" , (int)(combinedMap.get("sim2SiteId")) );
        cv.put("sim2Quality" , (int)(combinedMap.get("sim2Quality")) );



        SQLiteDatabase db = getWritableDatabase();
        db.insert("tbl_speedtest" ,null, cv);
        cv.clear();
        SQLiteDatabase rdb = getReadableDatabase() ;
        Cursor lastIdCursor = rdb.rawQuery("SELECT id FROM tbl_speedtest ORDER BY id DESC LIMIT 1" ,null);
        lastIdCursor.moveToFirst() ;
        @SuppressLint("Range") Integer lastId = Integer.valueOf(lastIdCursor.getInt(lastIdCursor.getColumnIndex("id")));
        if(db.isOpen()) db.close();
        return lastId ;

    }

    public Cursor getSpeedTestDataFromLocal(Integer id){
        SQLiteDatabase rdb = getReadableDatabase() ;
        Cursor cursor = rdb.rawQuery("SELECT * FROM tbl_speedtest WHERE id= ? ", new String[]{String.valueOf(id)});
//        rdb.close();
        return  cursor ;
    }
    @SuppressLint("Range")
    public List<DbDataModel> showOfflineSpeedTestList() {
        itemsList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res;
        res = db.rawQuery("SELECT id , testDate , isStoreOnline, comments FROM tbl_speedtest ORDER BY testDate DESC",
                null);

        itemsList.clear();
        res.moveToFirst();
        while (res.isAfterLast() == false) {
                itemsList.add(new DbDataModel(
                        res.getInt(0),
                        res.getString(res.getColumnIndex("testDate")) ,
                        0 ,
                        res.getInt(res.getColumnIndex("isStoreOnline")),
                        res.getString(res.getColumnIndex("comments"))
                ));

            res.moveToNext();
        }
        res.close();
        return itemsList;
    }
    public void setVillageCode(Integer id , String villageCode){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("villageCode",villageCode);
        db.update("tbl_speedtest", cv,  "id = ? ", new String[] {String.valueOf(id)});
    }

    // offline list page
    public void ChangeOnlineStatus2(Integer UniqueId , String testType , String comments){

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isStoreOnline",1);
        cv.put("comments",comments);

        if (testType.equals("drive")){
            db.update("drivetest_nodes", cv,  "routId = ? ", new String[] {String.valueOf(UniqueId)});
        }else if (testType.equals("drive")){
            db.update("drivetest_nodes", cv,  "id = ? ", new String[] {String.valueOf(UniqueId)});
        }else { // for speed test
            db.update("tbl_speedtest", cv,  "id = ? ", new String[] {String.valueOf(UniqueId)});
        }

        cv.clear();
        if(db.isOpen()) db.close();
//        Toast.makeText(cntx, "Change Online Status To 1", Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("Range")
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
    public Cursor ShowSingleTest(Integer uniqueId , String testType ){
        Cursor routCursor ;
        SQLiteDatabase db = this.getReadableDatabase();
        if (testType.equals("drive")){
            routCursor = db.rawQuery("SELECT *  FROM drivetest_nodes WHERE routId=?", new String[] {String.valueOf(uniqueId)} );
        }else if (testType.equals("point")){
            routCursor = db.rawQuery("SELECT *  FROM drivetest_nodes WHERE id=?", new String[] {String.valueOf(uniqueId)} );
        }else {
            routCursor = db.rawQuery("SELECT *  FROM tbl_speedtest WHERE id=?", new String[] {String.valueOf(uniqueId)} );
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
    public void DeleteSingleTest(Integer uniqueId , String testType){

        SQLiteDatabase db = getWritableDatabase();
        if (testType.equals("drive")){
            db.delete("drivetest_nodes" ,"routId = ?" , new String[] {String.valueOf(uniqueId)});
        }else if (testType.equals("point")){
            db.delete("drivetest_nodes" ,"id = ?" , new String[] {String.valueOf(uniqueId)});

        }else if (testType.equals("speed")){
            db.delete("tbl_speedtest" ,"id = ?" , new String[] {String.valueOf(uniqueId)});
        }
        if(db.isOpen()) db.close();
    }

    public Cursor getVillageList(String searchContent){
        SQLiteDatabase rdb = getReadableDatabase() ;
//        Cursor cursor = rdb.rawQuery("SELECT * FROM tbl_villages WHERE name= ? ", new String[]{String.valueOf(searchContent)});
        Cursor cursor = rdb.rawQuery("SELECT * FROM tbl_villages WHERE name LIKE '%"+searchContent+"%'", null);
//        rdb.close();
        return cursor;
    }
    public void saveOfflineVillageCode(String villageCode , String address , Integer id ,String listType){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("villageCode",villageCode);
        cv.put("comments",address);

        if(listType.equals("drive")){
            db.update("drivetest_nodes", cv,  "routId = ? AND  LENGTH(allDetail)>0", new String[] {String.valueOf(id)});
        }else if(listType.equals("speed")) {
            cv.put("uid",new Random().nextInt(999999999));
            db.update("tbl_speedtest", cv,  "id = ?  ", new String[] {String.valueOf(id)});
        }
    }

}

