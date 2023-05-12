package com.example.gatrangon.ui.MusicList;

import static com.example.gatrangon.MainActivity.albumFile;
import static com.example.gatrangon.MainActivity.currentPage;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.BaseColumns;
import android.provider.MediaStore;

import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.Login_Register.Data.Value.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LoadMusicFile implements BaseColumns {
    //Đọc file
    public static void getAllAudio(Context context, Map<Integer,Music> musicMap) {
        try {
            Uri uriSong = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

            String[] projection = {
                    MediaStore.Audio.Media._ID,

                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.AudioColumns.ARTIST,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.MediaColumns.DATE_ADDED,
                    MediaStore.Audio.Media.DATA, //Path
            };

          Cursor cursor = context.getContentResolver().query(uriSong, projection, MediaStore.Audio.Media.IS_MUSIC + " != 0", null, MediaStore.Audio.Media.TITLE_KEY + " COLLATE NOCASE DESC");

              if (cursor != null) {
                  while (cursor.moveToNext()) {
                      String id = cursor.getString(0);
                      String album = cursor.getString(1);
                      String title = cursor.getString(2);
                      String artist = cursor.getString(3);
                      String duration = cursor.getString(4);
                      String date = cursor.getString(5);
                      String path = cursor.getString(6);

                      Music musicFile = new Music(Integer.parseInt(id), path, title, artist, album, Integer.parseInt(duration), Integer.parseInt(date));
                      musicMap.put(musicFile.getId(),musicFile);

                  }
                  cursor.close();
              }
          }
        catch (Exception e) {
        }
    }

    public static ArrayList<Music> getSort(Context context, Map<Integer,Music> musicMap) {
        ArrayList<Music> AudioList = new ArrayList<>();
        ArrayList<String> duplicate = new ArrayList<>();
        albumFile.clear();

        //Sắp xếp thứ tự
        SharedPreferences sharedPreferences = context.getSharedPreferences(Utils.SHARE_PREFERENCES_APP, Context.MODE_PRIVATE);
        String sortOrder = sharedPreferences.getString("sorting", "sortByName");
        String sortDirection = sharedPreferences.getString("direction", "ascending");

        Set<Map.Entry<Integer,Music>> entrySet = musicMap.entrySet();

        List<Map.Entry<Integer,Music>> list = new ArrayList<>(entrySet);
        Collections.sort(list, new Comparator<Map.Entry<Integer, Music>>() {
            @Override
            public int compare(Map.Entry<Integer, Music> o1, Map.Entry<Integer, Music> o2) {
//
                if(!currentPage.equals("Album")){
                    switch (sortDirection) {
                        case "ascending":
                            switch (sortOrder) {
                                case "sortByName":
                                    return o1.getValue().getTitle().compareTo(o2.getValue().getTitle());

                                case "sortByArtist":
                                    return o1.getValue().getArtist().compareTo(o2.getValue().getArtist());

                                case "sortByDate":
                                    return o1.getKey().compareTo(o2.getKey());

                                case "sortByDuration":
                                    return o1.getValue().getDuration() - o2.getValue().getDuration();
                            }

                        case "decreasing":
                            switch (sortOrder) {
                                case "sortByName":
                                    return o2.getValue().getTitle().compareTo(o1.getValue().getTitle());

                                case "sortByArtist":
                                    return o2.getValue().getArtist().compareTo(o1.getValue().getArtist());

                                case "sortByDate":
                                    return o2.getKey().compareTo(o1.getKey());

                                case "sortByDuration":
                                    return o2.getValue().getDuration() - o1.getValue().getDuration();
                            }
                    }
                }
                else {
                    switch (sortDirection) {
                        case "ascending":
                            switch (sortOrder) {
                                case "sortByName":
                                    return o1.getValue().getAlbum().compareTo(o2.getValue().getAlbum());

                                case "sortByArtist":
                                    return o1.getValue().getArtist().compareTo(o2.getValue().getArtist());
                            }

                        case "decreasing":
                            switch (sortOrder) {
                                case "sortByName":
                                    return o2.getValue().getAlbum().compareTo(o1.getValue().getAlbum());

                                case "sortByArtist":
                                    return o2.getValue().getArtist().compareTo(o1.getValue().getArtist());
                            }
                    }
                }
                return 0;
            }
        });

        list.forEach(music -> {
            AudioList.add(music.getValue());
            if(sortOrder.equals("sortByName")){
                if (!duplicate.contains(music.getValue().getAlbum())) {
                    albumFile.add(music.getValue());
                    duplicate.add(music.getValue().getAlbum());
                }
            }
            if(currentPage.equals("Album")){
                if(sortOrder.equals("sortByArtist")){
                    if (!duplicate.contains(music.getValue().getArtist())) {
                        albumFile.add(music.getValue());
                        duplicate.add(music.getValue().getArtist());
                    }
                }
            }

        });
        return AudioList;
    }
}
