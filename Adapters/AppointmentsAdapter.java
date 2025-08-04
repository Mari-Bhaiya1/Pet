package com.digitalworld.pets.Adapters;

import android.content.Context;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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

public class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.MyViewHolder> {
    private final String TAG = AppointmentsAdapter.class.getSimpleName();
    Context context;
    List<MyAppointment> myAppointmentList;

    App app;
    MongoCollection<Document> mongoCollection;

    public AppointmentsAdapter(Context context, List<MyAppointment> myPetList) {
        this.context = context;
        this.myAppointmentList = myPetList;
        this.app = new App(new AppConfiguration.Builder(ConstMongo.APP_ID).build());
        MongoClient mongoClient = app.currentUser().getMongoClient(ConstMongo.MONGO_CLIENT);
        MongoDatabase mongoDB = mongoClient.getDatabase(ConstMongo.DB_VSODS);
        this.mongoCollection = mongoDB.getCollection(ConstMongo.COLLECTION_USERS);
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(context).inflate(R.layout.temp_appointments, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentsAdapter.MyViewHolder holder, int position) {
        MyAppointment currentData = myAppointmentList.get(position);
//        holder.tvDoctor.setText(currentData.getDoctor());
        setDoctorName(currentData,holder);

        Long d = Date.parse(currentData.getAppointmentTime());
        DateFormat dateFormat = new DateFormat();
        String dd = dateFormat.format("yyyy-MM-dd hh:mm:ss aa", new Date(d)).toString();

        holder.tvTime.setText(dd);


        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Toast.makeText(context, "Not implemented", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setDoctorName(MyAppointment myAppointment, MyViewHolder holder) {
        Document document = new Document().append("_id", new ObjectId(myAppointment.getDoctor()));
        mongoCollection.findOne(document).getAsync(new App.Callback<Document>() {
            @Override
            public void onResult(App.Result<Document> result) {
                if (result.isSuccess()) {
                    try {
                        Document doc = result.get();
                        if (doc.containsKey("name")) {
                            String name = doc.getString("name");
                            holder.tvDoctor.setText(name);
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
        TextView tvDoctor, tvTime;
        CardView card;

        public MyViewHolder(View v) {
            super(v);
            tvDoctor = v.findViewById(R.id.tv_temp_app_doctor);
            tvTime = v.findViewById(R.id.tv_temp_app_time);
            card = v.findViewById(R.id.card);
        }
    }
}
