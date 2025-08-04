package com.digitalworld.pets.UI.Clinic.Users;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalworld.pets.Adapters.PetsAdapter;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.Utils.MongoUtils;
import com.digitalworld.pets.Utils.MyAlerter;
import com.digitalworld.pets.Utils.Utils;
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

public class PetsActivity extends AppCompatActivity {
    private final String TAG = PetsActivity.class.getSimpleName();

    RecyclerView RV;
    LinearLayoutManager layoutManager;
    PetsAdapter adapter;
    List<MyPet> myPets;

    LinearLayout LL_NA;
    SpinKitView spinKitView;

    MyUser myUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pets);
        myUser = (MyUser) getIntent().getSerializableExtra("user");
        if (myUser == null) {
            Toast.makeText(this, "Something wrong", Toast.LENGTH_SHORT).show();
            finish();
        }
        getSupportActionBar().setTitle(myUser.getName() + " (" + myUser.getType() + ")");
        Utils.getInstance().requestAllPermissions(this);

        setting();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchData();
    }

    private void fetchData() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_PETS);
        Document document = new Document().append("owner", new ObjectId(myUser.getUID()));
        RealmResultTask<MongoCursor<Document>> findTask = mongoCollection.find(document).iterator();
        findTask.getAsync(new App.Callback<MongoCursor<Document>>() {
            @Override
            public void onResult(App.Result<MongoCursor<Document>> result) {
                spinKitView.setVisibility(View.GONE);
                if (result.isSuccess()) {
                    myPets.clear();
                    MongoCursor<Document> results = result.get();
                    while (results.hasNext()) {
                        Document currDoc = results.next();
                        MyPet p = MongoUtils.getInstance().documentToPet(currDoc);
                        myPets.add(p);
                    }
                    resetAdapter();
                } else {
                    Log.e(TAG, "Task error:" + result.getError().toString());
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    private void resetAdapter() {
        spinKitView.setVisibility(View.GONE);
        if (myPets.size() <= 0) {
            LL_NA.setVisibility(View.VISIBLE);
        } else {
            LL_NA.setVisibility(View.GONE);
        }
        adapter = new PetsAdapter(this, myPets);
        RV.setAdapter(adapter);
    }

    private void setting() {
        spinKitView = findViewById(R.id.spin_kit);
        LL_NA = findViewById(R.id.LL_NA);
        RV = findViewById(R.id.RV);
        layoutManager = new LinearLayoutManager(this);
        RV.setLayoutManager(layoutManager);
        myPets = new ArrayList<>();
    }
}