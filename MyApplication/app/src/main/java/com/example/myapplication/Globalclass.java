package com.example.myapplication;

import android.app.Application;

import java.util.ArrayList;


public class Globalclass extends Application {
    private String email;
    ArrayList<String> file_name = new ArrayList<String>();


    public String getEmail() { return email;}

    public void setEmail(String email) {this.email = email;}

    public ArrayList<String> getFile_name() {
        return file_name;
    }

    public void setFile_name(ArrayList<String> file_name) {
        this.file_name = file_name;
    }
}
