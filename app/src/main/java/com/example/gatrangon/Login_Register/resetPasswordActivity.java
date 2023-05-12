package com.example.gatrangon.Login_Register;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.gatrangon.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class resetPasswordActivity extends AppCompatActivity {
    private EditText emailData;
    private Button confirmData;
    private ImageView backData;
    private FirebaseAuth firebaseAuth;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        readData();

        backData.setOnClickListener(view -> startActivity(new Intent(this, LoginActivity.class)));
        confirmData.setOnClickListener(view -> resetPassword());
    }

    private void readData() {
        emailData = findViewById(R.id.resetEmail);

        backData = findViewById(R.id.buttonResetBack);
        confirmData = findViewById(R.id.resetConfirm);



        firebaseAuth = FirebaseAuth.getInstance();
    }

    private void resetPassword() {
        email = emailData.getText().toString().trim();
        if(!email.isEmpty()){
            firebaseAuth.sendPasswordResetEmail(email).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if(task.isSuccessful()){
                        Toast.makeText(getBaseContext(),"Hãy kiểm tra email của bạn",Toast.LENGTH_SHORT).show();
                    }
                    else
                        Toast.makeText(getBaseContext(),"Tài khoản không tồn tại",Toast.LENGTH_SHORT).show();
                }
            });
            finish();
        }
        else
            emailData.setError("Vui lòng nhập email");

    }
}