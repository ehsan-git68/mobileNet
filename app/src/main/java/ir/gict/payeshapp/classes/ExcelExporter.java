package ir.gict.payeshapp.classes;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Environment;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Locale;

import pl.droidsonroids.gif.GifImageView;
import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;

public class ExcelExporter {

    public static void exportToExcel(@NonNull Context context, @NonNull SQLiteDatabase database, @NonNull String tableName , GifImageView gif) {
        gif.setVisibility(View.VISIBLE);
        // Query data from SQLite database
        Cursor cursor;
        if (tableName.equals("drivetest_nodes"))
        cursor = database.rawQuery("SELECT * FROM " + tableName+ " WHERE id > 1", null);
        else {
            cursor = database.rawQuery("SELECT * FROM " + tableName, null);
        }
        // Check if external storage is available for writing
        if (!isExternalStorageWritable()) {
            Toast.makeText(context, "External storage not available", Toast.LENGTH_SHORT).show();
            gif.setVisibility(View.INVISIBLE);
            return;
        }

        // Create new Excel workbook
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(tableName);
        // Write row titles (headers)
        Row headerRow = sheet.createRow(0); // Assuming row 0 is for headers
        int columnCount1 = cursor.getColumnCount();
        for (int i = 0; i < columnCount1; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(cursor.getColumnName(i)); // Set column names as headers
        }
        // Write data to Excel
        int rowNum = 1;
        while (cursor.moveToNext()) {
            Row row = sheet.createRow(rowNum++);
            int columnCount = cursor.getColumnCount();
            for (int i = 0; i < columnCount; i++) {
                Cell cell = row.createCell(i);
                cell.setCellValue(cursor.getString(i));
            }
        }

        // Save Excel file
        try {
            Calendar cal = Calendar.getInstance(Locale.ENGLISH);
            cal.setTimeInMillis(System.currentTimeMillis());
            String miladiDate = DateFormat.format("dd-MM-yyyy-hh-mm-ss", cal).toString();

            File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ExcelFiles");
            if (!directory.exists()) {
                directory.mkdirs();
            }



            File file = new File(directory, tableName+miladiDate+ ".xlsx");
            FileOutputStream fileOut = new FileOutputStream(file);
            workbook.write(fileOut);
            fileOut.close();
            Toast.makeText(context, "Excel file exported successfully", Toast.LENGTH_SHORT).show();
            gif.setVisibility(View.INVISIBLE);

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Failed to export Excel file", Toast.LENGTH_SHORT).show();
            gif.setVisibility(View.INVISIBLE);

        }
    }

    private static boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }
    private static String nowInJalali(){
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        cal.setTimeInMillis(System.currentTimeMillis());
        String miladiDate = DateFormat.format("dd-MM-yyyy hh:mm:ss", cal).toString();
        PersianDate pdate = new PersianDate();
        pdate.setGrgDay(Integer.parseInt( miladiDate.substring(0,2) ));
        pdate.setGrgMonth(Integer.parseInt( miladiDate.substring(3,5) ));
        pdate.setGrgYear(Integer.parseInt( miladiDate.substring(6,10) ));
        pdate.setHour(Integer.parseInt( miladiDate.substring(11,13) ));
        pdate.setMinute(Integer.parseInt( miladiDate.substring(14,16) ));
        pdate.setSecond(Integer.parseInt( miladiDate.substring(17,19) ));

        PersianDateFormat pdformater = new PersianDateFormat();
        String jalaliDate = pdformater.format(pdate);
        return jalaliDate;
    }


}
