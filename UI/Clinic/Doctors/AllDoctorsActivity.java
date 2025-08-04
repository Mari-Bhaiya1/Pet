package com.digitalworld.pets.UI.Clinic.Doctors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalworld.pets.Adapters.DoctorsAdapter;
import com.digitalworld.pets.Constants.Const;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.Utils.MongoUtils;
import com.github.ybq.android.spinkit.SpinKitView;

import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.iterable.MongoCursor;

public class AllDoctorsActivity extends AppCompatActivity {
    private final String TAG = AllDoctorsActivity.class.getSimpleName();

    RecyclerView RV;
    LinearLayoutManager layoutManager;
    DoctorsAdapter adapter;
    List<MyUser> myUsers;

    LinearLayout LL_NA;
    SpinKitView spinKitView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_doctors);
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
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
        Document document = new Document().append("__userType", Const.USER_TYPE_DOCTOR);
        RealmResultTask<MongoCursor<Document>> findTask = mongoCollection.find(document).iterator();
        findTask.getAsync(new App.Callback<MongoCursor<Document>>() {
            @Override
            public void onResult(App.Result<MongoCursor<Document>> result) {
                spinKitView.setVisibility(View.GONE);
                if (result.isSuccess()) {
                    myUsers.clear();
                    MongoCursor<Document> results = result.get();
                    while (results.hasNext()) {
                        Document doc = results.next();
                        MyUser myUser = MongoUtils.getInstance().documentToUser(doc);
                        myUsers.add(myUser);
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
        if (myUsers.size() <= 0) {
            LL_NA.setVisibility(View.VISIBLE);
        } else {
            LL_NA.setVisibility(View.GONE);
        }
        adapter = new DoctorsAdapter(this, myUsers);
        RV.setAdapter(adapter);
    }

    private void setting() {
        spinKitView = findViewById(R.id.spin_kit);
        LL_NA = findViewById(R.id.LL_NA);
        RV = findViewById(R.id.RV);
        layoutManager = new LinearLayoutManager(this);
        RV.setLayoutManager(layoutManager);
        myUsers = new ArrayList<>();
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}