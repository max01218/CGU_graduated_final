package com.example.myapplication;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class bookAdapter extends RecyclerView.Adapter<bookAdapter.bookviewholder> {

    List<book> data;
    Book_callback callback;

    public bookAdapter(List<book> data, Book_callback callback) {
        this.data = data;
        this.callback = callback;
    }

    @NonNull
    @Override
    public bookviewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_book, parent, false);
        return new bookviewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull bookviewholder holder, int position) {
        Glide.with(holder.itemView.getContext())
                .load(data.get(position).getBook_icon())
                .transforms(new CenterCrop(), new RoundedCorners(16))
                .into(holder.book_icon);

        if(holder instanceof bookviewholder){
            bookviewholder bookviewholder = holder;
            bookviewholder.book_name.setText(data.get(position).getBook_name());
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class bookviewholder extends RecyclerView.ViewHolder {

        ImageView book_bg;
        ImageView book_icon;
        TextView book_name;
        //Button read_button;

        public bookviewholder(@NonNull View itemView){
            super(itemView);

            book_bg = itemView.findViewById(R.id.book_bg);
            book_icon = itemView.findViewById(R.id.book_icon);
            book_name = itemView.findViewById(R.id.book_name);
            //read_button = itemView.findViewById(R.id.read_button);

           itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    callback.onBookItemClick(getAdapterPosition(), book_bg, book_icon, book_name);
                }
            });
        }
    }
}
