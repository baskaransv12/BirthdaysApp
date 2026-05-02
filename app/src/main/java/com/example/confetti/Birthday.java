package com.example.confetti;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "birthdays_table")
public class Birthday {
    @PrimaryKey(autoGenerate = true)
    public int id;
    private String name;
    private String dob;
    private byte[] photo;

    public Birthday (String name, String dob, byte[] photo) {
        this.name = name;
        this.dob = dob;
        this.photo = photo;
    }

//    public Birthday(String name, String dob,byte[]  img) {
//        this.name = name;
//        this.dob = dob;
//        this.photo = img;
//    }

    public String getName() {
        return this.name;
    }

    public String getDob() {
        return this.dob;
    }
    public byte[] getPhoto() {
        return this.photo;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDob(String dob) {
        this.dob = dob;

    }

    public void setPhoto(byte[] img) {
        this.photo = img;

    }

    public void updateBirthdayInDatabase  (Birthday birthday) {
        this.name = birthday.name;
        this.dob = birthday.dob;
        this.photo = birthday.photo;
    }

    // Getters and setters

}
