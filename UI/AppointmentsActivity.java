package com.digitalworld.pets.UI;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalworld.pets.Adapters.AppointmentsAdapter;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyAppointment;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.R;
import com.digitalworld.pets.Utils.MongoUtils;
import com.github.ybq.android.spinkit.SpinKitView;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.iterable.MongoCursor;

public class AppointmentsActivity extends AppCompatActivity {
    private final String TAG = AppointmentsActivity.class.getSimpleName();

    RecyclerView RV;
    LinearLayoutManager layoutManager;
    AppointmentsAdapter adapter;
    List<MyAppointment> myAppointments;

    MyPet myPet;
//    MyUser myUser;

    LinearLayout LL_NA;
    SpinKitView spinKitView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);

        myPet = (MyPet) getIntent().getSerializableExtra("pet");
        if (myPet == null) {
            Toast.makeText(this, "Something wrong!", Toast.LENGTH_SHORT).show();
            finish();
        }
//        myUser = SaveUser.getInstance(this).fetchUser();
        getSupportActionBar().setTitle(myPet.getName() + "'s Appointments");

        setting();
        fetchData();
    }

    private void fetchData() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_APPOINTMENTS);
        Document document = new Document().append("pet", new ObjectId(myPet.getPID()));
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
                        MyAppointment appnt = MongoUtils.getInstance().documentToAppointment(currDoc);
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
        adapter = new AppointmentsAdapter(this, myAppointments);
        RV.setAdapter(adapter);
    }

    private void setting() {
        spinKitView = findViewById(R.id.spin_kit);
        LL_NA = findViewById(R.id.LL_NA);
        RV = findViewById(R.id.RV);
        layoutManager = new LinearLayoutManager(this);
        RV.setLayoutManager(layoutManager);
        myAppointments = new ArrayList<>();
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}