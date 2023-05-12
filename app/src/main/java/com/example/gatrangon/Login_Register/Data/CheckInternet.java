package com.example.gatrangon.Login_Register.Data;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gatrangon.Login_Register.RegisterActivity;

public class CheckInternet extends AppCompatActivity {
    Activity activity;
    public CheckInternet(Activity activity){
        this.activity = activity;
    }
    private boolean isConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();

        if (networkInfo != null) {
            if (networkInfo.isConnected()) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void Status(){
        if (isConnected())
            Toast.makeText(activity, "Đã kết nối", Toast.LENGTH_SHORT).show();

        else
            Toast.makeText(activity, "Không kết nối", Toast.LENGTH_SHORT).show();
    }
}
