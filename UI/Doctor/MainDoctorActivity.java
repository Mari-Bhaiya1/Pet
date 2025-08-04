package com.digitalworld.pets.UI.Doctor;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalworld.pets.Adapters.AppointmentsDoctorAdapter;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyAppointment;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.Client.ClientPetsActivity;
import com.digitalworld.pets.Utils.SaveUser;
import com.digitalworld.pets.Utils.Utils;
import com.github.ybq.android.spinkit.SpinKitView;
import com.google.android.material.navigation.NavigationView;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.iterable.MongoCursor;

public class MainDoctorActivity extends AppCompatActivity {
    private final String TAG = MainDoctorActivity.class.getSimpleName();

    RecyclerView RV;
    LinearLayoutManager layoutManager;
    AppointmentsDoctorAdapter adapter;
    List<MyAppointment> myAppointments;

    LinearLayout LL_NA;
    SpinKitView spinKitView;
    MyUser myUser;

    //Drawer Navigation Code
    DrawerLayout drawer;
    NavigationView navigationView;
    private ActionBarDrawerToggle mToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor);
        myUser = SaveUser.getInstance(this).fetchUser();
        getSupportActionBar().setTitle(myUser.getName() + " (" + myUser.getType() + ")");

        setting();
        drawerSetting();
        fetchData();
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
                        Utils.getInstance().shareApp(MainDoctorActivity.this);
                        break;

                    case R.id.nav_rate:
                        Utils.getInstance().rateApp(MainDoctorActivity.this);
                        break;

                    case R.id.nav_logout:
                        Utils.getInstance().signOut(MainDoctorActivity.this);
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

    private void fetchData() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_APPOINTMENTS);
        Document document = new Document().append("doctor", new ObjectId(myUser.getUID()));
        RealmResultTask<MongoCursor<Document>> findTask = mongoCollection.find(document).iterator();
        findTask.getAsync(new App.Callback<MongoCursor<Document>>() {
            @Override
            public void onResult(App.Result<MongoCursor<Document>> result) {
                spinKitView.setVisibility(View.GONE);
                if (result.isSuccess()) {
                    myAppointments.clear();
                    MongoCursor<Document> results = result.get();
                    while (results.hasNext()) {
                        Document currDoc = results.next();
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

                        myAppointments.add(appnt);
                    }
                    resetAdapter();
                } else {
                    Log.e(TAG, "Task error:" + result.getError().toString());
                }
            }
        });
    }

    private void resetAdapter() {
        spinKitView.setVisibility(View.GONE);
        if (myAppointments.size() <= 0) {
            LL_NA.setVisibility(View.VISIBLE);
        } else {
            LL_NA.setVisibility(View.GONE);
        }
        adapter = new AppointmentsDoctorAdapter(this, myAppointments);
        RV.setAdapter(adapter);
    }

    private void setting() {
        RV = findViewById(R.id.RV);
        layoutManager = new LinearLayoutManager(this);
        RV.setLayoutManager(layoutManager);
        myAppointments = new ArrayList<>();
        spinKitView = findViewById(R.id.spin_kit);
        LL_NA = findViewById(R.id.LL_NA);
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}