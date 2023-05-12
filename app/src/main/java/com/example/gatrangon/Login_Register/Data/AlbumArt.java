package com.example.gatrangon.Login_Register.Data;

import android.media.MediaMetadataRetriever;

public class AlbumArt {
    public byte[] getAlbumArt (String uri){
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        retriever.setDataSource(uri);
        byte[]art = retriever.getEmbeddedPicture();

        try{
            retriever.release();
        }
        catch (Exception e){
        }

        return art;
    }
}
