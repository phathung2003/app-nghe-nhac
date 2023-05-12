package com.example.gatrangon.Login_Register;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.gatrangon.R;

public class FinishRegisterActivity extends AppCompatActivity {
    Button returnData;
    TextView messageData, titleData;
    String title, message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finish_register);

        readData();

        title = getIntent().getStringExtra("title");
        message = getIntent().getStringExtra("message");
        titleData.setText(title);
        messageData.setText(message);

        if (title.equals("Đăng ký thất bại")) {
            returnData.setOnClickListener(view -> finish());
            returnData.setText("Quay lại");
        }
        else {
            returnData.setOnClickListener(view -> startActivity(new Intent(this, LoginActivity.class)));
            returnData.setText("Trở về trang đăng nhập");
        }


    }

    private void readData() {
        returnData = findViewById(R.id.backToLogin);
        messageData = findViewById(R.id.errorText);
        titleData = findViewById(R.id.reportHeader);
    }


}