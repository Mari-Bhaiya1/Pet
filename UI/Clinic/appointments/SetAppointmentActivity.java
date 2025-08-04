package com.digitalworld.pets.UI.Clinic.appointments;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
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
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.digitalworld.pets.Adapters.SpinnerAdapters.DoctorSpinnerAdapter;
import com.digitalworld.pets.Adapters.SpinnerAdapters.PetsSpinnerAdapter;
import com.digitalworld.pets.Constants.Const;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyPet;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.Utils.AppointmentUtils;
import com.digitalworld.pets.Utils.MongoUtils;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import io.realm.Realm;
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

public class SetAppointmentActivity extends AppCompatActivity {
    private final String TAG = SetAppointmentActivity.class.getSimpleName();
    RelativeLayout RL_setAppointment;
    EditText etTime;
    String doctor, pet, selectTime;
    ProgressDialog progressDialog;

    Spinner spinnerPets, spinnerDoctors;
    MyPet selectedPet;
    MyUser selectedDoctor;
    Date selectedDate;

    List<MyPet> petList;
    List<MyUser> doctorList;
    List<MyUser> completeDoctorList;

    final Calendar myCalendar = Calendar.getInstance();
    DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

        @Override
        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            selectedDate = myCalendar.getTime();
            new TimePickerDialog(SetAppointmentActivity.this,
                    time,
                    myCalendar.get(Calendar.HOUR_OF_DAY),
                    myCalendar.get(Calendar.MINUTE),
                    true)
                    .show();
        }
    };

    TimePickerDialog.OnTimeSetListener time = new TimePickerDialog.OnTimeSetListener() {
        @Override
        public void onTimeSet(TimePicker timePicker, int i, int i1) {
            myCalendar.set(Calendar.HOUR_OF_DAY, i);
            myCalendar.set(Calendar.MINUTE, i1);
            selectedDate = myCalendar.getTime();
            DateFormat dateFormat = new DateFormat();
//            String dd = dateFormat.format("yyyy-MM-dd", selectedDate).toString();
            String dd = dateFormat.format("yyyy-MM-dd hh:mm aa", selectedDate).toString();
            etTime.setText(dd);
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_appointment);
        Realm.init(this);
        setting();
        listeners();

        fetchPets();
        fetchDoctors();
    }

    private void listeners() {
        RL_setAppointment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isValidInputData()) {
                    printData();
                    setAppointment();
                }
            }
        });

        spinnerPets.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                pet = ((TextView) view).getText().toString();
                if (!pet.equals(Const.SELECT)) {
                    selectedPet = petList.get(i);
                    doctorList = AppointmentUtils.getInstance().getNearestDoctors(selectedPet, completeDoctorList);
                    resetDoctorAdapter();
                } else {
                    selectedPet = null;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        spinnerDoctors.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                doctor = ((TextView) view).getText().toString();
                if (!doctor.equals(Const.SELECT)) {
                    selectedDoctor = doctorList.get(i);
                } else {
                    selectedDoctor = null;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        etTime.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    new DatePickerDialog(SetAppointmentActivity.this,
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

    private void printData() {
        String data = "Pet:" + selectedPet.getName() + " :: Type:" + selectedPet.getType() + " :: DOB:" + selectedPet.getDob() + "\n" +
                "Doctor:" + selectedDoctor.getName() + "\n" +
                "Time:" + selectTime;
        Log.i(TAG, data);
    }

    private void fetchPets() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_PETS);
        RealmResultTask<MongoCursor<Document>> findTask = mongoCollection.find().iterator();
        findTask.getAsync(new App.Callback<MongoCursor<Document>>() {
            @Override
            public void onResult(App.Result<MongoCursor<Document>> result) {
                if (result.isSuccess()) {
                    petList.clear();
                    MongoCursor<Document> results = result.get();
                    while (results.hasNext()) {
                        Document currDoc = results.next();
                        MyPet p = MongoUtils.getInstance().documentToPet(currDoc);
                        petList.add(p);
                    }
                    Log.i(TAG, "Total Pets found:" + petList.size());
                    resetPetAdapter();
                } else {
                    Log.e(TAG, "Task error:" + result.getError().toString());
                }
            }
        });
    }

    private void fetchDoctors() {
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
        Document document = new Document().append("__userType", Const.USER_TYPE_DOCTOR);
        RealmResultTask<MongoCursor<Document>> findTask = mongoCollection.find(document).iterator();
        findTask.getAsync(new App.Callback<MongoCursor<Document>>() {
            @Override
            public void onResult(App.Result<MongoCursor<Document>> result) {
                if (result.isSuccess()) {
                    completeDoctorList.clear();
                    MongoCursor<Document> results = result.get();
                    while (results.hasNext()) {
                        Document doc = results.next();
                        MyUser myUser = MongoUtils.getInstance().documentToUser(doc);
                        completeDoctorList.add(myUser);
                    }
                    doctorList = AppointmentUtils.getInstance().getNearestDoctors(selectedPet, completeDoctorList);
                    resetDoctorAdapter();
                } else {
                    Log.e(TAG, "Task error:" + result.getError().toString());
                }
            }
        });
    }

    private void setAppointment() {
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
                        Toast.makeText(SetAppointmentActivity.this, "Something wrong in authentication!", Toast.LENGTH_SHORT).show();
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
        MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_APPOINTMENTS);
        Date currentDate = Calendar.getInstance().getTime();
        Document document = new Document()
                .append("appointmentTime", selectedDate)
                .append("doctor", new ObjectId(selectedDoctor.getUID()))
                .append("pet", new ObjectId(selectedPet.getPID()))
                .append("createdAt", currentDate)
                .append("updatedAt", currentDate);
        mongoCollection.insertOne(document).getAsync(new App.Callback<InsertOneResult>() {
            @Override
            public void onResult(App.Result<InsertOneResult> result) {
                progressDialog.dismiss();
                if (result.isSuccess()) {
                    Toast.makeText(SetAppointmentActivity.this, "Appointment Set!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(SetAppointmentActivity.this, "Something went wrong!", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, result.getError().toString());
                }
            }
        });
    }

    private void setting() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Appointment");
        progressDialog.setMessage("Appointment is setting. Please wait...");

        RL_setAppointment = findViewById(R.id.btnSetAppointment);
        etTime = findViewById(R.id.et_set_ap_time);

        spinnerDoctors = findViewById(R.id.spnr_set_ap_doctor);
        spinnerPets = findViewById(R.id.spnr_set_ap_pet);

        petList = new ArrayList<>();
        doctorList = new ArrayList<>();
        completeDoctorList = new ArrayList<>();
        resetDoctorAdapter();
        resetPetAdapter();
    }

    private void resetDoctorAdapter() {
        if (doctorList.size() <= 0) {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.template_spinner_pet_type, Const.getInstance().getListSelect());
            spinnerDoctors.setAdapter(adapter);
        } else {
            DoctorSpinnerAdapter adapter = new DoctorSpinnerAdapter(this, doctorList);
            spinnerDoctors.setAdapter(adapter);
        }


    }

    private void resetPetAdapter() {
        Log.i(TAG, "Resetting pets adapter::List size:" + petList.size());
        if (petList.size() <= 0) {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.template_spinner_pet_type, Const.getInstance().getListSelect());
            spinnerPets.setAdapter(adapter);
        } else {
            PetsSpinnerAdapter adapter = new PetsSpinnerAdapter(this, petList);
            spinnerPets.setAdapter(adapter);
        }
    }

    private boolean isValidInputData() {
        selectTime = etTime.getText().toString();
        if (pet.equals("") || pet.equals(Const.SELECT)) {
            Toast.makeText(this, "Please select Pet", Toast.LENGTH_SHORT).show();
            return false;
        } else if (doctor.equals("") || doctor.equals(Const.SELECT)) {
            Toast.makeText(this, "Please select doctor", Toast.LENGTH_SHORT).show();
            return false;
        } else if (selectTime.equals("")) {
            Toast.makeText(this, "Appointment time is missing!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

}