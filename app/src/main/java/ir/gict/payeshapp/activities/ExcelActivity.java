package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;

import java.io.File;
import java.io.FileOutputStream;

import ir.gict.payeshapp.R;

public class ExcelActivity extends AppCompatActivity {
    private File filePath = new File(Environment.getExternalStorageDirectory()+"/payesh.xls");
    CellStyle style=null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excel);
        ActivityCompat.requestPermissions(this , new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE ,
        Manifest.permission.READ_EXTERNAL_STORAGE} , PackageManager.PERMISSION_GRANTED);

    }

    public void ExportExcell(View view) {

        HSSFWorkbook hssfWorkbook = new HSSFWorkbook() ;
        HSSFSheet hssfSheet = hssfWorkbook.createSheet();
        for (int i = 0 ; i <10 ; i++){

            HSSFRow hssfRow = hssfSheet.createRow(i);

            for (int j = 0 ; j<10 ; j++){
                HSSFCell hssfCell = hssfRow.createCell(j);
                hssfCell.setCellValue(i+j);
            }

        }

        try {
            if (!filePath.exists()){
                filePath.createNewFile();
                FileOutputStream fileOutputStream = new FileOutputStream(filePath);
                hssfWorkbook.write(fileOutputStream);
                if (fileOutputStream!=null){
                    fileOutputStream.flush();
                    fileOutputStream.close();
                }
            }

        }catch (Exception e){

        }
    }
}