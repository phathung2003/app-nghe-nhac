package com.example.gatrangon.Login_Register;


import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;

import com.example.gatrangon.Login_Register.Data.CheckInfo;
import com.example.gatrangon.Login_Register.Data.CheckInternet;
import com.example.gatrangon.R;

import java.util.Calendar;

public class RegisterActivity extends AppCompatActivity {
    public static EditText nameData, phoneData, emailData, passwordData, repasswordData;
    public static RadioGroup sexData;
    public static Button registerData, birthData;
    public static ProgressBar progressBar;

    private ImageView backData;
    private CheckInfo checkInfo;
    private CheckInternet internet;
    //Chọn ngày
    DatePickerDialog datePickerDialog;
    CheckInternet checkInternet;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        //Kiểm tra tình trạng internet
        checkInternet = new CheckInternet(this);
        checkInternet.Status();

        //Đọc dữ liệu
        ReadData();

        //Trở về trang đăng nhập
        backData.setOnClickListener(view -> finish());

        //Tiến hành đăng ký
        registerData.setOnClickListener(view -> checkInfo.CheckData(RegisterActivity.this));
    }

    //Đọc dữ liệu
    private void ReadData() {

        //Thông tin đăng ký
        nameData = findViewById(R.id.inputName);
        phoneData = findViewById(R.id.inputPhone);
        emailData = findViewById(R.id.inputEmail);
        passwordData = findViewById(R.id.inputRegisterPassword);
        repasswordData = findViewById(R.id.inputRePassword);

        sexData = findViewById(R.id.groupSex);
        progressBar = findViewById(R.id.process);

        //Các nút
        backData = findViewById(R.id.buttonRegisterBack);
        registerData = findViewById(R.id.buttonRegisterConfirm);

        DateSetting();
        birthData = findViewById(R.id.inputBirthday);
        birthData.setText("Chọn ngày sinh");

        //Hướng đối tượng
        internet = new CheckInternet(RegisterActivity.this);
        checkInfo = new CheckInfo();
    }

    //Hàm xử lý ngày tháng
    public void DateSetting() {
        DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int day) {

                //Xuất ngày tháng ra màn hình
                String date = String.format("%02d / %02d / %d", day, month + 1, year);
                birthData.setText(date);
            }
        };

        //Hiện - Ghi nhận lịch
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH);
        int year = calendar.get(Calendar.YEAR);

        int style = AlertDialog.THEME_HOLO_LIGHT;
        datePickerDialog = new DatePickerDialog(this, style, dateSetListener, year, month, day);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
    }

    //Kế thừa android:onClick="openDateChoice"
    public void openDateChoice(View view) {
        datePickerDialog.show();
    }
}