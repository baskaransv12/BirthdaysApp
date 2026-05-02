package com.example.confetti;


import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

@Database(entities = {Birthday.class}, version = 3)
public abstract class BDDbClass extends RoomDatabase {

    public abstract BirthdayDao birthdayDao();

    private static BDDbClass instance;

    public static synchronized BDDbClass getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    BDDbClass.class,
                    "person_database"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}