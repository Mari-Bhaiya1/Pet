package com.digitalworld.pets.UI.Clinic;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.Clinic.Doctors.AllDoctorsActivity;
import com.digitalworld.pets.UI.Clinic.Pets.AllPetsActivity;
import com.digitalworld.pets.UI.Clinic.Users.AllUsersActivity;
import com.digitalworld.pets.UI.Clinic.appointments.AllAppointmentsActivity;
import com.digitalworld.pets.UI.Clinic.appointments.SetAppointmentActivity;
import com.digitalworld.pets.Utils.MyAlerter;
import com.digitalworld.pets.Utils.SaveUser;
import com.digitalworld.pets.Utils.Utils;
import com.google.android.material.navigation.NavigationView;

import java.util.Objects;

public class MainClinicActivity extends AppCompatActivity {
    private final String TAG = MainClinicActivity.class.getSimpleName();

    CardView cardUsers, cardDoctors, cardPets, cardAppointments, cardSetAppointment;

    //Drawer Navigation Code
    DrawerLayout drawer;
    NavigationView navigationView;
    private ActionBarDrawerToggle mToggle;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_clinic);
        MyUser myUser = SaveUser.getInstance(this).fetchUser();
        getSupportActionBar().setTitle(myUser.getName() + " (" + myUser.getType() + ")");

        setting();
        setListeners();
        drawerSetting();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (mToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void drawerSetting() {
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        drawer = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.nav_home:
                        drawer.closeDrawer(GravityCompat.START);
                        break;
                    case R.id.nav_share:
                        Utils.getInstance().shareApp(MainClinicActivity.this);
                        break;

                    case R.id.nav_rate:
                        Utils.getInstance().rateApp(MainClinicActivity.this);
                        break;

                    case R.id.nav_logout:
                        Utils.getInstance().signOut(MainClinicActivity.this);
                        break;
                }
                drawer.closeDrawer(GravityCompat.START);
                return true;
            }
        });
        mToggle = new ActionBarDrawerToggle(this, drawer, R.string.open, R.string.close);
        drawer.addDrawerListener(mToggle);
        mToggle.syncState();
    }

    private void setListeners() {
        cardUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainClinicActivity.this, AllUsersActivity.class));
            }
        });
        cardDoctors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainClinicActivity.this, AllDoctorsActivity.class));
            }
        });
        cardPets.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainClinicActivity.this, AllPetsActivity.class));
            }
        });
        cardAppointments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainClinicActivity.this, AllAppointmentsActivity.class));
            }
        });
        cardSetAppointment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainClinicActivity.this, SetAppointmentActivity.class));
            }
        });
    }

    private void setting() {
        cardUsers = findViewById(R.id.card_users);
        cardDoctors = findViewById(R.id.card_doctors);
        cardAppointments = findViewById(R.id.card_appointments);
        cardPets = findViewById(R.id.card_pets);
        cardSetAppointment = findViewById(R.id.card_set_appointment);
    }
}