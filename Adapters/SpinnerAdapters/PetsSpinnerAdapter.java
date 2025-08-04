package com.digitalworld.pets.Adapters.SpinnerAdapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.R;

import java.util.List;

public class PetsSpinnerAdapter extends BaseAdapter {
    private final String TAG = PetsSpinnerAdapter.class.getSimpleName();
    Context context;
    List<MyPet> petList;

    public PetsSpinnerAdapter(Context context, List<MyPet> petList) {
        this.context = context;
        this.petList = petList;
    }

    @Override
    public int getCount() {
        return petList.size();
    }

    @Override
    public Object getItem(int i) {
        return petList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View v, ViewGroup viewGroup) {
        v = LayoutInflater.from(context).inflate(R.layout.template_spinner_pet_type, null);
        TextView tvName = v.findViewById(R.id.tv);
        MyPet currentData = petList.get(i);

        String txtToShow = currentData.getName() + " (" + currentData.getType() + ")";

//        if (!currentData.getCity().equals("") && !currentData.getCountry().equals("")) {
//            txtToShow = currentData.getName() + " (" + currentData.getType() + ")" +
//                    " (" + currentData.getCity() + " " + currentData.getCountry() + ")";
//        }


        tvName.setText(txtToShow);
        return v;
    }
}
