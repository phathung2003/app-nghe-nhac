package com.example.gatrangon.Login_Register.Data.Value;

import android.content.Context;
import android.widget.Toast;

public class User {
    public String name,birthday,phone,email;
    public int sex;
    public String message;

    public static void showToast(Context context, String message){
        Toast.makeText(context, "message", Toast.LENGTH_SHORT).show();
    }

    public User(){}
    public User(String name, int sex, String birthday, String phone, String email){
        this.name = name;
        this.birthday = birthday;
        this.phone = phone;
        this.email = email;
        this.sex = sex;
    }

    public String message() {
        return message;
    }

    public void setData(String message) {
        this.message = message;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
