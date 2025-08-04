package com.digitalworld.pets.Utils;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;

import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.LoginSystem.LoginActivity;

import java.util.ArrayList;
import java.util.List;


public class AppointmentUtils {
    private final String TAG = AppointmentUtils.class.getSimpleName();

    private static AppointmentUtils _INSTANCE;

    private AppointmentUtils() {
    }

    public static AppointmentUtils getInstance() {
        if (_INSTANCE == null) {
            _INSTANCE = new AppointmentUtils();
        }
        return _INSTANCE;
    }

    public List<MyUser> getNearestDoctors(MyPet pet, List<MyUser> doctorList) {
        List<MyUser> list = new ArrayList<>();
        if (pet == null) {
            return list;
        }
        for (int i = 0; i < doctorList.size(); i++) {
            MyUser doctor = doctorList.get(i);
            String city = doctor.getCity();
            if (!city.equals("")) {
                if (pet.getCity().toLowerCase().contains(city.toLowerCase())) {
                    list.add(doctor);
                }
            }
        }

        for (int i = 0; i < doctorList.size(); i++) {
            MyUser doctor = doctorList.get(i);
            String district = doctor.getDistrict();
            if (!district.equals("")) {
                if (pet.getDistrict().toLowerCase().contains(district.toLowerCase())) {
                    if (!isAlreadyAdded(doctor, list)) {
                        list.add(doctor);
                    }
                }
            }
        }


        for (int i = 0; i < doctorList.size(); i++) {
            MyUser doctor = doctorList.get(i);
            String division = doctor.getDivision();
            if (!division.equals("")) {
                if (pet.getDivision().toLowerCase().contains(division.toLowerCase())) {
                    if (!isAlreadyAdded(doctor, list)) {
                        list.add(doctor);
                    }
                }
            }
        }

        for (int i = 0; i < doctorList.size(); i++) {
            MyUser doctor = doctorList.get(i);
            String country = doctor.getCountry();
            if (!country.equals("")) {
                if (pet.getCountry().toLowerCase().contains(country.toLowerCase())) {
                    if (!isAlreadyAdded(doctor, list)) {
                        list.add(doctor);
                    }
                }
            }
        }

//        for (int i = 0; i < doctorList.size(); i++) {
//            MyUser doctor = doctorList.get(i);
//            if (!isAlreadyAdded(doctor, list)) {
//                list.add(doctor);
//            }
//        }

        return list;
    }


    private boolean isAlreadyAdded(MyUser doctor, List<MyUser> doctorList) {
        for (int i = 0; i < doctorList.size(); i++) {
            MyUser d = doctorList.get(i);
            if (doctor.getName().equals(d.getName()) &&
                    doctor.getEmail().equals(d.getEmail()) &&
                    doctor.getType().equals(d.getType()) &&
                    doctor.getCity().equals(d.getCity()) &&
                    doctor.getDistrict().equals(d.getDistrict()) &&
                    doctor.getDivision().equals(d.getDivision()) &&
                    doctor.getCountry().equals(d.getCountry()) &&
                    doctor.getUID().equals(d.getUID())) {
                return true;
            }
        }
        return false;
    }
}
