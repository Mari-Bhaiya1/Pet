package com.digitalworld.pets.Adapters.SpinnerAdapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;

import java.util.List;

public class ClinicSpinnerAdapter extends BaseAdapter {
    private final String TAG = ClinicSpinnerAdapter.class.getSimpleName();
    Context context;
    List<MyUser> clinics;

    public ClinicSpinnerAdapter(Context context, List<MyUser> clinics) {
        this.context = context;
        this.clinics = clinics;
    }

    @Override
    public int getCount() {
        return clinics.size();
    }

    @Override
    public Object getItem(int i) {
        return clinics.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View v, ViewGroup viewGroup) {
        v = LayoutInflater.from(context).inflate(R.layout.template_spinner_pet_type, null);
        TextView tvName = v.findViewById(R.id.tv);
        MyUser currentData = clinics.get(i);
        String txtToShow = currentData.getName();
//        if (!currentData.getCity().equals("") && !currentData.getCountry().equals("")) {
//            txtToShow = currentData.getName() + " (" + currentData.getCity() + " " + currentData.getCountry() + ")";
//        }
//
        tvName.setText(txtToShow);
        return v;
    }
}
