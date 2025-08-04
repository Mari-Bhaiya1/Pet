package com.digitalworld.pets.Adapters;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.Clinic.Doctors.DoctorAppointmentsActivity;

import java.util.Date;
import java.util.List;

public class DoctorsAdapter extends RecyclerView.Adapter<DoctorsAdapter.MyViewHolder> {
    private final String TAG = DoctorsAdapter.class.getSimpleName();
    Context context;
    List<MyUser> userList;

    public DoctorsAdapter(Context context, List<MyUser> userList) {
        this.context = context;
        this.userList = userList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(context).inflate(R.layout.temp_user, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorsAdapter.MyViewHolder holder, int position) {
        MyUser currentData = userList.get(position);
        holder.tvName.setText(currentData.getName());
        holder.tvEmail.setText(currentData.getEmail());

        Long d = Date.parse(currentData.getDob());
        DateFormat dateFormat = new DateFormat();
        String dd = dateFormat.format("yyyy-MM-dd", new Date(d)).toString();

        holder.tvDOB.setText("Date of birth: " + dd);


        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, DoctorAppointmentsActivity.class);
                intent.putExtra("user", currentData);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvDOB;
        CardView card;

        public MyViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_temp_name);
            tvEmail = v.findViewById(R.id.tv_temp_email);
            tvDOB = v.findViewById(R.id.tv_temp_dob);

            card = v.findViewById(R.id.card);
        }
    }
}
