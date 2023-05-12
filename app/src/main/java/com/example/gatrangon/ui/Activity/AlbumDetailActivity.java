package com.example.gatrangon.ui.Activity;

import static com.example.gatrangon.MainActivity.musicFile;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.example.gatrangon.Login_Register.Data.AlbumArt;
import com.example.gatrangon.Login_Register.Data.AlbumList.AlbumDetailAdapter;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.R;

import java.util.ArrayList;

public class AlbumDetailActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ImageView albumPhotoData, backData;
    private String albumName;
    private int position;
    private ArrayList<Music> albumSong = new ArrayList<>();
    private AlbumDetailAdapter albumDetailAdapter;
    private AlbumArt albumArt = new AlbumArt();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_album_detail);
        readFile();
    }

    private void readFile(){
        recyclerView = findViewById(R.id.albumRecyclerView);
        albumPhotoData = findViewById(R.id.albumPhoto);
        backData = findViewById(R.id.backalbumPhoto);

        backData.setOnClickListener(view -> finish());

        albumName = getIntent().getStringExtra("albumName");


        int idAlbumSong = 0;
        for(int i = 0; i < musicFile.size(); i++){
            if(albumName.equals(musicFile.get(i).getAlbum())){
                albumSong.add(idAlbumSong,musicFile.get(i));
                idAlbumSong++;
            }
        }


        byte[] image;
        try{
            image = albumArt.getAlbumArt(albumSong.get(0).getPath());
        }
        catch (Exception e){
            image = null;
        }

        if(image != null){
            Glide.with(this).asBitmap().load(image).into(albumPhotoData);
        }
        else{
            Glide.with(this).load(R.drawable.logo).into(albumPhotoData);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(!(albumSong.size() < 1)){
            albumDetailAdapter = new AlbumDetailAdapter(this,albumSong);
            recyclerView.setAdapter(albumDetailAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this,RecyclerView.VERTICAL,false));
        }
    }
}