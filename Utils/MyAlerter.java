package com.digitalworld.pets.Utils;

import android.app.Activity;
import android.view.View;

import com.digitalworld.pets.R;
import com.tapadoo.alerter.Alerter;

public class MyAlerter {
    private final String TAG = MyAlerter.class.getSimpleName();

    private static MyAlerter _INSTANCE;

    private MyAlerter() {
    }

    public static MyAlerter getInstance() {
        if (_INSTANCE == null) {
            _INSTANCE = new MyAlerter();
        }
        return _INSTANCE;
    }

    public void showAlert(Activity activity, String title, String msg, View.OnClickListener paramOnClickListener, int backgoundColor, int duration) {
        Alerter localAlerter = Alerter.create(activity)
                .setTitle(title)
                .setText(msg)
                .setBackgroundColorRes(backgoundColor)
                .setDuration(duration);
        if (paramOnClickListener != null) {
            localAlerter.setOnClickListener(paramOnClickListener).show();
            return;
        }
        localAlerter.show();
    }

    public void showModifiedAlert(Activity activity, String title, String msg) {
        Alerter localAlerter = Alerter.create(activity)
                .setTitle(title)
                .setText(msg)
                .setBackgroundColorRes(R.color.colorPrimary)
                .setDuration(3000);
        localAlerter.show();
    }

    public void somethingWrong(Activity activity) {
        showAlert(activity, "Error!", "Something went wrong. Please try again!", null, R.color.colorPrimary, 3000);
    }

    public void authenticationFailed(Activity activity) {
        showAlert(activity, "Failure", "Authentication failed!.", null, R.color.colorPrimary, 3000);
    }

    public void connectionError(Activity activity) {
        showAlert(activity, "Connectivity", "Please connect to internet and then try again!", null, R.color.colorPrimary, 3000);
    }

    public void notImplemented(Activity activity) {
        showAlert(activity, "Not implemented", "This feature is not implemented yet!", null, R.color.colorPrimary, 3000);
    }


    public void uploadYourPic(Activity activity) {
        showModifiedAlert(activity, "Profile picture", "Profile pic not uploaded");
    }

    public void accountError(Activity activity) {
        showModifiedAlert(activity, "Account error", "Error in account creation");
    }


}
