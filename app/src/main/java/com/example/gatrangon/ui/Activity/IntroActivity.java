package com.example.gatrangon.ui.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gatrangon.Login_Register.Data.Value.Utils;
import com.example.gatrangon.MainActivity;
import com.example.gatrangon.R;


public class IntroActivity extends AppCompatActivity {
    Animation topAnimation, bottomAnimation;
    ImageView logo,picture1,picture2;
    TextView title1, title2;
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = this.getSharedPreferences(Utils.SHARE_PREFERENCES_APP, MODE_PRIVATE);
        String welcome = sharedPreferences.getString("Welcome", "true");

        //Full màn hình
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_intro);

        topAnimation = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        bottomAnimation = AnimationUtils.loadAnimation(this, R.anim.bottom_animation);

        logo = findViewById(R.id.logoIntro);
        picture1=findViewById(R.id.picture1Intro);
        picture2=findViewById(R.id.picture2Intro);

        title1 = findViewById(R.id.title1Intro);
        title2 = findViewById(R.id.title2Intro);

        logo.setAnimation(topAnimation);
        picture1.setAnimation(topAnimation);

        title1.setAnimation(bottomAnimation);
        title2.setAnimation(bottomAnimation);
        picture2.setAnimation(bottomAnimation);

        new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent;
                        if(welcome.equals("true")){
                            intent = new Intent(IntroActivity.this, WelcomeActivity.class);
                        }
                        else {
                            intent = new Intent(IntroActivity.this, MainActivity.class);
                        }

                        startActivity(intent);
                        finish();
                    }
                },2000
        );
    }
}
