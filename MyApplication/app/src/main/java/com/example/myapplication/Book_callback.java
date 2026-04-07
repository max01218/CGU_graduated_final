package com.example.myapplication;

import android.widget.ImageView;
import android.widget.TextView;

public interface Book_callback {

    void onBookItemClick(int pos, ImageView book_container, ImageView book_icon, TextView book_name);
}
