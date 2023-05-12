package com.example.gatrangon.Login_Register.Data.FavoriteList;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gatrangon.Login_Register.Data.AlbumArt;
import com.example.gatrangon.Login_Register.Data.SQLite.MusicDataQuery;
import com.example.gatrangon.Login_Register.Data.Value.Favorite;
import com.example.gatrangon.Login_Register.Data.Value.Music;
import com.example.gatrangon.R;
import com.example.gatrangon.ui.Activity.PlayerActivity;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.MyViewHolder> {

    Context context;
    public static ArrayList<Music> favoriteListAdapter;
    AlbumArt albumArt = new AlbumArt();
    public FavoriteAdapter(Context context, ArrayList<Music> favoriteList){
        this.favoriteListAdapter = favoriteList;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        //Nạp layout cho View biểu diễn phần tử
        View view = LayoutInflater.from(context).inflate(R.layout.music_item,parent,false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteAdapter.MyViewHolder holder, int position) {
        try{
            DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
            //Lấy từng item của dữ liệu
            holder.song_name.setText(favoriteListAdapter.get(position).getTitle());
            holder.author_name.setText(favoriteListAdapter.get(position).getArtist());
            holder.date.setText("Ngày cài: " + dateFormat.format(new Date(favoriteListAdapter.get(position).getDate() * 1000L)));

            byte[] image;
            try{
                image = albumArt.getAlbumArt(favoriteListAdapter.get(position).getPath());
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
                    intent.putExtra("sender", "favorite");
                    intent.putExtra("Position", holder.getAdapterPosition());
                    context.startActivity(intent);
                }
            });

            menuOption(holder, position);
        }
        catch (Exception e){

        }

    }

    private void menuOption(FavoriteAdapter.MyViewHolder holder, int position){
        //Menu
        holder.menuMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PopupMenu popupMenu = new PopupMenu(context, view);
                popupMenu.getMenuInflater().inflate(R.menu.more_popup, popupMenu.getMenu());

                popupMenu.getMenu().findItem(R.id.delete).setVisible(false);
                popupMenu.getMenu().findItem(R.id.favorite).setVisible(false);

                popupMenu.show();
                popupMenu.setOnMenuItemClickListener((item) -> {
                    switch (item.getItemId()) {
                        case R.id.favoriteDelete:
                            if(MusicDataQuery.deleteFavorite(context,view,favoriteListAdapter,position)){
                                resetData();
                            }
                            break;
                    }
                    return true;
                });
            }
        });
    }


    void resetData() {
        favoriteListAdapter.clear();
        favoriteListAdapter.addAll(MusicDataQuery.getAll(context));
        notifyDataSetChanged();
    }


    @Override
    public int getItemCount() {
        try{
            return favoriteListAdapter.size();
        }
        catch (Exception e){
            return 0;
        }
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{

        TextView song_name,author_name, date;
        ImageView album_art, menuMore;
        Favorite favorite;
        public MyViewHolder(@NonNull View itemView){
            super(itemView);
            song_name = itemView.findViewById(R.id.music_name);
            author_name = itemView.findViewById(R.id.music_author);
            album_art = itemView.findViewById(R.id.music_image);
            menuMore = itemView.findViewById(R.id.more);
            date = itemView.findViewById(R.id.music_date);
            favorite = new Favorite();
        }
    }


    //Cập nhật search file
    public void updateList(ArrayList<Music> musicSearch){
        favoriteListAdapter = new ArrayList<>();
        favoriteListAdapter.addAll(musicSearch);
        notifyDataSetChanged();
    }
}
