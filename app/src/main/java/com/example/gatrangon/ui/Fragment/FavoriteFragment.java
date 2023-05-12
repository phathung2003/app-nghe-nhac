package com.example.gatrangon.ui.Fragment;

import static com.example.gatrangon.Login_Register.Data.SQLite.MusicDataQuery.scanDatabase;
import static com.example.gatrangon.MainActivity.favoriteFile;


import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.gatrangon.Login_Register.Data.FavoriteList.FavoriteAdapter;
import com.example.gatrangon.R;

public class FavoriteFragment extends Fragment {
    RecyclerView recyclerView;

    //Static để update danh sách
    public static FavoriteAdapter favoriteAdapter;
    TextView empty;
    public  FavoriteFragment(){
        //Cần Constructor trống
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_favorite, container, false);

        recyclerView = view.findViewById(R.id.favorite_List);
        empty = view.findViewById(R.id.emptyFragment);
        recyclerView.setHasFixedSize(true);



        if(!(favoriteFile.size() == 0)){
            scanDatabase(view.getContext());
            empty.setVisibility(View.GONE);
            favoriteAdapter = new FavoriteAdapter(getContext(),favoriteFile);
            recyclerView.setAdapter(favoriteAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext(),RecyclerView.VERTICAL, false));
        }
        else{
            empty.setVisibility(View.VISIBLE);
        }
        return view;
    }

}