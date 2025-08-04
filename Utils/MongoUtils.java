package com.digitalworld.pets.Utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.util.Log;

import com.digitalworld.pets.Models.MyAppointment;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.UI.LoginSystem.LoginActivity;

import org.bson.Document;


public class MongoUtils {
    private final String TAG = MongoUtils.class.getSimpleName();

    private static MongoUtils _INSTANCE;

    private MongoUtils() {
    }

    public static MongoUtils getInstance() {
        if (_INSTANCE == null) {
            _INSTANCE = new MongoUtils();
        }
        return _INSTANCE;
    }

    public MyUser documentToUser(Document doc) {
        MyUser myUser = new MyUser();
        if (doc.containsKey("_id")) {
            String uid = doc.getObjectId("_id").toString();
            Log.i(TAG, "UID:" + uid);
            myUser.setUID(uid);
        }
        if (doc.containsKey("name")) {
            String name = doc.getString("name");
            Log.i(TAG, "Name:" + name);
            myUser.setName(name);
        }
        if (doc.containsKey("__userType")) {
            String type = doc.getString("__userType");
            Log.i(TAG, "Type:" + type);
            myUser.setType(type);
        }
        if (doc.containsKey("email")) {
            String email1 = doc.getString("email");
            Log.i(TAG, "Email:" + email1);
            myUser.setEmail(email1);
        }
        if (doc.containsKey("dob")) {
            String dob = doc.getDate("dob").toString();
            Log.i(TAG, "DOB:" + dob);
            myUser.setDob(dob);
        }

        if (doc.containsKey("salt")) {
            String salt = doc.getString("salt");
            Log.i(TAG, "salt:" + salt);
            myUser.setSalt(salt);
        }

        if (doc.containsKey("hash")) {
            String hash = doc.getString("hash");
            myUser.setHash(hash);
            Log.i(TAG, "hash:" + hash.substring(0, 50));
        }
        if (doc.containsKey("createdAt")) {
            String createdAt = doc.getDate("createdAt").toString();
            Log.i(TAG, "createdAt:" + createdAt);
            myUser.setCreatedAt(createdAt);
        }

        if (doc.containsKey("updatedAt")) {
            String updatedAt = doc.getDate("updatedAt").toString();
            Log.i(TAG, "updatedAt:" + updatedAt);
            myUser.setUpdatedAt(updatedAt);
        }
        if (doc.containsKey("profilePicture")) {
            String profilePicture = doc.getString("profilePicture");
            Log.i(TAG, "profilePicture:" + profilePicture);
            myUser.setProfilePicture(profilePicture);
        }
        if (doc.containsKey("speciality")) {
            String sp = doc.getString("speciality");
            Log.i(TAG, "speciality:" + sp);
            myUser.setSpeciality(sp);
        }
        if (doc.containsKey("city")) {
            String city = doc.getString("city");
            Log.i(TAG, "City:" + city);
            myUser.setCity(city);
        }
        if (doc.containsKey("district")) {
            String district = doc.getString("district");
            Log.i(TAG, "District:" + district);
            myUser.setDistrict(district);
        }

        if (doc.containsKey("division")) {
            String division = doc.getString("division");
            Log.i(TAG, "Division:" + division);
            myUser.setDivision(division);
        }

        if (doc.containsKey("country")) {
            String country = doc.getString("country");
            Log.i(TAG, "country:" + country);
            myUser.setCountry(country);
        }
        return myUser;
    }


    public MyPet documentToPet(Document currDoc) {
        MyPet p = new MyPet();

        if (currDoc.containsKey("_id")) {
            p.setPID(currDoc.getObjectId("_id").toString());
        }
        if (currDoc.containsKey("name")) {
            p.setName(currDoc.getString("name"));
        }
        if (currDoc.containsKey("dob")) {
            p.setDob(currDoc.getDate("dob").toString());
        }
        if (currDoc.containsKey("breed")) {
            p.setBreed(currDoc.getString("breed"));
        }
        if (currDoc.containsKey("type")) {
            p.setType(currDoc.getString("type"));
        }
        if (currDoc.containsKey("owner")) {
            p.setOwner(currDoc.getObjectId("owner").toString());
        }
        if (currDoc.containsKey("createdAt")) {
            p.setCreatedAt(currDoc.getDate("createdAt").toString());
        }
        if (currDoc.containsKey("updatedAt")) {
            p.setUpdatedAt(currDoc.getDate("updatedAt").toString());
        }
        if (currDoc.containsKey("city")) {
            String city = currDoc.getString("city");
            p.setCity(city);
        }
        if (currDoc.containsKey("district")) {
            String district = currDoc.getString("district");
            p.setDistrict(district);
        }

        if (currDoc.containsKey("division")) {
            String division = currDoc.getString("division");
            p.setDivision(division);
        }

        if (currDoc.containsKey("country")) {
            String country = currDoc.getString("country");
            p.setCountry(country);
        }
        return p;
    }


    public MyAppointment documentToAppointment(Document currDoc) {
        MyAppointment appnt = new MyAppointment();

        if (currDoc.containsKey("_id")) {
            appnt.setAID(currDoc.getObjectId("_id").toString());
        }
        if (currDoc.containsKey("appointmentTime")) {
            appnt.setAppointmentTime(currDoc.getDate("appointmentTime").toString());
        }
        if (currDoc.containsKey("doctor")) {
            appnt.setDoctor(currDoc.getObjectId("doctor").toString());
        }
        if (currDoc.containsKey("pet")) {
            appnt.setPet(currDoc.getObjectId("pet").toString());
        }
        if (currDoc.containsKey("createdAt")) {
            appnt.setCreatedAt(currDoc.getDate("createdAt").toString());
        }
        if (currDoc.containsKey("updatedAt")) {
            appnt.setUpdatedAt(currDoc.getDate("updatedAt").toString());
        }
        return appnt;
    }
}
