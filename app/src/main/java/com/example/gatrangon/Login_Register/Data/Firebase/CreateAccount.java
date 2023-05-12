package com.example.gatrangon.Login_Register.Data.Firebase;

import static com.example.gatrangon.Login_Register.Data.CheckInfo.birthday;
import static com.example.gatrangon.Login_Register.Data.CheckInfo.email;
import static com.example.gatrangon.Login_Register.Data.CheckInfo.name;
import static com.example.gatrangon.Login_Register.Data.CheckInfo.password;
import static com.example.gatrangon.Login_Register.Data.CheckInfo.phone;
import static com.example.gatrangon.Login_Register.Data.CheckInfo.sex;
import static com.example.gatrangon.Login_Register.RegisterActivity.emailData;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gatrangon.Login_Register.FinishRegisterActivity;
import com.example.gatrangon.Login_Register.Data.Value.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class CreateAccount extends AppCompatActivity{

    private FirebaseAuth firebaseAuth;
    public CreateAccount(){
        firebaseAuth = FirebaseAuth.getInstance();
    }

    //Tạo account trong Firebase
    public void createAccountInFirebase(Context context) {
        Intent intent = new Intent(context, FinishRegisterActivity.class);

        //Xét tài khoản tồn tại hay không
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null && email.equals(currentUser.getEmail()))
            emailData.setError("Tài khoản tồn tại");
        else
        {
            //Tiến hành tạo tài khoản
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {

                            //Tạo tài khoản thành công
                            if (task.isSuccessful()) {

                                //Gửi thư xác nhâ
                                firebaseAuth.getCurrentUser().sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if(task.isSuccessful())
                                        {
                                            System.out.println("Giử thư xác thực thành công");

                                            intent.putExtra("title","Đăng ký thành công");
                                            intent.putExtra("message","Đăng ký thành công" + "\n" + "Xin vui lòng kiểm tra email để xác nhận tài khoản");
                                            context.startActivity(intent);
                                        }
                                        else{
                                            intent.putExtra("title","Đăng ký thất bại");
                                            intent.putExtra("message","Giử thư xác nhận thất bại" + "\n" + "Vui lòng thử lại sau");
                                            context.startActivity(intent);
                                        }
                                    }
                                });

                                //Lưu thông tin người dùng
                                User user = new User(name,sex,birthday,phone,email);
                                FirebaseDatabase.getInstance()
                                        .getReference("Users").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).setValue(user)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override

                                            //Lưu thông tin người dùng thất bại
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if(!task.isSuccessful())
                                                {
                                                    System.out.println("Lỗi lưu dữ liệu trên database");

                                                    intent.putExtra("title","Đăng ký thất bại");
                                                    intent.putExtra("message","Cập nhật thông tin bị lỗi" + "\n" + "Xin hãy chỉnh sửa lại sau");
                                                    context.startActivity(intent);
                                                }
                                                System.out.println("Lưu thành thông trên database");
                                            }
                                        });



                            }

                            //Tạo tài khoản thất bại
                            else {
                                intent.putExtra("title","Đăng ký thất bại");
                                intent.putExtra("message","Tài khoản đã tồn tại!");
                                context.startActivity(intent);
                            }
                        }
                    });
        }
    }
}
