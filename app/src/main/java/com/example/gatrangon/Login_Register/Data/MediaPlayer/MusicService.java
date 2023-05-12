package com.example.gatrangon.Login_Register.Data.MediaPlayer;

import static com.example.gatrangon.MainActivity.musicFile;
import static com.example.gatrangon.ui.Activity.PlayerActivity.musicList;
import static com.example.gatrangon.ui.Activity.PlayerActivity.visualizerData;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.support.v4.media.session.MediaSessionCompat;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.gatrangon.Login_Register.Data.AlbumArt;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.R;
import com.example.gatrangon.ui.Activity.PlayerActivity;

import java.util.ArrayList;


public class MusicService extends Service implements MediaPlayer.OnCompletionListener {
    IBinder iBinder = new MyBinder();
    MediaPlayer mediaPlayer;
    public ArrayList<Music> music = new ArrayList<>();
    Uri uri;
    int position = -1;
    ActionPlaying actionPlaying;
    MediaSessionCompat mediaSessionCompat;

    public static final String MUSIC_LAST_PLAYED = "LAST_PLAYED";
    public static final String MUSIC_FILE = "STORED_MUSIC";
    public static final String ARTIST_NAME = "ARTIST_NAME";
    public static final String SONG_NAME = "SONG_NAME";
    public static boolean SHOW_MINI_PLAYER = false;

    @Override
    public void onCreate() {
        super.onCreate();
        mediaSessionCompat = new MediaSessionCompat(getBaseContext(), "My Audio");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return iBinder;
    }


    public class MyBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int myPosition = intent.getIntExtra("servicePosition", -1);
        String actionName = intent.getStringExtra("ActionName");

        if (myPosition != -1) {
            playMedia(myPosition);
        }

        if(actionName != null){
            switch (actionName){
                case "playPause":
                   playPauseButtonClicked();
                    break;

                case "next":
                    nextButtonClicked();
                    break;

                case "previous":
                   previousButtonClicked();
                    break;
            }
        }
        return START_STICKY;
    }

    private void playMedia(int startPosition) {
        music = musicList;
        position = startPosition;
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();

            if (music != null) {
                createMediaPlayer(position);
                mediaPlayer.start();
            }
        } else {
            createMediaPlayer(position);
            mediaPlayer.start();
        }

    }

    public void start() {
        mediaPlayer.start();
    }

    public boolean isPlaying() {
        return mediaPlayer.isPlaying();
    }

    public void stop() {
        mediaPlayer.stop();
    }

    public void pause() {
        mediaPlayer.pause();
    }

    public void release() {
        mediaPlayer.release();
    }

    public void reset() {
        mediaPlayer.reset();
    }
    public int getDuration() {
        return mediaPlayer.getDuration();
    }

    public void seekTo(int position) {
        mediaPlayer.seekTo(position);
    }

    public int getCurrentPosition() {
            return mediaPlayer.getCurrentPosition();
    }

    public int getSongPosition() {
        return position;
    }

    public int getAudioSessionId() {
        if(mediaPlayer!= null){
            return mediaPlayer.getAudioSessionId();
        }
        return -1;
    }
    public void createMediaPlayer(int positionInner) {
        position = positionInner;
        uri = Uri.parse(music.get(position).getPath());


        SharedPreferences.Editor editor = getSharedPreferences(MUSIC_LAST_PLAYED, MODE_PRIVATE).edit();


        editor.putString(MUSIC_FILE, uri.toString());
        editor.apply();

        editor.putString(ARTIST_NAME, musicFile.get(position).getArtist());
        editor.apply();

        editor.putString(SONG_NAME, musicFile.get(position).getTitle());
        editor.apply();

        mediaPlayer = MediaPlayer.create(getBaseContext(), uri);
    }

    public void onCompletion() {
        mediaPlayer.setOnCompletionListener(this);
    }

    @Override
    public void onCompletion(MediaPlayer mediaPlayerCompletion) {
        if (actionPlaying != null) {
            actionPlaying.nextButtonClicked();

            if(mediaPlayer != null){
                createMediaPlayer(position);
                mediaPlayer.start();
                onCompletion();
            }
        }
    }

    public void setCallBack(ActionPlaying actionPlaying){
        this.actionPlaying = actionPlaying;
    }

    public void showNotification(int playPauseButton){
        Intent intent = new Intent(this, PlayerActivity.class);
        PendingIntent pendingIntent;

        //Nếu Android từ API 30 trở lên
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingIntent = PendingIntent.getActivity(this,
                    0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        }else {
            pendingIntent = PendingIntent.getActivity(this,
                    0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        }


        //Chạy bài trước đó
        Intent previousIntent = new Intent(this, NotificationReceiver.class).setAction(ApplicationClass.ACTION_PREVIOUS);
        PendingIntent previousPendingIntent = PendingIntent.getBroadcast(this,0,previousIntent,PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        //Bài tiếp theo
        Intent nextIntent = new Intent(this, NotificationReceiver.class).setAction(ApplicationClass.ACTION_NEXT);
        PendingIntent nextPendingIntent = PendingIntent.getBroadcast(this,0,nextIntent,PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        //Dừng bài
        Intent pauseIntent = new Intent(this, NotificationReceiver.class).setAction(ApplicationClass.ACTION_PLAY);
        PendingIntent pausePendingIntent = PendingIntent.getBroadcast(this,0,pauseIntent,PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        byte[] picture = null;
        Bitmap thumbnail = null;
        AlbumArt albumArt = new AlbumArt();

        try{
            picture = albumArt.getAlbumArt(musicFile.get(position).getPath());
        }
        catch (Exception e){
            picture = null;
        }

        if(picture != null){
            thumbnail = BitmapFactory.decodeByteArray(picture,0,picture.length);
        }
        else{
            thumbnail = BitmapFactory.decodeResource(getResources(), R.drawable.logo);
        }


        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(this);
        MediaSessionCompat mediaSessionCompat = new MediaSessionCompat(this,"tag");




        Notification notification = new NotificationCompat.Builder(this, ApplicationClass.CHANNEL_ID_1)
                .setSmallIcon(playPauseButton)
                .setLargeIcon(thumbnail)

                .setContentTitle(musicFile.get(position).getTitle())
                .setContentText(musicFile.get(position).getArtist())

                .setNotificationSilent()

                .addAction(R.drawable.previous, "Previous", previousPendingIntent)
                .addAction(playPauseButton, "Play", pausePendingIntent)
                .addAction(R.drawable.next, "Next", nextPendingIntent)
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setMediaSession(mediaSessionCompat.getSessionToken()))
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
//                .setOnlyAlertOnce(true)
                .build();

//        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
//        notificationManager.notify(0, notification);

        startForeground(1337,notification);
    }



    public void nextButtonClicked(){
        if(actionPlaying != null){
            actionPlaying.nextButtonClicked();
        }
    }

    public void previousButtonClicked(){
        if(actionPlaying != null){
            actionPlaying.previousButtonClicked();
        }
    }

    public void playPauseButtonClicked(){
        if(actionPlaying != null){
            actionPlaying.playPauseButtonClicked();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (visualizerData != null)
            visualizerData.release();

    }

}
