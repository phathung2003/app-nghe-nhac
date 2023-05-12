package com.example.gatrangon.ui.Activity;


import static com.example.gatrangon.Login_Register.Data.AlbumList.AlbumDetailAdapter.albumList;
import static com.example.gatrangon.Login_Register.Data.FavoriteList.FavoriteAdapter.favoriteListAdapter;
import static com.example.gatrangon.ui.MusicList.MusicAdapter.musicListAdapter;
import static com.example.gatrangon.MainActivity.UID;
import static com.example.gatrangon.MainActivity.reload;
import static com.example.gatrangon.MainActivity.repeatOnOff;
import static com.example.gatrangon.MainActivity.shuffleOnOff;

import static java.lang.Thread.sleep;

import androidx.appcompat.app.AppCompatActivity;
import androidx.palette.graphics.Palette;


import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.support.v4.media.session.MediaSessionCompat;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.gatrangon.Login_Register.Data.MediaPlayer.ActionPlaying;
import com.example.gatrangon.Login_Register.Data.MediaPlayer.MusicService;
import com.example.gatrangon.Login_Register.Data.SQLite.MusicDataQuery;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.MainActivity;
import com.example.gatrangon.R;
import com.gauravk.audiovisualizer.visualizer.BarVisualizer;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Random;

public class PlayerActivity extends AppCompatActivity implements ActionPlaying, ServiceConnection {
    public static TextView songData, artistData, playedData, totalData, nowPlayingData;
    ImageView coverArtData, nextData, previousData, backData, shuffleData, repeatData, gredient, favoriteData;
    FloatingActionButton playPauseData;
    public static SeekBar seekBarData;
    Bitmap bitmap = null;
    RelativeLayout container, gredientTitle;
    GradientDrawable gradientDrawable, gradientDrawableBackground;
    int position = -1;
    private final Handler handler = new Handler();
    public Thread playThread, previousThread, nextThread, updateSeekbar;
    public static ArrayList<Music> musicList = new ArrayList<>();
    public static boolean favoriteOnOff = false;
    public static String currentContent;
    static Uri uri;
    //static MediaPlayer mediaPlayer;
    public static MusicService musicService;
    MediaSessionCompat mediaSessionCompat;
    public static BarVisualizer visualizerData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setFullSreen();
        setContentView(R.layout.activity_player);
        mediaSessionCompat = new MediaSessionCompat(getBaseContext(), "My Audio");
        readFile();


        startRun();
        seekBarSetting();

//        backData.setOnClickListener(view -> backToMain());

        shuffle();
        repeat();
    }


    private void readFile() {
        songData = findViewById(R.id.songName);
        songData.setSelected(true);

        artistData = findViewById(R.id.artistName);
        artistData.setSelected(true);

        playedData = findViewById(R.id.durationPlayed);
        totalData = findViewById(R.id.durationTotal);
        nowPlayingData = findViewById(R.id.nowPlaying);

        coverArtData = findViewById(R.id.coverArt);
        nextData = findViewById(R.id.nextPlayer);
        previousData = findViewById(R.id.previousPlayer);
        backData = findViewById(R.id.backPlayer);
        shuffleData = findViewById(R.id.shufflePlayer);
        repeatData = findViewById(R.id.repeatPlayer);
        favoriteData = findViewById(R.id.favoriteSelected);

        playPauseData = findViewById(R.id.playPause);

        visualizerData = findViewById(R.id.soundWave);


        seekBarData = findViewById(R.id.seekBar);

        position = getIntent().getIntExtra("Position", -1);

        String sender = getIntent().getStringExtra("sender");

        System.out.println(position + "---" + sender);

        System.out.println("Sender data:" + sender);


        if (sender != null && sender.equals("albumDetail")) {
            musicList = albumList;
        }
        if (sender != null && sender.equals("favorite")) {
            musicList = favoriteListAdapter;
        }
        if (sender == null) {
            musicList = musicListAdapter;
        }
        reload = true;
        backData.setOnClickListener(view -> onBackPressed());
    }

    //Truyền dữ liệu

    private void tranferData() {
        songData.setText(musicList.get(position).getTitle());
        artistData.setText(musicList.get(position).getArtist());


        int durationTotal = musicList.get(position).getDuration() / 1000;
        totalData.setText(formatTime(durationTotal));
        seekBarData.setMax(durationTotal);


        int id = musicList.get(position).getId();
        if (MusicDataQuery.existInDatabase(id)) {
            favoriteOnOff = true;
            favoriteData.setImageResource(R.drawable.favorite);
        }

        favoriteAddDelete();

        activateAudioVisualizer(musicService.getAudioSessionId());

    }

    //Xử lý yêu thích
    private void favoriteAddDelete() {
        if (!UID.equals("")) {


            favoriteData.setOnClickListener(view -> {

                if (favoriteOnOff == true) {
                    MusicDataQuery.deleteFavorite(this, view, musicList, position);
                    favoriteData.setImageResource(R.drawable.favorite_unclick);
                    favoriteOnOff = false;
                } else {
                    MusicDataQuery.addFavorite(this, view, musicList, position);
                    favoriteData.setImageResource(R.drawable.favorite);
                    favoriteOnOff = true;
                }
            });
        } else {
            favoriteData.setImageResource(R.drawable.blank);
        }

    }


    //Nút trộn bài
    public void shuffle() {
        shuffleData.setOnClickListener(view -> {
            if (shuffleOnOff) {
                shuffleOnOff = false;
                shuffleData.setImageResource(R.drawable.shuffle_off);
            } else {
                shuffleOnOff = true;
                shuffleData.setImageResource(R.drawable.shuffle_on);
            }
        });
    }


    public void repeat() {
        repeatData.setOnClickListener(view -> {
            if (repeatOnOff) {
                repeatOnOff = false;
                repeatData.setImageResource(R.drawable.repeat_off);
            } else {
                repeatOnOff = true;
                repeatData.setImageResource(R.drawable.repeat_on);
            }
        });
    }

    private void startRun() {

        if (musicList != null) {
            playPauseData.setImageResource(R.drawable.pause);
            uri = Uri.parse(musicList.get(position).getPath());
        }
//        if (musicService != null) {
//            musicService.stop();
//            musicService.release();
//            musicService.createMediaPlayer(position);
//            musicService.start();
//        }
//        else {
//            musicService.createMediaPlayer(position);
//            musicService.start();
//        }

        Intent intent = new Intent(this, MusicService.class);
        intent.putExtra("servicePosition", position);
        startService(intent);
    }

    private void setFullSreen() {
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    public static String formatTime(int currentPosition) {
        String totalout;
        String totalNew;

        String second = String.valueOf(currentPosition % 60);
        String minute = String.valueOf(currentPosition / 60);

        totalout = minute + ":" + second;
        totalNew = minute + ":" + "0" + second;
        if (second.length() == 1)
            return totalNew;
        else
            return totalout;
    }

    private void seekBarSetting() {
        seekBarData.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            //Điều chỉnh thanh tiến trình
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (musicService != null && fromUser)
                    musicService.seekTo(progress * 1000);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        setCurrentTime();

    }


    //Cài thời gian tại địa điểm đó
    private void setCurrentTime() {
        PlayerActivity.this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (musicService != null) {
                    int currentPosition = musicService.getCurrentPosition() / 1000;
                    seekBarData.setProgress(currentPosition);
                    playedData.setText(formatTime(currentPosition));
                }
                handler.postDelayed(this, 500);
            }
        });
    }


    private void metaData(Uri uri) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        retriever.setDataSource(uri.toString());
        byte[] art;
        try {
            art = retriever.getEmbeddedPicture();
        } catch (Exception e) {
            art = null;
        }

        //Có hình
        if (art != null) {
            bitmap = BitmapFactory.decodeByteArray(art, 0, art.length);
            ImageAnimation(this, coverArtData, bitmap);
            backgroundBaseonPicture(true);

        }

        //Không có hình
        else {
            if (!this.isFinishing()) {
                Glide.with(this).asBitmap().load(R.drawable.logo).into(coverArtData);
            }
            backgroundBaseonPicture(false);
        }
    }

    private void backgroundBaseonPicture(boolean status) {
        try {
            Palette.from(bitmap).generate(palette -> {
                Palette.Swatch swatch = palette.getDominantSwatch();
                gredient = findViewById(R.id.imageViewGredient);
                gredientTitle = findViewById(R.id.top_btn);
                container = findViewById(R.id.musicContainer);

                gredient.setBackgroundResource(R.drawable.gredient_player_bg);
                gredientTitle.setBackgroundResource(R.drawable.gredient_title_bg);
                container.setBackgroundResource(R.drawable.main_bg);

                if (swatch != null && status) {
                    gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                            new int[]{swatch.getRgb(), 0x00000000});
                    gredient.setBackground(gradientDrawable);
                    gredientTitle.setBackground(gradientDrawable);


                    gradientDrawableBackground = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
                            new int[]{swatch.getRgb(), swatch.getRgb()});
                    container.setBackground(gradientDrawableBackground);

                    backData.setColorFilter(swatch.getBodyTextColor());
                    favoriteData.setColorFilter(swatch.getBodyTextColor());
                    nowPlayingData.setTextColor(swatch.getBodyTextColor());


                    seekBarData.setProgressBackgroundTintList(ColorStateList.valueOf(swatch.getBodyTextColor()));
                    seekBarData.setProgressTintList(ColorStateList.valueOf(swatch.getBodyTextColor()));
                    seekBarData.setThumbTintList(ColorStateList.valueOf(swatch.getBodyTextColor()));

                    playedData.setTextColor(swatch.getBodyTextColor());
                    totalData.setTextColor(swatch.getBodyTextColor());

                    songData.setTextColor(swatch.getTitleTextColor());
                    artistData.setTextColor(swatch.getBodyTextColor());

                } else {
                    nowPlayingData.setTextColor(Color.WHITE);
                    songData.setTextColor(Color.WHITE);
                    artistData.setTextColor(Color.WHITE);
                }
            });
        } catch (Exception e) {
            nowPlayingData.setTextColor(Color.WHITE);
            songData.setTextColor(Color.WHITE);
            artistData.setTextColor(Color.WHITE);
        }
    }


    //Hàm chạy
    @Override
    protected void onResume() {

        //Dùng để gọi Notification
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, this, BIND_AUTO_CREATE);

        playThreadButton();
        nextThreadButton();
        previousThreadButton();
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unbindService(this);
    }

    //Luồng nút chạy
    private void playThreadButton() {
        playThread = new Thread() {
            @Override
            public void run() {
                super.run();

                playPauseData.setOnClickListener(view -> playPauseButtonClicked());

            }
        };

        playThread.start();

    }

    public void playPauseButtonClicked() {
        if (musicService.isPlaying()) {
            playPauseData.setImageResource(R.drawable.play);
            musicService.showNotification(R.drawable.play);
            musicService.pause();
            seekBarData.setMax(musicService.getDuration() / 1000);


            setCurrentTime();
//            musicService.onCompletion();
//            showNotification(R.drawable.pause);
        } else {
            playPauseData.setImageResource(R.drawable.pause);
            musicService.showNotification(R.drawable.pause);
            musicService.start();
            seekBarData.setMax(musicService.getDuration() / 1000);

            setCurrentTime();
//            musicService.onCompletion();
//            showNotification(R.drawable.play);
        }
    }


    //Luồng nứt tới
    private void nextThreadButton() {
        nextThread = new Thread() {
            @Override
            public void run() {
                super.run();
                nextData.setOnClickListener(view -> nextButtonClicked());
            }
        };
        nextThread.start();
    }

    public void nextButtonClicked() {
        if (musicService.isPlaying()) {
            //Dừng nhạc
            musicService.stop();
            musicService.reset();
            musicService.release();

            if (repeatOnOff) {
                visualizerData.release();
            }
            if (shuffleOnOff && !repeatOnOff) {
                position = getRandom(musicList.size() - 1);
            } else if (!shuffleOnOff && !repeatOnOff) {
                //Tăng vị trí lên 1
                position = (position + 1) % musicList.size();
            }

            uri = Uri.parse(musicList.get(position).getPath());
            musicService.createMediaPlayer(position);
            metaData(uri);

            tranferData();
            setCurrentTime();

            musicService.onCompletion();

            //Chuyển nút pause --> play
            playPauseData.setBackgroundResource(R.drawable.pause);
            musicService.showNotification(R.drawable.pause);
            //Chạy nhạc
            musicService.start();
        } else {
            //Dừng nhạc
            musicService.stop();
            musicService.reset();
            musicService.release();

            if (repeatOnOff) {
                visualizerData.release();
            }

            if (shuffleOnOff && !repeatOnOff) {
                position = getRandom(musicList.size() - 1);
            } else if (!shuffleOnOff && !repeatOnOff) {
                //Tăng vị trí lên 1
                position = (position + 1) % musicList.size();
            }

            uri = Uri.parse(musicList.get(position).getPath());
            musicService.createMediaPlayer(position);
            metaData(uri);

            tranferData();
            setCurrentTime();

            musicService.onCompletion();

            //Chuyển nút play --> pause
            playPauseData.setBackgroundResource(R.drawable.play);
            musicService.showNotification(R.drawable.play);
        }
    }


    //Luồng nút lui
    private void previousThreadButton() {
        previousThread = new Thread() {
            @Override
            public void run() {
                super.run();
                previousData.setOnClickListener(view -> previousButtonClicked());
            }
        };
        previousThread.start();
    }

    public void previousButtonClicked() {
        if (musicService.isPlaying()) {
            //Dừng nhạc
            musicService.stop();
            musicService.reset();
            musicService.release();

            if (shuffleOnOff && !repeatOnOff) {
                position = getRandom(musicList.size() - 1);
            } else if (!shuffleOnOff && !repeatOnOff) {
                //Giảm vị trí đi 1
                //Toán 3 ngôi     position < 0   Đúng: Phát bài cuối       Sai: Trừ 1
                position = ((position - 1) < 0 ? (musicList.size() - 1) : (position - 1));
            }


            //Cài thông tin nhạc
            uri = Uri.parse(musicList.get(position).getPath());
            musicService.createMediaPlayer(position);
            metaData(uri);

            tranferData();
            setCurrentTime();

            musicService.onCompletion();
            musicService.showNotification(R.drawable.pause);
            //Chuyển nút play --> pause
            playPauseData.setBackgroundResource(R.drawable.pause);

            //Chạy nhạc
            musicService.start();
        } else {
            //Dừng nhạc
            musicService.stop();
            musicService.reset();
            musicService.release();

            if (shuffleOnOff && !repeatOnOff) {
                position = getRandom(musicList.size() - 1);
            } else if (!shuffleOnOff && !repeatOnOff) {
                //Giảm vị trí đi 1
                //Toán 3 ngôi     position < 0   Đúng: Phát bài cuối       Sai: Trừ 1
                position = ((position - 1) < 0 ? (musicList.size() - 1) : (position - 1));
            }

            //Cài thông tin nhạc
            uri = Uri.parse(musicList.get(position).getPath());
            musicService.createMediaPlayer(position);
            metaData(uri);

            tranferData();
            setCurrentTime();

            musicService.onCompletion();
            musicService.showNotification(R.drawable.play);
            //Chuyển nút play --> pause
            playPauseData.setBackgroundResource(R.drawable.play);
        }
    }

    private int getRandom(int i) {
        Random random = new Random();
        return random.nextInt(i + 1);
    }


    //Hiệu ứng Fade In - Out
    public void ImageAnimation(Context context, ImageView imageView, Bitmap bitmap) {
        Animation animationOut = AnimationUtils.loadAnimation(context, android.R.anim.fade_out);
        Animation animationIn = AnimationUtils.loadAnimation(context, android.R.anim.fade_in);

        animationOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                Glide.with(context).load(bitmap).into(imageView);
                animationIn.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {

                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {

                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });
                imageView.startAnimation(animationIn);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        imageView.startAnimation(animationOut);

    }


    //Hiện trên thanh notinotification
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        MusicService.MyBinder myBinder = (MusicService.MyBinder) iBinder;
        musicService = myBinder.getService();
        musicService.setCallBack(this);


        seekBarData.setMax(musicService.getDuration() / 1000);
        metaData(uri);

        tranferData();
        musicService.onCompletion();
        musicService.showNotification(R.drawable.pause);
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        musicService = null;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        reload = false;
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    public static void activateAudioVisualizer(int audioSessionId) {

        if (audioSessionId != -1)
            visualizerData.setAudioSessionId(audioSessionId);
    }



}
