package ir.gict.payeshapp.adapters;


import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;


import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ir.gict.payeshapp.helper.DatabaseHelper;
import ir.gict.payeshapp.R;
import ir.gict.payeshapp.dataModels.TicketsListModel;
import ir.gict.payeshapp.activities.TicketComposeActivity;
import saman.zamani.persiandate.PersianDate;
import saman.zamani.persiandate.PersianDateFormat;


public class TicketsTotalRecyclerAdapter extends RecyclerView.Adapter<TicketsTotalRecyclerAdapter.MyViewHolder> {
    Context context;
    List<TicketsListModel> itemsList;
    int singleItemResourceId;
    DatabaseHelper dbHelper ;

    public TicketsTotalRecyclerAdapter(Context context,int singleItemResourceId , List<TicketsListModel> itemsList) {
        this.itemsList = itemsList;
        this.singleItemResourceId = singleItemResourceId;
        this.context = context;
    }

    @NonNull
    @Override
    public TicketsTotalRecyclerAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
    public void onBindViewHolder(@NonNull TicketsTotalRecyclerAdapter.MyViewHolder holder, int position) {
        holder.BindElement(itemsList.get(position) , position);
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tv_ticketTitle , tv_ticketMonthDay , tv_ticketYear ,tv_deleteTicket ;
        MyViewHolder(View itemView) {
            super(itemView);
            tv_ticketTitle = itemView.findViewById(R.id.tv_ticketTitle);
            tv_ticketMonthDay = itemView.findViewById(R.id.tv_ticketMonthDay);
            tv_ticketYear = itemView.findViewById(R.id.tv_ticketYear);
            tv_deleteTicket = itemView.findViewById(R.id.tv_deleteTicket);

        }
        void BindElement(TicketsListModel item , int position ){
            tv_ticketTitle.setText(item.getTicketText());
            String miladiDate = ConvertTimestampToMiladi((long) Integer.parseInt(item.getTicketTimestamp()));

            tv_ticketMonthDay.setText(ConvertMiladiToShamsi(miladiDate , "j F"));
            tv_ticketYear.setText(ConvertMiladiToShamsi(miladiDate , "Y"));

            tv_ticketTitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ShowSingleMessage(item.getTicketId());
                }
            });
            tv_deleteTicket.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    DeleteTicket(item.getTicketId() ,position );
                }
            });

        }

    }
    public void ShowSingleMessage(int TicketId ){
        Intent intent = new Intent(context , TicketComposeActivity.class);
        intent.putExtra("intentTicketId" , TicketId);
        context.startActivity(intent);
    }
    public void DeleteTicket(int TicketId, int itemPosition){
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(context);
        alertDialog.setTitle("حذف رکورد");
        alertDialog.setMessage("آیا میخواهید این رکورد را برای همیشه پاک کنید؟");
        alertDialog.setPositiveButton("بله", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dbHelper = new DatabaseHelper(context);
                dbHelper.DeleteTicketArchive(TicketId);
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

