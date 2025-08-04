package com.digitalworld.pets.Adapters;

import android.content.Context;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalworld.pets.Constants.ConstMongo;
import com.digitalworld.pets.Models.MyAppointment;
import com.digitalworld.pets.R;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;

import io.realm.mongodb.App;
import io.realm.mongodb.AppConfiguration;
import io.realm.mongodb.mongo.MongoClient;
import io.realm.mongodb.mongo.MongoCollection;
import io.realm.mongodb.mongo.MongoDatabase;

public class AppointmentsDoctorAdapter extends RecyclerView.Adapter<AppointmentsDoctorAdapter.MyViewHolder> {
    private final String TAG = AppointmentsDoctorAdapter.class.getSimpleName();
    Context context;
    List<MyAppointment> myAppointmentList;

    App app;
    MongoCollection<Document> mongoCollectionUser, mongoCollectionPets;

    public AppointmentsDoctorAdapter(Context context, List<MyAppointment> myPetList) {
        this.context = context;
        this.myAppointmentList = myPetList;
        this.app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        this.mongoCollectionUser = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
        this.mongoCollectionPets = mongoDB.getCollection(ConstMongo.COLLECTION_PETS);
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(context).inflate(R.layout.temp_appointments_doctor, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentsDoctorAdapter.MyViewHolder holder, int position) {
        MyAppointment currentData = myAppointmentList.get(position);
        setPetDetails(currentData, holder);

        Long d = Date.parse(currentData.getAppointmentTime());
        DateFormat dateFormat = new DateFormat();
        String dd = dateFormat.format("yyyy-MM-dd hh:mm:ss aa", new Date(d)).toString();
        holder.tvTime.setText(dd);


    }

    private void setPetDetails(MyAppointment myAppointment, MyViewHolder holder) {
        Document document = new Document().append("_id", new ObjectId(myAppointment.getPet()));
        mongoCollectionPets.findOne(document).getAsync(new App.Callback<Document>() {
            @Override
            public void onResult(App.Result<Document> result) {
                if (result.isSuccess()) {
                    try {
                        Document doc = result.get();
                        if (doc.containsKey("name")) {
                            String name = doc.getString("name");
                            holder.tvPetName.setText(name);
                        }

                        if (doc.containsKey("breed")) {
                            String breed = doc.getString("breed");
                            holder.tvBreed.setText("Breed:" + breed);
                        }

                        if (doc.containsKey("type")) {
                            String type = doc.getString("type");
                            holder.tvPetType.setText("(" + type + ")");
                        }

                        if (doc.containsKey("owner")) {
                            ObjectId ownerID = doc.getObjectId("owner");
                            setOwnerDetail(ownerID, holder);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Log.e(TAG, "Error:" + result.getError().toString());
                }
            }
        });
    }

    private void setOwnerDetail(ObjectId ownerID, MyViewHolder holder) {
        Document document = new Document().append("_id", ownerID);
        mongoCollectionUser.findOne(document).getAsync(new App.Callback<Document>() {
            @Override
            public void onResult(App.Result<Document> result) {
                if (result.isSuccess()) {
                    try {
                        Document doc = result.get();
                        if (doc.containsKey("name")) {
                            String name = doc.getString("name");
                            holder.tvOwner.setText("Owner:"+name);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Log.e(TAG, "Error:" + result.getError().toString());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return myAppointmentList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvPetName, tvPetType, tvBreed, tvOwner, tvTime;
        CardView card;

        public MyViewHolder(View v) {
            super(v);







            tvPetName = v.findViewById(R.id.tv_temp_app_name);
            tvPetType = v.findViewById(R.id.tv_temp_app_type);
            tvBreed = v.findViewById(R.id.tv_temp_app_breed);
            tvOwner = v.findViewById(R.id.tv_temp_app_owner);
            tvTime = v.findViewById(R.id.tv_temp_app_time);
            card = v.findViewById(R.id.card);
        }
    }
}
