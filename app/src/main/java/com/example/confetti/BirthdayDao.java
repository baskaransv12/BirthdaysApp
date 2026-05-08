package com.example.confetti;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BirthdayDao {

    @Insert
    long insert(Birthday bd);

    @Update
    void update(Birthday bd);

    @Query("SELECT * FROM birthdays_table WHERE id = :id")
    Birthday getBirthdayById(int id);

    @Query("SELECT * FROM birthdays_table")
    List<Birthday> getAllBirthdays();

    @Delete
    void delete(Birthday bd);

    @Query("DELETE FROM birthdays_table")
    void deleteAllBirthdays();
}
