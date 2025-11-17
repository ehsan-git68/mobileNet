package ir.gict.payeshapp.adapters;


import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.dataModels.VillagesListModel;
import ir.gict.payeshapp.activities.TicketComposeActivity;


public class VillageListRecyclerAdapter extends RecyclerView.Adapter<VillageListRecyclerAdapter.MyViewHolder> {
    Context context;
    List<VillagesListModel> itemsList;
    int singleItemResourceId;
    DatabaseHelper dbHelper ;
    TextView tv_addVillKeyTxt, tv_addVillTxt,tv_deleteVillIcon;
    EditText ed_preDialogComments ;
    Dialog searchVillageDialog ;

    public VillageListRecyclerAdapter(
            Context context,
            int singleItemResourceId ,
            List<VillagesListModel> itemsList ,
            TextView tv_addVillKeyTxt,
            TextView tv_addVillTxt,
            TextView tv_deleteVillIcon,
            Dialog searchVillageDialog ,
            EditText ed_preDialogComments) {
        this.itemsList = itemsList;
        this.tv_addVillKeyTxt = tv_addVillKeyTxt;
        this.tv_addVillTxt = tv_addVillTxt;
        this.ed_preDialogComments = ed_preDialogComments;
        this.tv_deleteVillIcon = tv_deleteVillIcon;
        this.searchVillageDialog = searchVillageDialog;
        this.singleItemResourceId = singleItemResourceId;
        this.context = context;
    }

    @NonNull
    @Override
    public VillageListRecyclerAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
    public void onBindViewHolder(@NonNull VillageListRecyclerAdapter.MyViewHolder holder, int position) {
        holder.BindElement(itemsList.get(position) , position);
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tv_singleVillageName  ;
        Button bt_singleVillageCode , bt_singleCityText ;
        MyViewHolder(View itemView) {
            super(itemView);
            tv_singleVillageName = itemView.findViewById(R.id.tv_singleVillageName);
            bt_singleVillageCode = itemView.findViewById(R.id.bt_singleVillageCode);
            bt_singleCityText = itemView.findViewById(R.id.bt_singleCityText);

        }
        void BindElement(VillagesListModel item , int position ){
            tv_singleVillageName.setText(item.getVillageName());
            bt_singleVillageCode.setText(item.getVillageCode());
            bt_singleCityText.setText(item.getVillageCity());

            tv_singleVillageName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    tv_addVillTxt.setText(item.getVillageName());
                    if (ed_preDialogComments.getText().toString().length() == 0 ){
                        ed_preDialogComments.setText(item.getVillageName());
                    }
                    tv_addVillKeyTxt.setText(item.getVillageMainKey());
                    tv_addVillKeyTxt.setVisibility(View.VISIBLE);
                    tv_deleteVillIcon.setVisibility(View.VISIBLE);
                    searchVillageDialog.cancel();
//                    ShowSingleMessage(item.getTicketId());
                }
            });


        }

    }



}

