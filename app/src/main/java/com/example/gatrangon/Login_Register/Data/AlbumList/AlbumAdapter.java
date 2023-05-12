package com.example.gatrangon.Login_Register.Data.AlbumList;

import static com.example.gatrangon.MainActivity.albumFile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gatrangon.Login_Register.Data.AlbumArt;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.Login_Register.Data.Value.Utils;
import com.example.gatrangon.R;
import com.example.gatrangon.ui.Activity.AlbumDetailActivity;

import java.util.ArrayList;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.MyHolder> {
    private Context context;
    private ArrayList<Music> albumList;
    private AlbumArt albumArt = new AlbumArt();
    View view;
    String sortOrder;

    public AlbumAdapter(Context context, ArrayList<Music> albumList) {
        this.context = context;
        this.albumList = albumList;

        SharedPreferences sharedPreferences = context.getSharedPreferences(Utils.SHARE_PREFERENCES_APP, Context.MODE_PRIVATE);
        sortOrder = sharedPreferences.getString("sorting", "sortByName");

        System.out.println("Kich thuoc Album: " + albumFile.size());
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        view = LayoutInflater.from(context).inflate(R.layout.album_item, parent, false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        //Lấy từng item của dữ liệu
        holder.album_name.setText(albumList.get(position).getAlbum());
        holder.album_author.setText(albumList.get(position).getArtist());
        holder.album_author.setSelected(true);
        holder.album_name.setSelected(true);

        byte[] image;
        try {
            image = albumArt.getAlbumArt(albumList.get(position).getPath());
        } catch (Exception e) {
            image = null;
        }

        if (image != null) {
            Glide.with(context).asBitmap().load(image).into(holder.album_image);
        } else {
            Glide.with(context).load(R.drawable.music_note).into(holder.album_image);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, AlbumDetailActivity.class);
                intent.putExtra("albumName", albumList.get(holder.getAdapterPosition()).getAlbum());
                context.startActivity(intent);

            }
        });
    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    public class MyHolder extends RecyclerView.ViewHolder {
        ImageView album_image;
        TextView album_name, album_author;

        public MyHolder(@NonNull View view) {
            super(view);
            album_image = itemView.findViewById(R.id.album_image);
            album_name = itemView.findViewById(R.id.album_name);
            album_author = itemView.findViewById(R.id.album_artist);
        }
    }

    //Cập nhật search file
    public void updateList(ArrayList<Music> musicSearch) {
        albumList = new ArrayList<>();
        albumList.addAll(musicSearch);
        notifyDataSetChanged();
    }
}
