package com.example.gatrangon.Login_Register;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.gatrangon.Login_Register.Data.CheckInternet;
import com.example.gatrangon.MainActivity;
import com.example.gatrangon.R;
import com.example.gatrangon.Login_Register.Data.Value.Utils;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    private Button loginData, registerData;
    private EditText userLoginData, passwordData;
    private TextView forgetPasswordData, errorData;
    private FirebaseAuth firebaseAuth;
    CheckInternet checkInternet;
    ProgressBar progressBarData;
    SharedPreferences.Editor editor;
    Animation topAnimation, bottomAnimation;
    ImageView border1,border2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        checkInternet = new CheckInternet(this);
        ReadData();

        errorData.setVisibility(View.GONE);
        progressBarData.setVisibility(View.GONE);

        topAnimation = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        bottomAnimation = AnimationUtils.loadAnimation(this, R.anim.bottom_animation);

        findViewById(R.id.topBorder).setAnimation(topAnimation);
        findViewById(R.id.bottomBorder).setAnimation(bottomAnimation);


        editor = getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE).edit();
        SharedPreferences sharedPreferences = this.getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE);
        String UID = sharedPreferences.getString("UID", "");

        if (UID.equals("")) {
            registerData.setOnClickListener(view -> startActivity(new Intent(this, RegisterActivity.class)));
            loginData.setOnClickListener(view -> Login());

            forgetPasswordData.setOnClickListener(view -> startActivity(new Intent(this, resetPasswordActivity.class)));
        } else {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
        }
    }


    public void ReadData() {
        loginData = findViewById(R.id.buttonLogin);
        registerData = findViewById(R.id.buttonRegister);

        userLoginData = findViewById(R.id.inputData);
        passwordData = findViewById(R.id.inputLoginPassword);

        forgetPasswordData = findViewById(R.id.forgetPassword);
        errorData = findViewById(R.id.errorLogin);

        firebaseAuth = FirebaseAuth.getInstance();

        progressBarData = findViewById(R.id.loginProgress);
    }

    public void Login() {
        //Lấy dữ liệu
        String login = userLoginData.getText().toString().trim();
        String password = passwordData.getText().toString().trim();


        //Kiểm tra dữ liệu

        if(userLoginData == null || login.equals("")){
            userLoginData.setError("Vui lòng nhập email");
        }
        if(passwordData == null || password.equals("")){
            passwordData.setError("Vui Lòng nhập mật khẩu");
        }
        else{
            errorData.setVisibility(View.GONE);
            progressBarData.setVisibility(View.VISIBLE);
            loginAccountInFirebase(login, password);
        }

    }

    private void loginAccountInFirebase(String email, String password) {

        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {

            //Đăng nhập thành công
            if (task.isSuccessful()) {
                System.out.println("Thành công");

                //Đã xác minh email
                if (firebaseAuth.getCurrentUser().isEmailVerified()) {
                    System.out.println("Xác minh email");


                    editor.putString("UID", "" + firebaseAuth.getCurrentUser().getUid());
                    editor.apply();

                    progressBarData.setVisibility(View.GONE);
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                }

                //Chưa xác minh email
                else {
                    System.out.println("Chưa xác minh email");
                    errorData.setVisibility(View.VISIBLE);
                    progressBarData.setVisibility(View.GONE);
                    errorData.setText("* Tài khoản chưa xác minh - Vui lòng kiểm tra email");
                }
            }

            //Đăng nhập thất bại
            else {
                System.out.println("Không đúng");
                errorData.setVisibility(View.VISIBLE);
                progressBarData.setVisibility(View.GONE);
                errorData.setText("* Email hoặc mật khẩu không đúng");
            }
        });
    }

}