package com.digitalworld.pets.UI;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.digitalworld.pets.Constants.Const;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.LoginSystem.LoginActivity;
import com.digitalworld.pets.Utils.SaveUser;
import com.theartofdev.edmodo.cropper.CropImage;
import com.theartofdev.edmodo.cropper.CropImageView;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.Credentials;
import io.realm.mongodb.User;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.result.InsertOneResult;

public class AddPetActivity extends AppCompatActivity {
    private final String TAG = AddPetActivity.class.getSimpleName();
    RelativeLayout RL_add_pet;
    EditText etName, etBreed, etDOB, etCity, etDistrict, etDivision, etCountry;
    String name, breed, type, dob, city, district, division, country;
    ProgressDialog progressDialog;

    Spinner spinnerType;
    Date selectedDate;
    final Calendar myCalendar = Calendar.getInstance();
    DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

        @Override
        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            selectedDate = myCalendar.getTime();
            DateFormat dateFormat = new DateFormat();
            String dd = dateFormat.format("yyyy-MM-dd hh:mm:ss", selectedDate).toString();
            etDOB.setText(dd);
        }

    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);
        setting();
        listeners();
    }

    private void listeners() {
        RL_add_pet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                addPet();
                fetchInputData();
                if (isValidInputData()) {
                    printData();
                    addPet();
                }
            }
        });

        spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                type = ((TextView) view).getText().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        etDOB.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    new DatePickerDialog(AddPetActivity.this,
                            date,
                            myCalendar.get(Calendar.YEAR),
                            myCalendar.get(Calendar.MONTH),
                            myCalendar.get(Calendar.DAY_OF_MONTH))
                            .show();
                    return true;
                }
                return false;
            }
        });
    }

    private void addPet() {
        progressDialog.show();
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        if (app.currentUser() == null) {
//            Credentials credentials = Credentials.emailPassword("jerry@khan.com", "123456");
            Credentials credentials = Credentials.anonymous();
            app.loginAsync(credentials, new App.Callback<User>() {
                @Override
                public void onResult(App.Result<User> result) {
                    if (result.isSuccess()) {
                        uploadData();
                    } else {
                        progressDialog.dismiss();
                        Toast.makeText(AddPetActivity.this, "Something wrong in authentication!", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            Log.i(TAG, "Already Logged in");
            uploadData();
        }
    }

    private void uploadData() {
        String UID = SaveUser.getInstance(this).fetchUser().getUID();
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        Log.i(TAG, "current user:" + app.currentUser().toString());
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<org.bson.Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_PETS);
        Date currentDate = Calendar.getInstance().getTime();
        Document document = new Document()
                .append("owner", new ObjectId(UID))
                .append("name", name)
                .append("breed", breed)
                .append("type", type)
                .append("city", city)
                .append("district", district)
                .append("division", division)
                .append("country", country)
//                            .append("appointments", arr)
                .append("dob", selectedDate)
                .append("createdAt", currentDate)
                .append("updatedAt", currentDate);
        mongoCollection.insertOne(document).getAsync(new App.Callback<InsertOneResult>() {
            @Override
            public void onResult(App.Result<InsertOneResult> result) {
                progressDialog.dismiss();
                if (result.isSuccess()) {
                    Toast.makeText(AddPetActivity.this, "Pet Added!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddPetActivity.this, "Something went wrong!", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, result.getError().toString());
                }
            }
        });
    }

    private void printData() {
        String UID = SaveUser.getInstance(this).fetchUser().getUID();
        String data = "UID:" +
                UID +
                "\nName:" + name +
                "\nType:" + type +
                "\nBreed:" + breed +
                "\nDOB:" + dob +
                "\nCity:" + city +
                "\nDistrict:" + district +
                "\nDivision:" + division +
                "\nCountry:" + country;
        Log.i(TAG, data);
    }

    private void setting() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Adding");
        progressDialog.setMessage("Your pet is adding. Please wait...");

        RL_add_pet = findViewById(R.id.btnAddPet);
        etName = findViewById(R.id.et_ap_name);
        etBreed = findViewById(R.id.et_ap_breed);
        etDOB = findViewById(R.id.et_ap_dob);

        etCity = findViewById(R.id.et_ap_city);
        etDistrict = findViewById(R.id.et_ap_district);
        etDivision = findViewById(R.id.et_ap_division);
        etCountry = findViewById(R.id.et_ap_country);

        spinnerType = findViewById(R.id.spnr_ap_type);

        ArrayAdapter<String> adapterUserType = new ArrayAdapter<String>(this, R.layout.template_spinner_pet_type,
                Const.getInstance().getPetsTypes());
        spinnerType.setAdapter(adapterUserType);
    }

    private void fetchInputData() {
        name = etName.getText().toString().trim();
        dob = etDOB.getText().toString().trim();
        breed = etBreed.getText().toString().trim();
        city = etCity.getText().toString().trim();
        district = etDistrict.getText().toString().trim();
        division = etDivision.getText().toString().trim();
        country = etCountry.getText().toString().trim();
    }

    private boolean isValidInputData() {
        if (name.equals("")) {
            etName.setError("Please enter pet name");
            return false;
        }
        if (type.equals("")) {
            Toast.makeText(this, "Select Pet type", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (breed.equals("")) {
            etBreed.setError("Enter pet breed");
            return false;
        }
        if (dob.equals("")) {
            etDOB.setError("Date of birth of the pet is missing");
            return false;
        }

        if (city.equals("")) {
            etCity.setError("City is missing");
            return false;
        }
        if (district.equals("")) {
            etDistrict.setError("District is missing");
            return false;
        }
        if (division.equals("")) {
            etDivision.setError("Division is missing");
            return false;
        }
        if (country.equals("")) {
            etCountry.setError("Country is missing");
            return false;
        }
        return true;
    }

}