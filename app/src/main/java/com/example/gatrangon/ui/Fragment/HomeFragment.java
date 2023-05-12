package com.example.gatrangon.ui.Fragment;

import android.os.Bundle;
import static com.example.gatrangon.MainActivity.musicFile;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gatrangon.ui.MusicList.MusicAdapter;
import com.example.gatrangon.R;

public class HomeFragment extends Fragment {
    RecyclerView recyclerView;

    //Static để update danh sách
    public static MusicAdapter musicAdapter;
    public  HomeFragment(){
        //Cần Constructor trống
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.Main_List);
        recyclerView.setHasFixedSize(true);


        if(musicFile != null && !(musicFile.size() == 0)){
            musicAdapter = new MusicAdapter(getContext(),musicFile);
            recyclerView.setAdapter(musicAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext(),RecyclerView.VERTICAL, false));
        }
        return view;
    }
}