package com.digitalworld.pets.UI;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.LoginSystem.LoginActivity;
import com.digitalworld.pets.Utils.Utils;

import io.realm.Realm;

public class SplashActivity extends AppCompatActivity {
    private final String TAG = SplashActivity.class.getSimpleName();
    private final int NEXT_ACTIVITY_TIME = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        Realm.init(this);

//        Utils.getInstance().signOut(this);


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
            }
        }, NEXT_ACTIVITY_TIME);
    }
}