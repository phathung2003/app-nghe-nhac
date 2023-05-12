package com.example.gatrangon;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;

import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION;


import static com.example.gatrangon.Login_Register.Data.Firebase.FirebaseDBHelper.editData;
import static com.example.gatrangon.Login_Register.Data.Firebase.FirebaseDBHelper.userData;


import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.ARTIST_NAME;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.MUSIC_FILE;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.MUSIC_LAST_PLAYED;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.SHOW_MINI_PLAYER;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.SONG_NAME;
import static com.example.gatrangon.ui.Fragment.DownloadFragment.webView;
import static com.example.gatrangon.ui.Activity.PlayerActivity.musicService;
import static com.example.gatrangon.ui.Fragment.nowPlayingBottomFragment.PATH_TO_FRAGMENT;
import static com.example.gatrangon.ui.Fragment.nowPlayingBottomFragment.TITLE_TO_FRAGMENT;
import static com.example.gatrangon.ui.Fragment.nowPlayingBottomFragment.ARTIST_TO_FRAGMENT;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gatrangon.Login_Register.Data.Firebase.FirebaseDBHelper;
import com.example.gatrangon.ui.MusicList.LoadMusicFile;
import com.example.gatrangon.Login_Register.Data.SQLite.MusicDBHelper;
import com.example.gatrangon.Login_Register.Data.SQLite.MusicDataQuery;
import com.example.gatrangon.Login_Register.Data.Value.User;
import com.example.gatrangon.Login_Register.Data.Value.Utils;
import com.example.gatrangon.Login_Register.LoginActivity;
import com.example.gatrangon.Login_Register.RegisterActivity;
import com.example.gatrangon.ui.Fragment.AlbumFragment;
import com.example.gatrangon.ui.Fragment.DownloadFragment;
import com.example.gatrangon.ui.Fragment.FavoriteFragment;
import com.example.gatrangon.ui.Fragment.HomeFragment;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.ui.Activity.PlayerActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    BottomNavigationView bottomNavigationView;
    private static final int REQUEST_CODE = 100;
    public static ArrayList<Music> musicFile;
    public static ArrayList<Music> favoriteFile;
    public static ArrayList<Music> albumFile = new ArrayList<>();
    public static boolean shuffleOnOff = false, repeatOnOff = false;

    //Drawer Data
    public static TextView name, phone, sex, birthday, UIDUser;

    //Drawer Edit Data
    public static EditText editName, editPhone;
    public static Button editBirth;
    public static RadioGroup editSex;

    SearchView searchData;
    private Toolbar toolbar;
    SharedPreferences.Editor editor;
    public static String currentPage = "SongList";
    public static String UID, Email;
    MusicDBHelper musicDBHelper;
    MusicDataQuery musicDataQuery;
    FrameLayout minimizeData;
    private NavigationView navigationView;
    private DrawerLayout drawerLayout;
    public static View header;
    View view;
    User data;
    CircleImageView avatar;

    //HashMap
    public static Map<Integer, Music> musicMap;
    public static ImageView editDrawer;
    public static DatePickerDialog datePickerDialog;
    public static boolean firstTime = true;
    public static boolean reload = false;
    public static boolean stop_refress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SharedPreferences sharedPreferences = this.getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE);
        UID = sharedPreferences.getString("UID", "");

        //Cấp quyền
        permission();

        readData();
        menuStart();

        // Default Fragment
        defaultFragment();

        StartUp();

        if (!UID.equals("")) {
            favoriteFile = MusicDataQuery.getAll(this);
        }
    }

    private void permission() {
        if (checkPermission() && ContextCompat.checkSelfPermission(this, RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED ) {
            Log.d("Permission", "onClick: Permissions already granted");
            LoadMusicFile.getAllAudio(this, musicMap);

        } else {
            ActivityCompat.requestPermissions(this, new String[]{RECORD_AUDIO}, REQUEST_CODE);
            Log.d("Permission", "onClick: Permissions denied");
            requestPermission();
        }
    }

    private void readData() {
        if (firstTime) {
            musicMap = new HashMap<>();
            LoadMusicFile.getAllAudio(this, musicMap);
            musicFile = LoadMusicFile.getSort(this,musicMap);
            firstTime = false;
        }
        if (reload) {
            musicFile = LoadMusicFile.getSort(this, musicMap);
        } else {

        }


        drawerLayout = findViewById(R.id.drawer_layout);
        //        SharedPreferences sharedPreferences = this.getSharedPreferences(Utils.SHARE_PREFERENCES_APP, MODE_PRIVATE);
        editor = getSharedPreferences(Utils.SHARE_PREFERENCES_APP, MODE_PRIVATE).edit();
//        String page = sharedPreferences.getString("pages", "SongList");


        //Drawer Info
        navigationView = findViewById(R.id.nav_view);
        header = navigationView.getHeaderView(0);
        header.findViewById(R.id.userName).setSelected(true);


        name = header.findViewById(R.id.userName);
        UIDUser = header.findViewById(R.id.UID_User);
        phone = header.findViewById(R.id.phone);
        birthday = header.findViewById(R.id.birthday);
        sex = header.findViewById(R.id.sex);
        avatar = header.findViewById(R.id.Avatar);


        //Edit Drawer info
        editDrawer = header.findViewById(R.id.editOption);
        editDrawer.setOnClickListener(view -> updateUserDialog());


        //Drawer
        FirebaseDBHelper firebaseDBHelper = new FirebaseDBHelper();
        data = firebaseDBHelper.readData(this, navigationView);


        //Toolbar
        toolbar = findViewById(R.id.toolbar);

        toolbar.setNavigationIcon(R.drawable.menu);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


        if (currentPage != null && currentPage.equals("Album")) {
            bottomNavigationView = findViewById(R.id.Bottom_Navigation_Main);
            view = bottomNavigationView.findViewById(R.id.Bottom_Navigation_Album);
            view.performClick();
        }


        minimizeData = findViewById(R.id.pLayerMinimize);
        if(SHOW_MINI_PLAYER && !currentPage.equals("Download") && musicService != null){
            minimizeData.setVisibility(View.VISIBLE);
            findViewById(R.id.titleBottom).setSelected(true);
            findViewById(R.id.authorBottom).setSelected(true);

            FloatingActionButton playPause = findViewById(R.id.playBottom);
            if(musicService.isPlaying()){
                playPause.setImageResource(R.drawable.pause);
            }
            else {
                playPause.setImageResource(R.drawable.play);
            }

            minimizeData.setOnClickListener(view -> {
                Intent intent = new Intent(this, PlayerActivity.class);
                intent.putExtra("Position",musicService.getSongPosition());
                startActivity(intent);
            });
        }
        else {
            minimizeData.setVisibility(View.GONE);
        }
    }

    // Default Fragment
    private void defaultFragment() {
        try {
            if (currentPage.equals("SongList")) {
                getSupportFragmentManager().beginTransaction().replace(R.id.Container, new HomeFragment()).commit();
            }
            if (currentPage.equals("Favorite")) {
                getSupportFragmentManager().beginTransaction().replace(R.id.Container, new FavoriteFragment()).commit();
            }
            if (currentPage.equals("Album")) {
                getSupportFragmentManager().beginTransaction().replace(R.id.Container, new AlbumFragment()).commit();
            }
        } catch (Exception e) {
            getSupportFragmentManager().beginTransaction().replace(R.id.Container, new HomeFragment()).commit();
        }
    }


    //Drawer
    private void menuStart() {
        toolbar.setTitle("Menu Drawer");

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        Menu menu = navigationView.getMenu();

        View header = navigationView.getHeaderView(0);
        header.findViewById(R.id.userName).setSelected(true);


        RelativeLayout defaultLayout = header.findViewById(R.id.defaultLayout);
        LinearLayout loginInfo = header.findViewById(R.id.infoLayout);

//        //Set trang thông tin
//        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) header.findViewById(R.id.infoLayout).getLayoutParams();
////        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) header.findViewById(R.id.defaultLayout).getLayoutParams();
//        LinearLayout linearLayout = header.findViewById(R.id.infoLayout);


        if (UID.equals("")) {

//            //Set trang thông tin về chính giữa
//            layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
//            linearLayout.setLayoutParams(layoutParams);

//            avatar.setVisibility(View.GONE);
//            name.setVisibility(View.GONE);
//            UIDUser.setVisibility(View.GONE);
//            phone.setVisibility(View.GONE);
//            birthday.setVisibility(View.GONE);
//            sex.setVisibility(View.GONE);

            defaultLayout.setVisibility(View.VISIBLE);
            loginInfo.setVisibility(View.GONE);

            menu.findItem(R.id.nav_favorite).setVisible(false);
            menu.findItem(R.id.nav_download).setVisible(false);
            menu.findItem(R.id.nav_login).setVisible(true);
            menu.findItem(R.id.nav_logout).setVisible(false);
            menu.findItem(R.id.nav_signup).setVisible(true);
        } else {

//            //Set trang thông tin lên đầu
//            layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT, 0);
//            linearLayout.setLayoutParams(layoutParams);

            defaultLayout.setVisibility(View.GONE);
            loginInfo.setVisibility(View.VISIBLE);

            avatar.setVisibility(View.VISIBLE);
            name.setVisibility(View.VISIBLE);
            UIDUser.setVisibility(View.VISIBLE);
            phone.setVisibility(View.VISIBLE);
            birthday.setVisibility(View.VISIBLE);
            sex.setVisibility(View.VISIBLE);

            menu.findItem(R.id.nav_favorite).setVisible(true);
            menu.findItem(R.id.nav_download).setVisible(true);
            menu.findItem(R.id.nav_login).setVisible(false);
            menu.findItem(R.id.nav_logout).setVisible(true);
            menu.findItem(R.id.nav_signup).setVisible(false);
        }

        navigationView.setNavigationItemSelectedListener(
                new NavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        switch (item.getItemId()) {
                            case R.id.nav_home:

                                loadFragment(new HomeFragment(), "SongList");
                                view = bottomNavigationView.findViewById(R.id.Bottom_Navigation_Home);
                                view.performClick();
                                return true;

                            case R.id.nav_album:
                                loadFragment(new AlbumFragment(), "Album");
                                view = bottomNavigationView.findViewById(R.id.Bottom_Navigation_Album);
                                view.performClick();
                                return true;

                            case R.id.nav_favorite:
                                loadFragment(new FavoriteFragment(), "Favorite");
                                view = bottomNavigationView.findViewById(R.id.Bottom_Navigation_Favorite);
                                view.performClick();
                                return true;

                            case R.id.nav_download:
                                loadFragment(new DownloadFragment(), "Download");
                                view = bottomNavigationView.findViewById(R.id.Bottom_Navigation_Download);
                                view.performClick();
                                return true;

                            case R.id.nav_login:
                                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                                return true;


                            case R.id.nav_logout:
                                SharedPreferences.Editor logout = getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE).edit();
                                logout.clear();
                                logout.apply();
                                reload = true;
                                recreate();
                                return true;


                            case R.id.nav_signup:
                                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
                                return true;
                        }
                        return true;
                    }
                });
    }

    //Cấp quyền
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE) {
            if (grantResults.length > 0) {

                //Kiểm tra quyền bị thiếu
                if (checkPermission()) {
                    //Quyền Manage External Storage được cấp
                    Log.d("Permission", "onActivityResult: Manage External Storage granted");
                    reloadMusic();

                } else {
                    //Quyền Manage External Storage bị từ chối
                    Log.d("Permission", "onActivityResult: Manage External Storage denied");
                    Toast.makeText(MainActivity.this, "Chưa cấp đủ quyền", Toast.LENGTH_SHORT).show();
                }
            }
//            else {
//               ActivityCompat.requestPermissions(MainActivity.this, new String[]{
//                       WRITE_EXTERNAL_STORAGE
//              }, REQUEST_CODE);
//            }
        }
    }

    //Đọc lại nhạc, vì lần đọc trong onCreate chạy trước khi có quyền
    private void reloadMusic() {
        firstTime = true;
        recreate();
    }

    private void requestPermission() {

        //Android từ đời 11 hoặc hơn
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if(!Environment.isExternalStorageManager()){
                try {
                    Log.d("Permission", "requestPermission: try");

                    Intent intent = new Intent();
                    intent.setAction(ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    Uri uri = Uri.fromParts("package", this.getPackageName(), null);
                    intent.setData(uri);
                    storageActivityResultLauncher.launch(intent);
                } catch (Exception e) {
                    Log.e("Permission", "requestPermission: catch" + e);
                    Intent intent = new Intent();
                    intent.setAction(ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    storageActivityResultLauncher.launch(intent);
                }
            }

            if(ContextCompat.checkSelfPermission(this, RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED){
                ActivityCompat.requestPermissions(this, new String[]{RECORD_AUDIO}, REQUEST_CODE);
            }

        }

        //Dưới đời
        else {
            ActivityCompat.requestPermissions(this, new String[]{WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE, RECORD_AUDIO}, REQUEST_CODE);
        }
    }

    private ActivityResultLauncher<Intent> storageActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    Log.d("Permission", "onActivityResult: ");

                    //Xử lý kết quả của Intent

                    //Android từ đời 11 hoặc hơn
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (Environment.isExternalStorageManager()) {
                            //Quyền Manage External Storage được cấp
                            Log.d("Permission", "onActivityResult: Manage External Storage granted");
                            if (checkPermission()) {
                                reloadMusic();
                            }
                        } else {
                            //Quyền Manage External Storage bị từ chối
                            Log.d("Permission", "onActivityResult: Manage External Storage denied");
                            Toast.makeText(MainActivity.this, "Quyền truy cập file bị từ chối", Toast.LENGTH_SHORT).show();
                        }
                    }
                    //Dưới đời
                    else {
                        if (checkPermission()) {
                            //Quyền Manage External Storage được cấp
//                            musicFile = loadMusicFile.getAllAudio(MainActivity.this);
                        } else {
                            //Quyền Manage External Storage bị từ chối
                            requestPermission();
                        }
                    }
                }
            }
    );

    public boolean checkPermission() {
        //Android từ đời 11 hoặc hơn
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            int recordStorge = ContextCompat.checkSelfPermission(this, RECORD_AUDIO);
            return Environment.isExternalStorageManager() && recordStorge == PackageManager.PERMISSION_GRANTED;
        }

        //Dưới đời
        else {
            int writeStorage = ContextCompat.checkSelfPermission(this, WRITE_EXTERNAL_STORAGE);
            int readStorage = ContextCompat.checkSelfPermission(this, READ_EXTERNAL_STORAGE);
            int recordStorge = ContextCompat.checkSelfPermission(this, RECORD_AUDIO);
            return writeStorage == PackageManager.PERMISSION_GRANTED && readStorage == PackageManager.PERMISSION_GRANTED && recordStorge == PackageManager.PERMISSION_GRANTED ;
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_option, menu);

        MenuItem menuItem = menu.findItem(R.id.search);
        searchData = (SearchView) menuItem.getActionView();
        searchData.setOnQueryTextListener(this);

        MenuItem menuSort = menu.findItem(R.id.sortDirection);

        SharedPreferences sharedPreferences = getSharedPreferences(Utils.SHARE_PREFERENCES_APP, Context.MODE_PRIVATE);
        String sortDirection = sharedPreferences.getString("direction", "ascending");
        if(sortDirection.equals("ascending")){
            menuSort.setIcon(R.drawable.arrow_up);
            menuSort.setTitle("A -> Z");

        }
        else {
            menuSort.setIcon(R.drawable.arrow_down);
            menuSort.setTitle("Z -> A");
        }

        if (currentPage == "Album") {
            menu.findItem(R.id.sortDuration).setVisible(false);
            menu.findItem(R.id.sortDate).setVisible(false);
        }
        return super.onCreateOptionsMenu(menu);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == android.R.id.home) {
            //Thu nhỏ cursor
            drawerLayout.openDrawer(GravityCompat.START);
            return true;
        }


        switch (item.getItemId()) {
            case R.id.sortName:
                editor.putString("sorting", "sortByName");
                editor.apply();
                reload = true;
                this.recreate();
                return true;

            case R.id.sortArtist:
                editor.putString("sorting", "sortByArtist");
                editor.apply();
                reload = true;
                this.recreate();
                return true;

            case R.id.sortDate:
                editor.putString("sorting", "sortByDate");
                editor.apply();
                reload = true;
                this.recreate();
                return true;

            case R.id.sortDuration:
                editor.putString("sorting", "sortByDuration");
                editor.apply();
                reload = true;
                this.recreate();
                return true;

            case R.id.sortDirection:
                if (item.getTitle().equals("Z -> A")) {
                    editor.putString("direction", "ascending");
                    editor.apply();
                    reload = true;
                    this.recreate();
                    break;
                } else {
                    editor.putString("direction", "decreasing");
                    editor.apply();
                    reload = true;
                    this.recreate();
                    break;
                }
        }


        return super.onOptionsItemSelected(item);
    }

    @NonNull
    private NavigationBarView.OnItemSelectedListener getListener() {
        return new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.Bottom_Navigation_Home:

                        loadFragment(new HomeFragment(), "SongList");
                        return true;

                    case R.id.Bottom_Navigation_Album:
                        loadFragment(new AlbumFragment(), "Album");
                        return true;

                    case R.id.Bottom_Navigation_Favorite:
                        loadFragment(new FavoriteFragment(), "Favorite");
                        return true;

                    case R.id.Bottom_Navigation_Download:

                        loadFragment(new DownloadFragment(), "Download");
                        return true;
                }
                return true;
            }
        };
    }


    //Hàm load Fragment
    private void loadFragment(Fragment fragment, String name) {
        if (currentPage != null && !currentPage.equals(name)) {
            currentPage = name;

            FragmentTransaction currentfragment = getSupportFragmentManager().beginTransaction();
            currentfragment.replace(R.id.Container, fragment);
            currentfragment.addToBackStack(null);
            currentfragment.commit();

            editor.putString("sorting", "sortByName");
            editor.putString("direction", "ascending");
            editor.apply();
            recreate();
            //Thu nhỏ cursor
            drawerLayout.closeDrawer(GravityCompat.START);
        }

    }

    void StartUp() {

        //Ánh xạ
        bottomNavigationView = findViewById(R.id.Bottom_Navigation_Main);

        if (UID.equals("")) {
            bottomNavigationView.getMenu().findItem(R.id.Bottom_Navigation_Favorite).setVisible(false);
            bottomNavigationView.getMenu().findItem(R.id.Bottom_Navigation_Download).setVisible(false);
        } else {
            bottomNavigationView.getMenu().findItem(R.id.Bottom_Navigation_Favorite).setVisible(true);
            bottomNavigationView.getMenu().findItem(R.id.Bottom_Navigation_Download).setVisible(true);
        }

        bottomNavigationView.setOnItemSelectedListener(getListener());

    }


    //Chức năng Search
    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        String input = newText.toLowerCase();
        ArrayList<Music> musicSearch = new ArrayList<>();

        System.out.println("Trang hien tai: " + currentPage);

        if (currentPage != null && currentPage.equals("Album")) {
            for (Music song : albumFile) {
                if (song.getAlbum().toLowerCase().contains(input)) {
                    musicSearch.add(song);
                }
            }
            AlbumFragment.albumAdapter.updateList(musicSearch);
        }
        if (currentPage != null && currentPage.equals("Favorite")) {
            for (Music song : favoriteFile) {
                if (song.getTitle().toLowerCase().contains(input) || song.getArtist().toLowerCase().contains(input)) {
                    musicSearch.add(song);
                }
            }
            FavoriteFragment.favoriteAdapter.updateList(musicSearch);
        } else {
            for (Music song : musicFile) {
                if (song.getTitle().toLowerCase().contains(input) || song.getArtist().toLowerCase().contains(input)) {
                    musicSearch.add(song);
                }
            }
            HomeFragment.musicAdapter.updateList(musicSearch);
        }
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences goBackPreferences = getSharedPreferences(MUSIC_LAST_PLAYED, MODE_PRIVATE);

        String path = goBackPreferences.getString(MUSIC_FILE, null);

        String title = goBackPreferences.getString(SONG_NAME, null);
        String artist = goBackPreferences.getString(ARTIST_NAME, null);
        System.out.println("Thong tin: " + path + "--" + title + "--" + artist);
        if (path != null) {
            SHOW_MINI_PLAYER = true;
            PATH_TO_FRAGMENT = path;
            TITLE_TO_FRAGMENT = title;
            ARTIST_TO_FRAGMENT = artist;
        } else {
            SHOW_MINI_PLAYER = false;
            PATH_TO_FRAGMENT = null;
        }
    }

    public void updateUserDialog() {

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle("Cập nhật");
        alertDialog.show().cancel();


        LayoutInflater inflater = this.getLayoutInflater();

        View dialogView = inflater.inflate(R.layout.edit_profile, null);
        alertDialog.setView(dialogView);


        editName = dialogView.findViewById(R.id.editName);
        editPhone = dialogView.findViewById(R.id.editPhone);

        editBirth = dialogView.findViewById(R.id.editBirthday);
        DateSetting();
        editSex = dialogView.findViewById(R.id.groupSex);
        //Khỏi tạo dialong để cập nhật người dùng

        //Gán dữ liệu
        editName.setText(userData.getName());
        editPhone.setText(userData.getPhone());
        editBirth.setText(userData.getBirthday());

        if (userData.getSex() == 1) {
            editSex.check(R.id.choiceMale);
        } else {
            editSex.check(R.id.choiceFemale);
        }


        alertDialog.setPositiveButton("Đồng ý", (dialog, which) -> {

            if (userData.name.isEmpty()) {
                Toast.makeText(this, "Nhập dữ liệu không hợp lệ", Toast.LENGTH_SHORT).show();
            } else {
                editData(this);
                Toast.makeText(this, "Cập nhật người dùng thành công", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        alertDialog.setNegativeButton("Huỷ", (dialog, which) -> {
            dialog.dismiss();
        });

        alertDialog.create();
        alertDialog.show();
    }

    public void DateSetting() {
        DatePickerDialog.OnDateSetListener dateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int day) {

                //Xuất ngày tháng ra màn hình
                String date = String.format("%02d / %02d / %d", day, month + 1, year);
                editBirth.setText(date);
            }
        };

        //Hiện - Ghi nhận lịch
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH);
        int year = calendar.get(Calendar.YEAR);

        int style = android.app.AlertDialog.THEME_HOLO_LIGHT;
        datePickerDialog = new DatePickerDialog(this, style, dateSetListener, year, month, day);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
    }


    //Kế thừa android:onClick="openDateChoice"
    public void openDateChoice(View view) {
        datePickerDialog.show();
    }

    @Override
    public void onBackPressed() {
        if (currentPage.equals("Download") && webView != null && webView.canGoBack()) {
            webView.goBack();
        }
        else if (!currentPage.equals("SongList")) {
            bottomNavigationView.setSelectedItemId(R.id.Bottom_Navigation_Home);
        }
        else {
            //Không gọi super vì fragment cũ trong back stack sẽ hiện chồng lên trang chủ
            finishAffinity();
        }
    }
}