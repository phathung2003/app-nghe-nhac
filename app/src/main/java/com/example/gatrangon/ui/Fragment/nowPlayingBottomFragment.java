package com.example.gatrangon.ui.Fragment;

import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.ARTIST_NAME;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.MUSIC_FILE;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.MUSIC_LAST_PLAYED;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.SHOW_MINI_PLAYER;
import static com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService.SONG_NAME;
import static com.example.gatrangon.MainActivity.currentPage;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.*;
import android.widget.*;


import com.bumptech.glide.Glide;
import com.example.gatrangon.Login_Register.Data.AlbumArt;
import com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService;
import com.example.gatrangon.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class nowPlayingBottomFragment extends Fragment implements ServiceConnection {
    private ImageView nextData, previousData, artData;
    private TextView titleData, artisData;
    private FloatingActionButton playPauseData;

    public static String PATH_TO_FRAGMENT = null;
    public static String TITLE_TO_FRAGMENT = null;
    public static String ARTIST_TO_FRAGMENT = null;

    View view;
    MusicService musicService;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_now_playing_bottom, container, false);
        readData();
        buttonClicked();

        return view;
    }

    private void readData() {
        nextData = view.findViewById(R.id.nextBottom);
        previousData = view.findViewById(R.id.previousBottom);
        artData = view.findViewById(R.id.artBottom);

        titleData = view.findViewById(R.id.titleBottom);
        artisData = view.findViewById(R.id.authorBottom);

        playPauseData = view.findViewById(R.id.playBottom);
    }

    @Override
    public void onResume() {
        super.onResume();
        showMini();

        if(SHOW_MINI_PLAYER && PATH_TO_FRAGMENT != null){
            Intent intent = new Intent(getContext(), MusicService.class);
            if (getContext() != null) {
                getContext().bindService(intent, this, Context.BIND_AUTO_CREATE);
            }
        }
    }




    @Override
    public void onPause() {
        super.onPause();
        if(getContext() != null && !currentPage.equals("Download") && SHOW_MINI_PLAYER){
            getContext().unbindService(this);
        }
    }

    void buttonClicked(){
        nextData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(musicService != null){
                    musicService.nextButtonClicked();

                    if(getActivity() != null){
                        SharedPreferences.Editor editor = getActivity().getSharedPreferences(MUSIC_LAST_PLAYED, Context.MODE_PRIVATE).edit();

                        editor.putString(MUSIC_FILE, musicService.music.get(musicService.getSongPosition()).getPath());
                        editor.apply();

                        editor.putString(ARTIST_NAME, musicService.music.get(musicService.getSongPosition()).getArtist());
                        editor.apply();

                        editor.putString(SONG_NAME, musicService.music.get(musicService.getSongPosition()).getTitle());
                        editor.apply();

                        loadMiniBar();
                        showMini();
                    }

                }
            }
        });


        previousData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(musicService != null){
                    musicService.previousButtonClicked();

                    if(getActivity() != null){
                        SharedPreferences.Editor editor = getActivity().getSharedPreferences(MUSIC_LAST_PLAYED, Context.MODE_PRIVATE).edit();

                        editor.putString(MUSIC_FILE, musicService.music.get(musicService.getSongPosition()).getPath());
                        editor.apply();

                        editor.putString(ARTIST_NAME, musicService.music.get(musicService.getSongPosition()).getArtist());
                        editor.apply();

                        editor.putString(SONG_NAME, musicService.music.get(musicService.getSongPosition()).getTitle());
                        editor.apply();

                        loadMiniBar();
                        showMini();
                    }
                }
            }
        });


        playPauseData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(musicService != null){
                    musicService.playPauseButtonClicked();

                    if(musicService.isPlaying()){
                        playPauseData.setImageResource(R.drawable.pause);
                    }
                    else {
                        playPauseData.setImageResource(R.drawable.play);
                    }
                }
            }
        });
    }

    public void loadMiniBar(){
        SharedPreferences goBackPreferences = getActivity().getSharedPreferences(MUSIC_LAST_PLAYED,Context.MODE_PRIVATE);
        String path = goBackPreferences.getString(MUSIC_FILE, null);
        String title = goBackPreferences.getString(SONG_NAME, null);
        String artist = goBackPreferences.getString(ARTIST_NAME, null);
        if(path != null){
            SHOW_MINI_PLAYER = true;
            PATH_TO_FRAGMENT = path;
            TITLE_TO_FRAGMENT = title;
            ARTIST_TO_FRAGMENT= artist;
        }
        else {
            SHOW_MINI_PLAYER = false;
            PATH_TO_FRAGMENT = null;
        }
    }
    public void showMini(){
        if (SHOW_MINI_PLAYER) {
            if (PATH_TO_FRAGMENT != null) {
                byte[] picture = null;
                AlbumArt albumArt = new AlbumArt();


                try {
                    picture = albumArt.getAlbumArt(PATH_TO_FRAGMENT);
                } catch (Exception e) {
                    picture = null;
                }

                if (picture != null) {
                    Glide.with(getContext()).load(picture).into(artData);
                } else {
                    Glide.with(getContext()).load(R.drawable.logo).into(artData);
                }

                titleData.setText(TITLE_TO_FRAGMENT);
                artisData.setText(ARTIST_TO_FRAGMENT);

            }
        }
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        MusicService.MyBinder binder =  (MusicService.MyBinder) iBinder;
        musicService = binder.getService();
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        musicService = null;
    }
}