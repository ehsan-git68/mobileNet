package ir.gict.payeshapp.adapters;


import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;


import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ir.gict.payeshapp.R;
import ir.gict.payeshapp.dataModels.TicketsListModel;
import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;


public class TicketSingleRecyclerAdapter extends RecyclerView.Adapter<TicketSingleRecyclerAdapter.MyViewHolder> {
    Context context;
    List<TicketsListModel> itemsList;
    int singleItemResourceId;

    public TicketSingleRecyclerAdapter(Context context, int singleItemResourceId , List<TicketsListModel> itemsList) {
        this.itemsList = itemsList;
        this.singleItemResourceId = singleItemResourceId;
        this.context = context;
    }

    @NonNull
    @Override
    public TicketSingleRecyclerAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
    public void onBindViewHolder(@NonNull TicketSingleRecyclerAdapter.MyViewHolder holder, int position) {
        holder.BindElement(itemsList.get(position) , position);
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tv_singleTicketText , tv_singleTicketMonthDay , tv_singleTicketYear ;
        ImageView iv_senderImage ;
        ConstraintLayout singleRoutPanel ;
        MyViewHolder(View itemView) {
            super(itemView);
            tv_singleTicketText = itemView.findViewById(R.id.tv_singleTicketText);
            tv_singleTicketMonthDay = itemView.findViewById(R.id.tv_singleTicketMonthDay);
            tv_singleTicketYear = itemView.findViewById(R.id.tv_singleTicketYear);
            iv_senderImage = itemView.findViewById(R.id.iv_senderImage);
            singleRoutPanel = itemView.findViewById(R.id.singleRoutPanel);

        }
        void BindElement(TicketsListModel item , int position ){

            tv_singleTicketText.setText(item.getTicketText());
            String miladiDate = ConvertTimestampToMiladi((long) Integer.parseInt(item.getTicketTimestamp()));
            tv_singleTicketMonthDay.setText(ConvertMiladiToShamsi(miladiDate , "j F"));
            tv_singleTicketYear.setText(ConvertMiladiToShamsi(miladiDate , "Y"));
            if (item.getTicketSender().equals("admin")){
                iv_senderImage.setImageResource(R.drawable.logo);
                singleRoutPanel.setBackgroundResource(R.drawable.white_btn_background);
            }else {
                iv_senderImage.setImageResource(R.drawable.user);
                singleRoutPanel.setBackgroundResource(R.drawable.light_teal_round_background);

            }
        }

    }

    private String ConvertTimestampToMiladi(Long time) {
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        cal.setTimeInMillis(time * 1000);
        String miladiDate = DateFormat.format("dd-MM-yyyy hh:mm:ss", cal).toString();
        return miladiDate;
    }
    private String ConvertMiladiToShamsi(String miladiDate , String pattern) {
        PersianDate pdate = new PersianDate();
        pdate.setGrgDay(Integer.parseInt( miladiDate.substring(0,2) ));
        pdate.setGrgMonth(Integer.parseInt( miladiDate.substring(3,5) ));
        pdate.setGrgYear(Integer.parseInt( miladiDate.substring(6,10) ));
        pdate.setHour(Integer.parseInt( miladiDate.substring(11,13) ));
        pdate.setMinute(Integer.parseInt( miladiDate.substring(14,16) ));
        pdate.setSecond(Integer.parseInt( miladiDate.substring(17,19) ));
        PersianDateFormat pdformater = new PersianDateFormat();
        return pdformater.format(pdate , pattern , null);
    }


}

