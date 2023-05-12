package com.example.gatrangon.Login_Register.Data.SQLite;

import static android.content.Context.MODE_PRIVATE;

import static com.example.gatrangon.MainActivity.UID;
import static com.example.gatrangon.MainActivity.favoriteFile;
import static com.example.gatrangon.MainActivity.musicFile;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.View;
import android.widget.Toast;


import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.Login_Register.Data.Value.Utils;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class MusicDataQuery {

    //Thêm mới
    public static long favortieInsert(Context context, Music music) {

        //Lấy UID
        SharedPreferences sharedPreferences = context.getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE);
        String UID = sharedPreferences.getString("UID", "");

        MusicDBHelper musicDBHelper = new MusicDBHelper(context);
        SQLiteDatabase sqLiteDatabase = musicDBHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(Utils.COLUMN_USER_UID, UID);
        values.put(Utils.COLUMN_SONG_ID, music.getId());
        values.put(Utils.COLUMN_SONG_ALBUM, music.getAlbum());
        values.put(Utils.COLUMN_SONG_TITLE, music.getTitle());
        values.put(Utils.COLUMN_SONG_ARTIST, music.getArtist());
        values.put(Utils.COLUMN_SONG_DATE_ADD, music.getDate());
        values.put(Utils.COLUMN_SONG_DURATION, music.getDuration());
        values.put(Utils.COLUMN_SONG_PATH, music.getPath());


        return (sqLiteDatabase.insert(Utils.TABLE_FAVORITE, null, values));
    }

//    public static void songInsert(SQLiteDatabase sqLiteDatabase, Music music) {
//        ContentValues values = new ContentValues();
//        values.put(Utils.COLUMN_SONG_ID, music.getId());
//        values.put(Utils.COLUMN_SONG_ALBUM, music.getAlbum());
//        values.put(Utils.COLUMN_SONG_TITLE, music.getTitle());
//        values.put(Utils.COLUMN_SONG_ARTIST, music.getArtist());
//        values.put(Utils.COLUMN_SONG_DATE_ADD, music.getDate());
//        values.put(Utils.COLUMN_SONG_DURATION, music.getDuration());
//        values.put(Utils.COLUMN_SONG_PATH, music.getPath());
//
//
//        sqLiteDatabase.insert(Utils.TABLE_MUSICLIST, null, values);
//    }


    //Lấy danh sách
    public static ArrayList<Music> getAll(Context context) {
        SharedPreferences UIDPreferences = context.getSharedPreferences(Utils.LOGIN_SUCCESS, MODE_PRIVATE);
        String UID = UIDPreferences.getString("UID", "");

        //Sắp xếp thứ tự
        SharedPreferences sortPreferences = context.getSharedPreferences(Utils.SHARE_PREFERENCES_APP, Context.MODE_PRIVATE);
        String sortOrder = sortPreferences.getString("sorting", "sortByName");
        String sortDirection = sortPreferences.getString("direction", "ascending");
        String order = null;

        switch (sortOrder) {
            case "sortByName":
                if(sortDirection.equals("ascending")){
                    order = Utils.COLUMN_SONG_TITLE + " ASC";
                }
                else {
                    order = Utils.COLUMN_SONG_TITLE + " DESC";
                }
                break;

            case "sortByArtist":
                if(sortDirection.equals("ascending")){
                    order = Utils.COLUMN_SONG_ARTIST + " ASC";
                }
                else {
                    order = Utils.COLUMN_SONG_ARTIST + " DESC";
                }
                break;

            case "sortByDate":
                if(sortDirection.equals("ascending")){
                    order = Utils.COLUMN_SONG_DATE_ADD + " ASC";
                }
                else {
                    order = Utils.COLUMN_SONG_DATE_ADD + " DESC";
                }

                break;

            case "sortByDuration":
                if(sortDirection.equals("ascending")){
                    order = Utils.COLUMN_SONG_DURATION + " ASC";
                }
                else {
                    order = Utils.COLUMN_SONG_DURATION + " DESC";
                }

                break;
        }


        ArrayList<Music> favoriteList = new ArrayList<>();
        MusicDBHelper musicDBHelper = new MusicDBHelper(context);
        SQLiteDatabase db = musicDBHelper.getReadableDatabase();
        try {
            Cursor cs = db.rawQuery("Select * from " + Utils.TABLE_FAVORITE + " WHERE " + Utils.COLUMN_USER_UID + " =?" + " ORDER BY " + order, new String[]{UID});

            cs.moveToFirst();

            while (!cs.isAfterLast()) {
                int songID = cs.getInt(1);
                String album = cs.getString(2);
                String title = cs.getString(3);
                String artist = cs.getString(4);
                int date = cs.getInt(5);
                int duration = cs.getInt(6);
                String path = cs.getString(7);

                favoriteList.add(new Music(songID, path, title, artist, album, duration, date));
                cs.moveToNext();
            }

            cs.close();
            db.close();
        } catch (Exception e) {

        }


        return favoriteList;
    }


    //Xóa item
    public static boolean favoriteDelete(Context context, int id) {
        MusicDBHelper musicDBHelper = new MusicDBHelper(context);
        SQLiteDatabase sqLiteDatabase = musicDBHelper.getWritableDatabase();

        int rs = sqLiteDatabase.delete(Utils.TABLE_FAVORITE, Utils.COLUMN_SONG_ID + "=?", new String[]{Integer.toString(id)});

        return (rs > 0);
    }


    //Kiểm tra tồn tại trong database hay không
    public static boolean existInDatabase(int ID) {
        if (!UID.equals("")) {
            if(favoriteFile != null){
                for (Music song : favoriteFile) {
                    if (song.getId() == ID) {
                        return true;
                    }
            }
                return false;
            }
            return false;
        } else {
            return false;
        }

    }

    public static void scanDatabase(Context context) {
        for (Music song : favoriteFile) {
            boolean exist = scanEachData(song);

            if(!exist){
                if(favoriteDelete(context, song.getId())){
                    favoriteFile = getAll(context);
                }

            }
        }

    }

    private static boolean scanEachData(Music music) {
        for (Music song :  musicFile) {
            if (song.getId() == music.getId()) {
                return true;
            }
        }
        return false;
    }

    //Thêm vào yêu thích
    public static void addFavorite(Context context, View view, ArrayList<Music> list, int postion) {
        int id = list.get(postion).getId();
        String path = list.get(postion).getPath();
        String title = list.get(postion).getTitle();
        String artist = list.get(postion).getArtist();
        String album = list.get(postion).getAlbum();
        int duration = list.get(postion).getDuration();
        long date = list.get(postion).getDate();

        Music favoriteData = new Music(id, path, title, artist, album, duration, date);

        long dbId = favortieInsert(context, favoriteData);
        if (dbId > 0) {
            Snackbar.make(view, "Thêm yêu thích thành công", Snackbar.LENGTH_LONG).show();
            favoriteFile = getAll(context);

        } else {
            Snackbar.make(view, "Thêm yêu thích thất bại", Snackbar.LENGTH_LONG).show();
        }


    }


    //Xóa khỏi yêu thích
    public static boolean deleteFavorite(Context context, View view, ArrayList<Music> list, int position) {
        boolean rs = favoriteDelete(context, list.get(position).getId());
        if (rs) {
            Snackbar.make(view, "Bỏ yêu thích thành công", Snackbar.LENGTH_LONG).show();
            favoriteFile = getAll(context);
            return true;
        } else {
            Toast.makeText(context, "Bỏ yêu thích thất bại", Toast.LENGTH_SHORT).show();
            return false;
        }
    }


//    public static ArrayList<Music> getAllAudio(Context context) {
//
//        MusicDBHelper musicDBHelper = new MusicDBHelper(context);
//        SQLiteDatabase sqLiteDatabase = musicDBHelper.getWritableDatabase();
//
//        ArrayList<Music> AudioList = new ArrayList<>();
//
//        try {
//
//            ArrayList<String> duplicate = new ArrayList<>();
//            albumFile.clear();
//
//            Uri uriSong = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
//
//
//            String[] projection = {
//                    MediaStore.MediaColumns._ID,
//                    MediaStore.Audio.Media.ALBUM,
//                    MediaStore.Audio.Media.TITLE,
//                    MediaStore.Audio.AudioColumns.ARTIST,
//
//                    MediaStore.MediaColumns.DATE_ADDED,
//                    MediaStore.Audio.Media.DURATION,
//                    MediaStore.Audio.Media.DATA, //Path
//            };
//
//
//            Cursor cursor = context.getContentResolver().query(uriSong, projection, MediaStore.Audio.Media.IS_MUSIC + " != 0", null, MediaStore.Audio.Media.TITLE_KEY + " COLLATE NOCASE DESC");
//
//            cursor.moveToLast();
//            if (cursor != null) {
//                while (cursor.moveToPrevious()) {
//                    String id = cursor.getString(0);
//                    String album = cursor.getString(1);
//                    String title = cursor.getString(2);
//                    String artist = cursor.getString(3);
//                    String date = cursor.getString(4);
//                    String duration = cursor.getString(5);
//                    String path = cursor.getString(6);
//
//
//                    Music musicFile = new Music(Integer.parseInt(id), path, title, artist, album, Integer.parseInt(duration), Long.parseLong(date));
//                    songInsert(sqLiteDatabase, musicFile);
//
////                //Take log.e to check
//                    Log.e("Path: " + path, "Album: " + album);
//
//                    AudioList.add(musicFile);
//                    if (!duplicate.contains(album)) {
//                        albumFile.add(musicFile);
//                        duplicate.add(album);
//                    }
//
//                }
//                cursor.close();
//
//            }
//            return AudioList;
//
//        } catch (Exception e) {
//            return AudioList;
//        }
//
//    }
//
//
//    public static ArrayList<Music> audioOrder(Context context) {
//
//        //Sắp xếp thứ tự
//        SharedPreferences sortPreferences = context.getSharedPreferences(Utils.SHARE_PREFERENCES_APP, Context.MODE_PRIVATE);
//        String sortOrder = sortPreferences.getString("sorting", "sortByName");
//        String order = null;
//
//        ArrayList<String> duplicate = new ArrayList<>();
//        albumFile.clear();
//
//        switch (sortOrder) {
//            case "sortByName":
//                if (currentPage != null && currentPage.equals("Album")) {
//                    order = Utils.COLUMN_SONG_ALBUM + " ASC";
//                } else {
//                    order = Utils.COLUMN_SONG_TITLE + " ASC";
//                }
//
//                break;
//
//            case "sortByArtist":
//                order = Utils.COLUMN_SONG_ARTIST + " ASC";
//                break;
//
//            case "sortByDate":
//                order = Utils.COLUMN_SONG_DATE_ADD + " DESC";
//                break;
//
//            case "sortByDuration":
//                order = Utils.COLUMN_SONG_DURATION + " ASC";
//                break;
//        }
//
//        ArrayList<Music> musicSort = new ArrayList<>();
//
//        MusicDBHelper musicDBHelper = new MusicDBHelper(context);
//        SQLiteDatabase db = musicDBHelper.getReadableDatabase();
//
//        try {
//            Cursor cursor = db.rawQuery("Select * from " + Utils.TABLE_MUSICLIST + " ORDER BY " + order, null);
//
//            while (cursor.moveToNext()) {
//                int id = cursor.getInt(0);
//                String album = cursor.getString(1);
//                String title = cursor.getString(2);
//                String artist = cursor.getString(3);
//                long date = cursor.getLong(4);
//                int duration = cursor.getInt(5);
//                String path = cursor.getString(6);
//
//
//                Music musicFile = new Music(id, path, title, artist, album, duration, date);
//
////                //Take log.e to check
//                Log.e("Path: " + path, "Album: " + album);
//
//                musicSort.add(musicFile);
//
//                if (!duplicate.contains(album)) {
//                    albumFile.add(musicFile);
//                    duplicate.add(album);
//                }
//            }
//            cursor.close();
//        } catch (Exception e) {
//
//        }
//
//        return musicSort;
//    }
}
