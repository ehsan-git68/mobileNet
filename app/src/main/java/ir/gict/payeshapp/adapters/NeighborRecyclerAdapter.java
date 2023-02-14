package ir.gict.payeshapp.adapters;

import static android.content.Context.TELEPHONY_SERVICE;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityWcdma;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.TelephonyManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;

import ir.gict.payeshapp.R;


public class NeighborRecyclerAdapter extends RecyclerView.Adapter<NeighborRecyclerAdapter.MyViewHolder> {
    Context context;
    HashMap neighborDataMap;
    private TelephonyManager telephonyManager;
    List<CellInfo> cellInfo;
    int singleItemResourceId;
    TextView tv_n_registerStatus,tv_n_cellTech, tv_n_cellOprator, tv_n_cellId, tv_n_cellLac, tv_n_signalLvl, tv_n_siteId, tv_n_signalStr;
    ConstraintLayout singleneighborPanel;
    CellIdentityGsm gsmCellDetails;
    CellIdentityWcdma wcdmaCellDetails;
    CellIdentityLte lteCellDetails;
    CellSignalStrengthGsm gsmSignalDetails;
    CellSignalStrengthWcdma wcdmaSignalDetails;
    CellSignalStrengthLte lteSignalDetails;
    Integer eNB;


    public NeighborRecyclerAdapter(Context context, int singleItemResourceId) {

        this.singleItemResourceId = singleItemResourceId;
        this.context = context;

        telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        cellInfo = telephonyManager.getAllCellInfo();
    }

    @NonNull
    @Override
    public NeighborRecyclerAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
    public void onBindViewHolder(@NonNull NeighborRecyclerAdapter.MyViewHolder holder, int position) {
        holder.BindElement(cellInfo.get(position) , position);
    }

    @Override
    public int getItemCount() {
        return cellInfo.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {

        MyViewHolder(View itemView) {
            super(itemView);
            singleneighborPanel = itemView.findViewById(R.id.singleneighborPanel);
            tv_n_registerStatus = itemView.findViewById(R.id.tv_n_registerStatus);
            tv_n_cellOprator = itemView.findViewById(R.id.tv_n_cellOprator);
            tv_n_cellTech = itemView.findViewById(R.id.tv_n_cellTech);
            tv_n_cellId = itemView.findViewById(R.id.tv_n_cellId);
            tv_n_cellLac = itemView.findViewById(R.id.tv_n_cellLac);
            tv_n_signalLvl = itemView.findViewById(R.id.tv_n_signalLvl);
            tv_n_siteId = itemView.findViewById(R.id.tv_n_siteId);
            tv_n_signalStr = itemView.findViewById(R.id.tv_n_signalStr);

        }
        void BindElement(CellInfo item , int position ){

            if(item.isRegistered() == true){
                tv_n_registerStatus.setText("\uf058");
                singleneighborPanel.setBackgroundResource(R.drawable.roundbghiweb);
            }else {
                tv_n_registerStatus.setText("\uf00d");
            }

           if (item instanceof CellInfoGsm) {
               gsmSignalDetails = ((CellInfoGsm) item).getCellSignalStrength();
               gsmCellDetails = ((CellInfoGsm) item).getCellIdentity();
               if (gsmCellDetails.getMnc() == 11){
                   tv_n_cellOprator.setText("oprator: MCI");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbgmci);
                   }
               }else if(gsmCellDetails.getMnc() == 35){
                   tv_n_cellOprator.setText("oprator: MTN");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbgmtn);
                   }
               }else if(gsmCellDetails.getMnc() == 12){
                   tv_n_cellOprator.setText("oprator: Hiweb");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbghiweb);
                   }

               }else{
                   tv_n_cellOprator.setText("N/A");
               }

               tv_n_cellTech.setText("2G");
               tv_n_cellId.setText("Cell: "+gsmCellDetails.getCid());
               tv_n_cellLac.setText("LAC: "+gsmCellDetails.getLac());
               tv_n_signalLvl.setText("Level: "+gsmSignalDetails.getLevel());
               tv_n_siteId.setText("SiteID: "+gsmCellDetails.getCid());
               tv_n_signalStr.setText("RxLvl: "+gsmSignalDetails.getDbm());

                }
           else if (item instanceof CellInfoWcdma) {
               wcdmaSignalDetails = ((CellInfoWcdma) item).getCellSignalStrength();
               wcdmaCellDetails = ((CellInfoWcdma) item).getCellIdentity();

               if (wcdmaCellDetails.getMnc() == 11){
                   tv_n_cellOprator.setText("oprator: MCI");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbgmci);
                   }
               }else if(wcdmaCellDetails.getMnc() == 35){
                   tv_n_cellOprator.setText("oprator: MTN");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbgmtn);
                   }
               }else if(wcdmaCellDetails.getMnc() == 12){
                   tv_n_cellOprator.setText("oprator: Hiweb");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbghiweb);
                   }
               }else{
                   tv_n_cellOprator.setText("N/A"); }

               tv_n_cellTech.setText("3G");
               tv_n_cellId.setText("Cell: "+wcdmaCellDetails.getCid());
               tv_n_cellLac.setText("LAC: "+wcdmaCellDetails.getLac());
               tv_n_signalLvl.setText("Level: "+wcdmaSignalDetails.getLevel());
               tv_n_siteId.setText("SiteID: "+wcdmaCellDetails.getCid() % 65536);
               tv_n_signalStr.setText("Rscp: "+wcdmaSignalDetails.getDbm());

                }
           else if (item instanceof CellInfoLte) {
               lteSignalDetails = ((CellInfoLte) item).getCellSignalStrength();
               lteCellDetails = ((CellInfoLte) item).getCellIdentity();

               if (lteCellDetails.getMnc() == 11){
                   tv_n_cellOprator.setText("oprator: MCI");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbgmci);
                   }
               }else if(lteCellDetails.getMnc() == 35){
                   tv_n_cellOprator.setText("oprator: MTN");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbgmtn);
                   }
               }else if(lteCellDetails.getMnc() == 12){
                   tv_n_cellOprator.setText("oprator: Hiweb");
                   if (item.isRegistered() == true){
                       singleneighborPanel.setBackgroundResource(R.drawable.roundbghiweb);
                   }
               }else{
                   tv_n_cellOprator.setText("N/A");
               }

               tv_n_cellTech.setText("4G");
               tv_n_cellId.setText("Cell: "+lteCellDetails.getCi());
               tv_n_cellLac.setText("TAC: "+lteCellDetails.getTac());
               tv_n_signalLvl.setText("Level: "+lteSignalDetails.getLevel());
               tv_n_signalStr.setText("Rsrp: "+lteSignalDetails.getDbm());
               try {
                   String cellidHex = DecToHex(lteCellDetails.getCi());
                   String eNBHex = cellidHex.substring(0, cellidHex.length()-2);
                   eNB = HexToDec(eNBHex);
                   tv_n_siteId.setText("SiteID: "+String.valueOf(lteCellDetails.getCi()));
               }catch (Exception e){
                   tv_n_siteId.setText("SiteID: u/n");
               }

           }
           else {
           }



        }

    }


    // Decimal -> hexadecimal
    public String DecToHex(int dec){
        return String.format("%x", dec);
    }
    // hex -> decimal
    public int HexToDec(String hex){
        return Integer.parseInt(hex, 16);
    }

}

