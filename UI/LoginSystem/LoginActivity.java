package com.digitalworld.pets.UI.LoginSystem;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.digitalworld.pets.Constants.Const;
import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyUser;
import com.digitalworld.pets.R;
import com.digitalworld.pets.UI.Client.ClientPetsActivity;
import com.digitalworld.pets.UI.Clinic.MainClinicActivity;
import com.digitalworld.pets.UI.Doctor.MainDoctorActivity;
import com.digitalworld.pets.Utils.MongoUtils;
import com.digitalworld.pets.Utils.PasswordsUtils;
import com.digitalworld.pets.Utils.SaveUser;
import com.digitalworld.pets.Utils.Utils;

import org.bson.Document;

import io.realm.Realm;
import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.Credentials;
import io.realm.mongodb.User;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;

public class LoginActivity extends AppCompatActivity {
    private final String TAG = "LoginActivity";
    LinearLayout btnLogin;
    TextView tvSignUp;
    EditText etEmail, etPass;
    String email, pass;

    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        setting();

        Utils.getInstance().requestAllPermissions(this);

        checkForAlreadyLogin();

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                email = etEmail.getText().toString().trim();
                pass = etPass.getText().toString().trim();
                if (isValidInputData()) {
                    loginUser();
                }
            }
        });


        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, SignupActivity.class));
//                showPopupForSignupUnavailable();
            }
        });
    }

    private void initMongo() {
//        app.loginAsync(Credentials.emailPassword("jerry@khan.com", "123456"), new App.Callback<User>() {
//            @Override
//            public void onResult(App.Result<User> result) {
//                if (result.isSuccess()) {
//                    Toast.makeText(LoginActivity.this, "Logged in", Toast.LENGTH_SHORT).show();
//                } else {
//                    Toast.makeText(LoginActivity.this, "Something wrong", Toast.LENGTH_SHORT).show();
//                }
//            }
//        });
    }

    private void checkForAlreadyLogin() {
        MyUser myUser = SaveUser.getInstance(this).fetchUser();
        if (!myUser.getEmail().equals("") && !myUser.getName().equals("") && !myUser.getType().equals("")) {
            if (myUser.getType().equals(Const.USER_TYPE_DOCTOR)) {
                startActivity(new Intent(LoginActivity.this, MainDoctorActivity.class));
                finish();
            } else if (myUser.getType().equals(Const.USER_TYPE_CLIENT)) {
                startActivity(new Intent(LoginActivity.this, ClientPetsActivity.class));
                finish();
            } else if (myUser.getType().equals(Const.USER_TYPE_CLINIC)) {
                startActivity(new Intent(LoginActivity.this, MainClinicActivity.class));
                finish();
            }
        }
    }

    private void loginUser() {
        progressDialog.show();
        App app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        app.loginAsync(Credentials.anonymous(), new App.Callback<User>() {
            @Override
            public void onResult(App.Result<User> result) {
                if (result.isSuccess()) {
                    MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
                    MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
                    MongoCollection<Document> mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
                    Document document = new Document().append("email", email).append("password", pass);
//                    Document document = new Document().append("email", email);
                    mongoCollection.findOne(document).getAsync(new App.Callback<Document>() {
                        @Override
                        public void onResult(App.Result<Document> result) {
                            if (result.isSuccess()) {
                                try {
                                    Document doc = result.get();
                                    Log.i(TAG, "Result:" + result.toString());
                                    MyUser myUser = MongoUtils.getInstance().documentToUser(doc);

//                                    if (PasswordsUtils.isExpectedPassword(pass.toCharArray(), myUser.getSalt().getBytes(), myUser.getHash().getBytes())) {
//                                        Toast.makeText(LoginActivity.this, "Correct", Toast.LENGTH_SHORT).show();
//                                    } else {
//                                        Toast.makeText(LoginActivity.this, "Not Correct", Toast.LENGTH_SHORT).show();
//                                        return;
//                                    }

                                    if (myUser.getUID().equals("") || myUser.getEmail().equals("")
                                            || myUser.getName().equals("") || myUser.getType().equals("")) {
                                        Toast.makeText(LoginActivity.this, "Email or password is incorrect!", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    progressDialog.dismiss();

                                    if (myUser.getType().equals(Const.USER_TYPE_DOCTOR)) {
                                        SaveUser.getInstance(LoginActivity.this).save(myUser);
                                        startActivity(new Intent(LoginActivity.this, MainDoctorActivity.class));
                                        finish();
                                    } else if (myUser.getType().equals(Const.USER_TYPE_CLIENT)) {
                                        SaveUser.getInstance(LoginActivity.this).save(myUser);
                                        startActivity(new Intent(LoginActivity.this, ClientPetsActivity.class));
                                        finish();
                                    } else if (myUser.getType().equals(Const.USER_TYPE_CLINIC)) {
                                        SaveUser.getInstance(LoginActivity.this).save(myUser);
                                        startActivity(new Intent(LoginActivity.this, MainClinicActivity.class));
                                        finish();
                                    }
                                } catch (Exception e) {
                                    progressDialog.dismiss();
                                    e.printStackTrace();
                                    Toast.makeText(LoginActivity.this, "Email or password is incorrect!", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(LoginActivity.this, "Something went wrong!!", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(LoginActivity.this, "Something wrong!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    private void setting() {
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tv_createAccount);
        etEmail = findViewById(R.id.et_login_email);
        etPass = findViewById(R.id.et_login_password);
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Log In");
        progressDialog.setMessage("You account is being login. please wait...");
    }

    private boolean isValidInputData() {
        if (email.equals("")) {
            etEmail.setError("Please enter your email");
            return false;
        }
        if (pass.equals("")) {
            etPass.setError("Please enter your password");
            return false;
        }
        return true;
    }

    public void showPopupForSignupUnavailable() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.popup_signup_unavailable);
        dialog.setCancelable(true);
        TextView tvHeading = dialog.findViewById(R.id.tv_popup_heading);
        TextView tvBody = dialog.findViewById(R.id.tv_popup_body);
        TextView tvButtonText = dialog.findViewById(R.id.tv_popup_button_text);
        LinearLayout LLAccept = dialog.findViewById(R.id.LL_popup_accept);
        TextView tvClose = dialog.findViewById(R.id.tv_popup_close);

        tvClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        LLAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
    }
}