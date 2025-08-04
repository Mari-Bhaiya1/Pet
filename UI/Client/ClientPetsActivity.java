package com.digitalworld.pets.UI.Client;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;

import com.digitalworld.pets.Adapters.PetsAdapter;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.AddPetActivity;
import com.digitalworld.pets.UI.Clinic.MainClinicActivity;
import com.digitalworld.pets.Utils.SaveUser;
import com.digitalworld.pets.Utils.Utils;
import com.github.ybq.android.spinkit.SpinKitView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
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

public class ClientPetsActivity extends AppCompatActivity {
    private final String TAG = ClientPetsActivity.class.getSimpleName();

    RecyclerView RV;
    LinearLayoutManager layoutManager;
    PetsAdapter adapter;
    List<MyPet> myPets;

    LinearLayout LL_NA;
    SpinKitView spinKitView;

    FloatingActionButton fab;

    //Drawer Navigation Code
    DrawerLayout drawer;
    NavigationView navigationView;
    private ActionBarDrawerToggle mToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MyUser myUser = SaveUser.getInstance(this).fetchUser();
        getSupportActionBar().setTitle(myUser.getName() + " (" + myUser.getType() + ")");
        Utils.getInstance().requestAllPermissions(this);

        setting();
        drawerSetting();

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(ClientPetsActivity.this, AddPetActivity.class));
            }
        });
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
                        Utils.getInstance().shareApp(ClientPetsActivity.this);
                        break;

                    case R.id.nav_rate:
                        Utils.getInstance().rateApp(ClientPetsActivity.this);
                        break;

                    case R.id.nav_logout:
                        Utils.getInstance().signOut(ClientPetsActivity.this);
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
        Document document = new Document().append("owner", new ObjectId(SaveUser.getInstance(ClientPetsActivity.this).fetchUser().getUID()));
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
                        MyPet p = new MyPet();
//                        if (currDoc.containsKey("appointments")) {
//                            ObjectId[] appts = (ObjectId[]) currDoc.get("appointments");
//                        }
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

                        myPets.add(p);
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
        fab = findViewById(R.id.fab);
    }
}