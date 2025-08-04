package com.digitalworld.pets.UI.LoginSystem;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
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
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.digitalworld.pets.Adapters.SpinnerAdapters.ClinicSpinnerAdapter;
import com.digitalworld.pets.Adapters.SpinnerAdapters.DoctorSpinnerAdapter;
import com.digitalworld.pets.Constants.Const;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.AddPetActivity;
import com.digitalworld.pets.UI.Clinic.appointments.SetAppointmentActivity;
import com.digitalworld.pets.Utils.AppointmentUtils;
import com.digitalworld.pets.Utils.MongoUtils;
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
import io.realm.mongodb.RealmResultTask;
import io.realm.mongodb.User;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;
import io.realm.mongodb.mongo.iterable.MongoCursor;
import io.realm.mongodb.mongo.result.InsertOneResult;

public class SignupActivity extends AppCompatActivity {
    private final String TAG = SignupActivity.class.getSimpleName();
    TextView tvLogin;
    RelativeLayout RL_signup;
    CircleImageView civProfilePic;
    Spinner spinnerUserType, spinnerClinics;
    EditText etUsername, etEmail, etDOB, etCity, etDistrict, etDivision, etCountry, etPass, etConfPass, etSpeciality;
    String username, email, dob, city, district, division, country, type, pass, confPass, clinic, speciality;
    LinearLayout LL_doctor;
    MyUser selectedClinic;
    ProgressDialog progressDialog;

    List<MyUser> completeClinicList;

    private void signUp() {
        progressDialog.show();
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        if (app.currentUser() == null) {
            Credentials credentials = Credentials.anonymous();
            app.loginAsync(credentials, new App.Callback<User>() {
                @Override
                public void onResult(App.Result<User> result) {
                    if (result.isSuccess()) {
                        uploadData();
                    } else {
                        progressDialog.dismiss();
                        Toast.makeText(SignupActivity.this, "Something wrong in authentication!", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            Log.i(TAG, "Already Logged in");
            uploadData();
        }
    }

    private void uploadData() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        Log.i(TAG, "current user:" + app.currentUser().toString());
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
        Date currentDate = Calendar.getInstance().getTime();
        Document document;
        if (type.equals(Const.USER_TYPE_DOCTOR)) {
            document = new Document()
                    .append("__userType", type)
                    .append("name", username)
                    .append("district", district)
                    .append("city", city)
                    .append("division", division)
                    .append("country", country)
                    .append("email", email)
                    .append("dob", selectedDate)
                    .append("clinic", new ObjectId(selectedClinic.getUID()))
                    .append("speciality", speciality)
                    .append("createdAt", currentDate)
                    .append("updatedAt", currentDate)
                    .append("password", pass);
        } else {
            document = new Document()
                    .append("__userType", type)
                    .append("name", username)
                    .append("district", district)
                    .append("city", city)
                    .append("division", division)
                    .append("country", country)
                    .append("email", email)
                    .append("dob", selectedDate)
                    .append("createdAt", currentDate)
                    .append("updatedAt", currentDate)
                    .append("password", pass);
        }
        mongoCollection.insertOne(document).getAsync(new App.Callback<InsertOneResult>() {
            @Override
            public void onResult(App.Result<InsertOneResult> result) {
                progressDialog.dismiss();
                if (result.isSuccess()) {
                    Toast.makeText(SignupActivity.this, "Account created!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(SignupActivity.this, "Something went wrong!", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, result.getError().toString());
                }
            }
        });
    }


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
//            String dd = dateFormat.format("yyyy-MM-dd", selectedDate).toString();
            etDOB.setText(dd);
        }

    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        setting();
        listeners();
        fetchClinics();
    }

    private void listeners() {
        RL_signup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fetchInputData();
                if (isValidInputData()) {
                    displaySelectedInfo();
                    signUp();
//                    Toast.makeText(SignupActivity.this, "Not implemented", Toast.LENGTH_SHORT).show();
                }
            }
        });
        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        spinnerUserType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                type = ((TextView) view).getText().toString();
                if (type.equals(Const.USER_TYPE_DOCTOR)) {
                    LL_doctor.setVisibility(View.VISIBLE);
                } else {
                    LL_doctor.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spinnerClinics.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                clinic = ((TextView) view).getText().toString();
                if (!clinic.equals(Const.SELECT)) {
                    selectedClinic = completeClinicList.get(i);
                } else {
                    selectedClinic = null;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        etDOB.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    new DatePickerDialog(SignupActivity.this,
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

    private void setting() {
        completeClinicList = new ArrayList<>();
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Signing up");
        progressDialog.setMessage("Your account is creating. Please wait...");
        tvLogin = findViewById(R.id.tv_signup_login);
        RL_signup = findViewById(R.id.btnSignup);
        etUsername = findViewById(R.id.et_signup_username);
        etEmail = findViewById(R.id.et_signup_email);
        etDOB = findViewById(R.id.et_signup_dob);
        etCity = findViewById(R.id.et_signup_city);
        etDistrict = findViewById(R.id.et_signup_district);
        etDivision = findViewById(R.id.et_signup_division);
        etCountry = findViewById(R.id.et_signup_country);
        etPass = findViewById(R.id.et_signup_password);
        etConfPass = findViewById(R.id.et_signup_conf_password);
        spinnerUserType = findViewById(R.id.spnr_signup_usertype);
        etSpeciality = findViewById(R.id.et_signup_speciality);
        spinnerClinics = findViewById(R.id.spnr_signup_clinic);
        LL_doctor = findViewById(R.id.LL_signup_doctors);

        List<String> listUserType = new ArrayList<>();
        listUserType.add(Const.USER_TYPE_CLIENT);
        listUserType.add(Const.USER_TYPE_DOCTOR);
        listUserType.add(Const.USER_TYPE_CLINIC);
        ArrayAdapter<String> adapterUserType = new ArrayAdapter<String>(this, R.layout.template_spinner_usertype, listUserType);
        spinnerUserType.setAdapter(adapterUserType);

        List<String> listClinics = new ArrayList<>();
        listClinics.add(Const.SELECT);
        ArrayAdapter<String> adapterClinics = new ArrayAdapter<String>(this, R.layout.template_spinner_usertype, listClinics);
        spinnerClinics.setAdapter(adapterClinics);
    }

    private void fetchInputData() {
        username = etUsername.getText().toString().trim();
        email = etEmail.getText().toString().trim();
        dob = etDOB.getText().toString().trim();
        city = etCity.getText().toString().trim();
        district = etDistrict.getText().toString().trim();
        division = etDivision.getText().toString().trim();
        country = etCountry.getText().toString().trim();
        pass = etPass.getText().toString().trim();
        confPass = etConfPass.getText().toString().trim();
        type = spinnerUserType.getSelectedItem().toString();
//        clinic = spinnerClinics.getSelectedItem().toString();
        speciality = etSpeciality.getText().toString().trim();
    }

    private boolean isValidInputData() {
        if (username.equals("")) {
            etUsername.setError("Please enter username");
            return false;
        }
        if (email.equals("")) {
            etEmail.setError("Please enter your email");
            return false;
        }
        if (dob.equals("")) {
            etDOB.setError("Date of birth is missing");
            return false;
        }
        if (type.equals(Const.USER_TYPE_DOCTOR)) {
            if (speciality.equals("")) {
                etSpeciality.setError("Speciality is missing");
                return false;
            }
            if (clinic.equals("") || clinic.equals(Const.SELECT) || selectedClinic == null) {
                Toast.makeText(this, "Clinic is not selected", Toast.LENGTH_SHORT).show();
                return false;
            }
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
        if (pass.equals("")) {
            etPass.setError("Please enter password for security");
            return false;
        }
        if (confPass.equals("")) {
            etConfPass.setError("Please retype your password");
            return false;
        }
        if (pass.length() < 6) {
            etPass.setError("Please enter a stronger password");
            return false;
        }
        if (!pass.equals(confPass)) {
            etConfPass.setError("Password didn't match");
            return false;
        }
        return true;
    }

    private void fetchClinics() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
        Document document = new Document().append("__userType", Const.USER_TYPE_CLINIC);
        RealmResultTask<MongoCursor<Document>> findTask = mongoCollection.find(document).iterator();
        findTask.getAsync(new App.Callback<MongoCursor<Document>>() {
            @Override
            public void onResult(App.Result<MongoCursor<Document>> result) {
                if (result.isSuccess()) {
                    completeClinicList.clear();
                    MongoCursor<Document> results = result.get();
                    while (results.hasNext()) {
                        Document doc = results.next();
                        MyUser myUser = MongoUtils.getInstance().documentToUser(doc);
                        completeClinicList.add(myUser);
                    }
                    resetClinicAdapter();
                } else {
                    Log.e(TAG, "Task error:" + result.getError().toString());
                }
            }
        });
    }

    private void resetClinicAdapter() {
        if (completeClinicList.size() <= 0) {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.template_spinner_pet_type, Const.getInstance().getListSelect());
            spinnerClinics.setAdapter(adapter);
        } else {
            ClinicSpinnerAdapter adapter = new ClinicSpinnerAdapter(this, completeClinicList);
            spinnerClinics.setAdapter(adapter);
        }
    }

    private void displaySelectedInfo() {
        String Data = "UserName:" + username + "\n" +
                "Email:" + email + "\n" +
                "DOB:" + dob + "\n" +
                "Type:" + type + "\n" +
                "City:" + city + "\n" +
                "District:" + district + "\n" +
                "Division:" + division + "\n" +
                "Country:" + country + "\n" +
                "Password:" + pass + "\n" +
                "Confirm Password:" + confPass + "\n" +
                "Speciality:" + speciality + "\n" +
                "Clinic:" + clinic;
        Log.i(TAG, Data);
    }

}