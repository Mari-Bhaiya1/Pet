package com.digitalworld.pets.Utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.digitalworld.pets.Models.MyUser;

public class SaveUser {

    private final String SHARED_PREF_NAME = "USERPREF";
    private final String SHARED_USER_ID = "userID";
    private final String SHARED_USER_NAME = "userName";
    private final String SHARED_USER_EMAIL = "userEmail";
    private final String SHARED_USER_TYPE = "userType";
    private final String SHARED_DOB = "dob";
    private final String SHARED_SALT = "salt";
    private final String SHARED_HASH = "hash";
    private final String SHARED_IMAGE = "imageURL";
    private final String SHARED_CREATE = "create";
    private final String SHARED_UPDATE = "update";
    private final String SHARED_SPECIALITY = "speciality";

    Context context;

    private SaveUser(Context context) {
        this.context = context;
    }

    private static SaveUser _INSTANCE;

    public static SaveUser getInstance(Context context) {
        if (_INSTANCE == null) _INSTANCE = new SaveUser(context);
        return _INSTANCE;
    }

    public void save(MyUser myUser) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(SHARED_USER_ID, myUser.getUID());
        editor.putString(SHARED_USER_NAME, myUser.getName());
        editor.putString(SHARED_USER_EMAIL, myUser.getEmail());
        editor.putString(SHARED_USER_TYPE, myUser.getType());
        editor.putString(SHARED_IMAGE, myUser.getProfilePicture());
        editor.putString(SHARED_DOB, myUser.getDob());
        editor.putString(SHARED_SALT, myUser.getSalt());
        editor.putString(SHARED_HASH, myUser.getHash());

        editor.putString(SHARED_CREATE, myUser.getCreatedAt());
        editor.putString(SHARED_UPDATE, myUser.getUpdatedAt());
        editor.putString(SHARED_SPECIALITY, myUser.getSpeciality());
        editor.apply();
    }

    public MyUser fetchUser() {
        MyUser myUserData = new MyUser();
        SharedPreferences sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        myUserData.setUID(sharedPreferences.getString(SHARED_USER_ID, ""));
        myUserData.setName(sharedPreferences.getString(SHARED_USER_NAME, ""));
        myUserData.setEmail(sharedPreferences.getString(SHARED_USER_EMAIL, ""));
        myUserData.setType(sharedPreferences.getString(SHARED_USER_TYPE, ""));
        myUserData.setProfilePicture(sharedPreferences.getString(SHARED_IMAGE, ""));
        myUserData.setDob(sharedPreferences.getString(SHARED_DOB, ""));
        myUserData.setSalt(sharedPreferences.getString(SHARED_SALT, ""));
        myUserData.setHash(sharedPreferences.getString(SHARED_HASH, ""));

        myUserData.setCreatedAt(sharedPreferences.getString(SHARED_CREATE, ""));
        myUserData.setUpdatedAt(sharedPreferences.getString(SHARED_UPDATE, ""));
        myUserData.setSpeciality(sharedPreferences.getString(SHARED_SPECIALITY, ""));
        return myUserData;
    }

    public void signOut() {
        MyUser myUser = new MyUser();
        save(myUser);
    }

}
