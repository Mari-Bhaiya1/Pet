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

import com.digitalworld.pets.UI.AppointmentsActivity;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.R;

import java.util.Date;
import java.util.List;

public class PetsAdapter extends RecyclerView.Adapter<PetsAdapter.MyViewHolder> {
    private final String TAG = PetsAdapter.class.getSimpleName();
    Context context;
    List<MyPet> myPetList;

    public PetsAdapter(Context context, List<MyPet> myPetList) {
        this.context = context;
        this.myPetList = myPetList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(context).inflate(R.layout.temp_pet, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PetsAdapter.MyViewHolder holder, int position) {
        MyPet currentData = myPetList.get(position);
        holder.tvName.setText(currentData.getName());
        holder.tvType.setText("(" + currentData.getType() + ")");
        holder.tvBreed.setText(currentData.getBreed());

        Long d = Date.parse(currentData.getDob());
        DateFormat dateFormat = new DateFormat();
        String dd = dateFormat.format("yyyy-MM-dd", new Date(d)).toString();

        holder.tvDOB.setText("Date of birth: " + dd);


        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, AppointmentsActivity.class);
                intent.putExtra("pet", currentData);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return myPetList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvBreed, tvDOB;
        CardView card;

        public MyViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_temp_pet_name);
            tvType = v.findViewById(R.id.tv_temp_pet_type);
            tvBreed = v.findViewById(R.id.tv_temp_pet_breed);
            tvDOB = v.findViewById(R.id.tv_temp_pet_dob);

            card = v.findViewById(R.id.card);
        }
    }
}
