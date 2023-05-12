package com.example.gatrangon.Login_Register.Data.Firebase;


import static com.example.gatrangon.Login_Register.RegisterActivity.birthData;
import static com.example.gatrangon.Login_Register.RegisterActivity.nameData;
import static com.example.gatrangon.Login_Register.RegisterActivity.phoneData;
import static com.example.gatrangon.MainActivity.UIDUser;
import static com.example.gatrangon.MainActivity.birthday;
import static com.example.gatrangon.MainActivity.editBirth;
import static com.example.gatrangon.MainActivity.editName;
import static com.example.gatrangon.MainActivity.editPhone;
import static com.example.gatrangon.MainActivity.editSex;
import static com.example.gatrangon.MainActivity.name;
import static com.example.gatrangon.MainActivity.phone;
import static com.example.gatrangon.MainActivity.sex;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gatrangon.Login_Register.Data.Value.User;
import com.example.gatrangon.Login_Register.Data.Value.Utils;
import com.example.gatrangon.R;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseDBHelper extends AppCompatActivity {
    private static FirebaseDatabase database;
    public static DatabaseReference reference;
    private List<User> userList = new ArrayList<>();
    public static final String USERS = "Users";
    public static final String NAME = "name";
    public static final String BIRTHDAY = "birthday";
    public static final String EMAIL = "email";
    public static final String PHONE = "phone";
    public static final String SEX = "sex";


    public static String db_userName = "Users";
    public static String db_birthday = "";
    public static String db_phone = "";
    public static int db_sex;

    SharedPreferences.Editor editor;
    static String UID;

    public static User userData;

    public static User readData(Context context ,NavigationView navigationView) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE);
        UID = sharedPreferences.getString("UID", "");

        reference = FirebaseDatabase.getInstance().getReference().child(USERS).child(UID);

        if(!UID.equals("") && reference != null){

                reference.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        db_userName = dataSnapshot.child(NAME).getValue(String.class);
                        db_birthday = dataSnapshot.child(BIRTHDAY).getValue(String.class);
                        db_phone = dataSnapshot.child(PHONE).getValue(String.class);
                        try{
                            db_sex = dataSnapshot.child(SEX).getValue(int.class);
                        }
                        catch (Exception e){

                        }






                        View header = navigationView.getHeaderView(0);
                        header.findViewById(R.id.userName).setSelected(true);


                        name = header.findViewById(R.id.userName);
                        name.setText(db_userName);

                        UIDUser = header.findViewById(R.id.UID_User);
                        UIDUser.setText("UID: " +  UID);

                        phone = header.findViewById(R.id.phone);
                        phone.setText("Số điện thoại " + "\n" + db_phone);

                        birthday = header.findViewById(R.id.birthday);
                        birthday.setText("Ngày sinh " + "\n" +  db_birthday);

                        sex = header.findViewById(R.id.sex);

                        if(db_sex == 1)
                            sex.setText("Giới tính: Nam");
                        else
                            sex.setText("Giới tính: Nữ");
                        userData = new User( db_userName,db_sex,db_birthday,db_phone,"");
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        System.out.println("The read failed: " + databaseError.getCode());
                    }
                });


            }
        return new User(db_userName,db_sex,db_birthday,db_phone,"");


    }

    public static void editData(Context context){
        SharedPreferences sharedPreferences = context.getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE);
        UID = sharedPreferences.getString("UID", "");

        reference = FirebaseDatabase.getInstance().getReference().child(USERS).child(UID);

        if(confirmEdit()){
            reference.child(NAME).setValue(editName.getText().toString());
            reference.child(PHONE).setValue(editPhone.getText().toString());
            reference.child(BIRTHDAY).setValue(editBirth.getText().toString());

            if (editSex.getCheckedRadioButtonId() == R.id.choiceFemale) {
                reference.child(SEX).setValue(0);
            }
            else {
                reference.child(SEX).setValue(1);
            }
        }
    }


    private static boolean checkInfo(String Data, String category) {

        //Không có dữ liệu
        if (Data.isEmpty()) {
            switch (category) {

                //Họ và tên
                case "name":
                    nameData.setError("Hãy nhập Họ và tên");
                    return false;

                //Số điện thoại
                case "phone":
                    phoneData.setError("Hãy nhập Số điện thoại");
                    return false;
            }
        }

        //Ngày sinh
        if (Data == "Chọn ngày sinh" && category == "birthday") {
            birthData.setError("Hãy nhập Ngày sinh");
            return false;
        }

        //Còn lại -> Duyệt
        return true;
    }
    public static boolean confirmEdit() {
        return checkInfo(editName.toString(), "name") && checkInfo(editBirth.toString(), "birthday")
                && checkInfo(editPhone.toString(), "phone");
    }
}
