package com.cov.orderbooking.RoomDb;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {ItemResponseObject.class},version = 8,exportSchema = false)
public abstract class LocalDataBase extends RoomDatabase {

    private static LocalDataBase instance;

    public abstract  LocalSave getLocalSaveDao();

    public static synchronized LocalDataBase getInstance(Context context){
        if (instance == null){
            instance = Room.databaseBuilder(context.getApplicationContext(),LocalDataBase.class
            ,"LocalDataBase").allowMainThreadQueries().fallbackToDestructiveMigration().build();
        }
        return instance;
    }

}
