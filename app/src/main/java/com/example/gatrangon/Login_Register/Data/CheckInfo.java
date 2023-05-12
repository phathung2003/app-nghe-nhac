package com.example.gatrangon.Login_Register.Data;

import static com.example.gatrangon.Login_Register.RegisterActivity.birthData;
import static com.example.gatrangon.Login_Register.RegisterActivity.emailData;
import static com.example.gatrangon.Login_Register.RegisterActivity.nameData;
import static com.example.gatrangon.Login_Register.RegisterActivity.passwordData;
import static com.example.gatrangon.Login_Register.RegisterActivity.phoneData;
import static com.example.gatrangon.Login_Register.RegisterActivity.progressBar;
import static com.example.gatrangon.Login_Register.RegisterActivity.repasswordData;
import static com.example.gatrangon.Login_Register.RegisterActivity.sexData;

import android.content.Context;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gatrangon.Login_Register.Data.Firebase.CreateAccount;
import com.example.gatrangon.R;

public class CheckInfo  extends AppCompatActivity {

    public static String name, birthday, phone,email,password,repassword;
    public static int sex;

    public CheckInfo(){


    }

    public void readData(){
        name = nameData.getText().toString().trim();
        birthday = birthData.getText().toString().trim();
        phone = phoneData.getText().toString().trim();
        email = emailData.getText().toString().trim();
        password = passwordData.getText().toString().trim();
        repassword = repasswordData.getText().toString().trim();

        //Sex = 1: Nam || Sex = 0: Nữ
        sex = 1;
        if (sexData.getCheckedRadioButtonId() == R.id.choiceFemale) {
            sex = 0;
        }
    }


    //Kiểm tra password
    private boolean checkPassword(String password, String repassword) {

        //Không có mật khẩu
        if (password.isEmpty()) {
            passwordData.setError("Hãy nhập Mật khẩu");
            progressBar.setVisibility(View.GONE);
            return false;
        }

        //Độ dài mật khẩu < 8 kí tự
        if (password.length() < 8) {
            passwordData.setError("Mật khẩu phải từ 8 ký tự trở lên");
            progressBar.setVisibility(View.GONE);
            return false;
        }

        //Không trùng với Nhập lại mật khẩu
        if (!password.equals(repassword)) {
            repasswordData.setError("Mật khẩu nhập lại không khớp");
            progressBar.setVisibility(View.GONE);
            return false;
        }

        //Còn lại -> Duyệt
        return true;
    }

    //Kiểm tra email
    private boolean checkEmail(String email) {

        //Không có dữ liệu
        if (email.isEmpty()) {
            emailData.setError("Hãy nhập Email");
            progressBar.setVisibility(View.GONE);
            return false;
        }

        //Kiểm tra kiểu email không hợp lệ
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailData.setError("Email không hợp lệ");
            progressBar.setVisibility(View.GONE);
            return false;
        }

        //Còn lại --> Duyệt
        return true;
    }

    //Kiểm tra thông tin còn lại
    private boolean checkInfo(String Data, String category) {

        //Không có dữ liệu
        if (Data.isEmpty()) {
            switch (category) {

                //Họ và tên
                case "name":
                    nameData.setError("Hãy nhập Họ và tên");
                    progressBar.setVisibility(View.GONE);
                    return false;

                //Số điện thoại
                case "phone":
                    phoneData.setError("Hãy nhập Số điện thoại");
                    progressBar.setVisibility(View.GONE);
                    return false;
            }
        }

        //Ngày sinh
        if (Data == "Chọn ngày sinh" && category == "birthday") {
            birthData.setError("Hãy nhập Ngày sinh");
            progressBar.setVisibility(View.GONE);
            return false;
        }

        //Còn lại -> Duyệt
        return true;
    }

    //Kiểm tra toàn bộ
    private boolean confirmAll() {

        return checkInfo(name, "name") && checkInfo(birthday, "birthday")
                && checkInfo(phone, "phone")
                && checkEmail(email) && checkPassword(password, repassword);
    }



    public void CheckData(Context context) {
        progressBar.setVisibility(View.VISIBLE);
        readData();
        boolean confirm = confirmAll();


        //Nếu được duyệt
        if (confirm) {
            CreateAccount account = new CreateAccount();
            account.createAccountInFirebase(context);
        }
        progressBar.setVisibility(View.GONE);
    }

}
