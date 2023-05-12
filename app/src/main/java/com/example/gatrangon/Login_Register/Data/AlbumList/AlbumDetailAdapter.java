package com.example.gatrangon.Login_Register.Data.AlbumList;

import static com.example.gatrangon.MainActivity.UID;
import static com.example.gatrangon.MainActivity.firstTime;

import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gatrangon.Login_Register.Data.SQLite.MusicDataQuery;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.Login_Register.Data.AlbumArt;
import com.example.gatrangon.R;
import com.example.gatrangon.ui.Activity.PlayerActivity;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class AlbumDetailAdapter extends RecyclerView.Adapter<AlbumDetailAdapter.MyHolder> {
    private Context context;
    public static ArrayList<Music> albumList;
    private AlbumArt albumArt = new AlbumArt();
    View view;

    public AlbumDetailAdapter(Context context, ArrayList<Music> albumFile){
        this.context = context;
        this.albumList = albumFile;
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        view = LayoutInflater.from(context).inflate(R.layout.music_item,parent,false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");

        //Lấy từng item của dữ liệu
        holder.song_name.setText(albumList.get(position).getTitle());
        holder.author_name.setText(albumList.get(position).getArtist());
        holder.date.setText("Ngày cài: " + dateFormat.format(new Date(albumList.get(position).getDate() * 1000L)));
        byte[] image;
        try{
            image = albumArt.getAlbumArt(albumList.get(position).getPath());
        }
        catch (Exception e){
            image = null;
        }

        if(image != null){
            Glide.with(context).asBitmap().load(image).into(holder.album_art);
        }
        else{
            Glide.with(context).load(R.drawable.music_note).into(holder.album_art);
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, PlayerActivity.class);
                intent.putExtra("sender", "albumDetail");
                intent.putExtra("Position", holder.getAdapterPosition());
                context.startActivity(intent);
            }
        });

        menuOption(holder, position);
    }

    @Override
    public int getItemCount() {return albumList.size();}

    public class MyHolder extends RecyclerView.ViewHolder{
        TextView song_name, author_name, date;
        ImageView album_art, menuMore;
        public MyHolder(@NonNull View view){
            super(view);
            song_name = itemView.findViewById(R.id.music_name);
            author_name = itemView.findViewById(R.id.music_author);
            album_art = itemView.findViewById(R.id.music_image);
            menuMore = itemView.findViewById(R.id.more);
            date = itemView.findViewById(R.id.music_date);

        }
    }

    public void menuOption(AlbumDetailAdapter.MyHolder holder, int position) {
        //Menu
        holder.menuMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(context, view);
                popupMenu.getMenuInflater().inflate(R.menu.more_popup, popupMenu.getMenu());



                if(!UID.equals("")){
                    popupMenu.getMenu().findItem(R.id.favorite).setVisible(true);
                    popupMenu.getMenu().findItem(R.id.favoriteDelete).setVisible(true);

                    int id = albumList.get(position).getId();

                    if(MusicDataQuery.existInDatabase(id)) {
                        popupMenu.getMenu().findItem(R.id.favorite).setVisible(false);
                    }
                    else {
                        popupMenu.getMenu().findItem(R.id.favoriteDelete).setVisible(false);
                    }

                }
                else {
                    popupMenu.getMenu().findItem(R.id.favorite).setVisible(false);
                    popupMenu.getMenu().findItem(R.id.favoriteDelete).setVisible(false);
                }





                popupMenu.show();
                popupMenu.setOnMenuItemClickListener((item) -> {
                    switch (item.getItemId()) {
                        case R.id.delete:
                            deleteFile(holder.getAdapterPosition(), view);
                            break;

                        case R.id.favorite:
                            MusicDataQuery.addFavorite(context,view,albumList,position);
                            break;

                        case R.id.favoriteDelete:
                            MusicDataQuery.deleteFavorite(context,view,albumList,position);
                            break;
                    }
                    return true;
                });
            }
        });
    }

    private void deleteFile(int position, View view) {

        String id = Integer.toString(albumList.get(position).getId());

        Uri contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, Long.parseLong(id));
        System.out.println("ID Delete Stuff: " + albumList.get(position).getId());
        System.out.println("ID Delete Stuff: " + albumList.get(position).getTitle());
        System.out.println("ID Delete Stuff: " + albumList.get(position).getPath());

        File file = new File(albumList.get(position).getPath());

        boolean deleted = file.delete();
        if (deleted) {
            context.getContentResolver().delete(contentUri, null, null);
            albumList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, albumList.size());
            Snackbar.make(view, "Đã xóa thành công", Snackbar.LENGTH_LONG).show();

            firstTime = true;
        }

        //Có thể nằm trong thẻ SD
        else {
            Snackbar.make(view, "Xóa thất bại", Snackbar.LENGTH_LONG).show();
        }

    }
}
