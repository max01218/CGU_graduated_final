package com.example.myapplication;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityOptionsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import androidx.core.util.Pair;

public class book_page extends AppCompatActivity implements Book_callback {

    private RecyclerView rvBooks;
    private bookAdapter bookAdapter;
    private List<book> data;

    Toolbar toolbar;

    @Override
    protected void onCreate(Bundle saveInstance){
        super.onCreate(saveInstance);
        setContentView(R.layout.activity_book_page);

        toolbar = findViewById(R.id.toolbar);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(book_page.this, Main_page.class));
            }
        });

        initViews();
        initDataBooks();
        setupBookAdapter();
    }

    private void setupBookAdapter(){
        bookAdapter = new bookAdapter(data, this);
        rvBooks.setAdapter(bookAdapter);
    }

    private void initDataBooks(){
        data = new ArrayList<>();

        File dir = new File("/data/user/0/com.example.myapplication/files/");
        File[] files = dir.listFiles();
        String str;
//        System.out.println(files.length);

        ArrayList<String> file_name = new ArrayList<String>();
        for (int i = 0; i < files.length ; i++)
        {
            str = files[i].getName().substring(0, files[i].getName().indexOf("."));
            file_name.add(str);
//            file_name.add(files[i].getName());
//            Log.d("filenames", "filename :" + file_name.get(i));
        }

        int size = files.length ;
        int i = 0;
        while (size != 0){
            if(!file_name.get(i).isEmpty()){
                book book = new book(file_name.get(i), R.drawable.book_icon);
                data.add(book);
            }
            size--;
            i++;
        }
        file_name.clear();
    }

    private void initViews(){
        rvBooks = findViewById(R.id.rv_books);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    public void onBookItemClick(int pos, ImageView book_container ,ImageView book_icon, TextView book_name){
        Intent intent = new Intent(this, book_content_page.class);
        intent.putExtra("bookObject", data.get(pos));

        Pair<View, String> p1 = Pair.create((View)book_container,"containerTN");
        Pair<View, String> p2 = Pair.create((View)book_icon,"bookTN");
        Pair<View, String> p3 = Pair.create((View)book_name,"bookNameTN");

        ActivityOptionsCompat optionsCompat = ActivityOptionsCompat.makeSceneTransitionAnimation(this, p1, p2, p3);

        //startActivity(intent, optionsCompat.toBundle());

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN){
            startActivity(intent, optionsCompat.toBundle());
        }
        else {
            startActivity(intent);
        }

    }
}
