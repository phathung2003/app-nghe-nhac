package com.example.gatrangon.Login_Register.Data.SQLite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gatrangon.Login_Register.Data.Value.Utils;

//         MusicDBHelper kế thừa từ SQLiteOpenHelper
public class MusicDBHelper extends SQLiteOpenHelper {
    //Generate -> Implement Methods ( Hết )
    //Generate -> Constructor ( Bất kỳ cái nào )
    private static final String DATABASE_NAME = Utils.DATABASE_NAME;
    private static final int DATABASE_VERSION = 1;

    //Chỉ dùng Context
    public MusicDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }


    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String CREATE_FAVORTIE_TABLE = "CREATE TABLE " + Utils.TABLE_FAVORITE + "("
                + Utils.COLUMN_USER_UID + " STRING, "
                + Utils.COLUMN_SONG_ID + " INT, "
                + Utils.COLUMN_SONG_ALBUM + " TEXT, "
                + Utils.COLUMN_SONG_TITLE + " TEXT, "
                + Utils.COLUMN_SONG_ARTIST + " TEXT, "
                + Utils.COLUMN_SONG_DATE_ADD + " INT, "
                + Utils.COLUMN_SONG_DURATION + " INT, "
                + Utils.COLUMN_SONG_PATH + " TEXT,"
                + " PRIMARY KEY(" + Utils.COLUMN_USER_UID +"," + Utils.COLUMN_SONG_ID + ")"
                +")";

        sqLiteDatabase.execSQL(CREATE_FAVORTIE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + Utils.TABLE_FAVORITE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + Utils.TABLE_MUSICLIST);
        onCreate(sqLiteDatabase);
    }
}