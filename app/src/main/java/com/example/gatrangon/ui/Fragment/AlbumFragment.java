package com.example.gatrangon.ui.Fragment;

import static com.example.gatrangon.MainActivity.albumFile;


import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gatrangon.Login_Register.Data.AlbumList.AlbumAdapter;
import com.example.gatrangon.R;

public class AlbumFragment extends Fragment {
    RecyclerView recyclerView;
    public static AlbumAdapter albumAdapter;

    public AlbumFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_album, container, false);

        recyclerView = view.findViewById(R.id.Album_List);
        recyclerView.setHasFixedSize(true);

        if(!(albumFile.size() < 1)){
            albumAdapter = new AlbumAdapter(getContext(),albumFile);
            recyclerView.setAdapter(albumAdapter);
            recyclerView.setLayoutManager(new GridLayoutManager(getContext(),calculateNoOfColumns(getContext())));
        }
        return view;
    }

    //Hàm xử lý số lượng cột dựa trên kích thước màn hình
    public static int calculateNoOfColumns(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        float dpWidth = displayMetrics.widthPixels / displayMetrics.density;

        //Width của 1 grid là 170: Có thể đổi dựa vào kích thuóc width của grid
        int numberOfColumn = (int) (dpWidth / 150);

        return numberOfColumn;
    }
}