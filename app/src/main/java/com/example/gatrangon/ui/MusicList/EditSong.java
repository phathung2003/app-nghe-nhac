package com.example.gatrangon.ui.MusicList;

import android.content.ContentValues;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.EditText;

import com.example.gatrangon.Login_Register.Data.Value.Music;

public class EditSong {
    EditText authorData, songNameData;

static void updateUser(Music music){
    final Uri URI = android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

    ContentValues values = new ContentValues();

    values.put(MediaStore.Audio.AudioColumns.TRACK, music.getId());
    values.put(MediaStore.Audio.AudioColumns.TITLE, music.getTitle());
    values.put(MediaStore.Audio.AudioColumns.ARTIST, music.getArtist());
//    values.put(MediaStore.Audio.AudioColumns.ALBUM, music.getAlbumName());

    String selection = MediaStore.Audio.AudioColumns._ID + "=?";
    String arg[] = {String.valueOf(music.getId())};

//    int update = ContentResolver.update(URI, values, selection, arg);


}
}
