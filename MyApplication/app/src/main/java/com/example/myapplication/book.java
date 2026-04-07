package com.example.myapplication;

import java.io.Serializable;

public class book implements Serializable {

    private String book_name, reading_rate, concentration;
    private int book_index, book_icon;

    public book(String book_name, int book_icon) {
        this.book_name = book_name;
        this.book_icon = book_icon;
    }

    public book(String book_name, String reading_rate, String concentration, int book_index, int book_icon) {
        this.book_name = book_name;
        this.reading_rate = reading_rate;
        this.concentration = concentration;
        this.book_index = book_index;
        this.book_icon = book_icon;
    }

    public String getBook_name() {
        return book_name;
    }

    public void setBook_name(String book_name) {
        this.book_name = book_name;
    }

    public String getReading_rate() {
        return reading_rate;
    }

    public void setReading_rate(String reading_rate) {
        this.reading_rate = reading_rate;
    }

    public String getConcentration() {
        return concentration;
    }

    public void setConcentration(String concentration) {
        this.concentration = concentration;
    }

    public int getBook_index() {
        return book_index;
    }

    public void setBook_index(int book_index) {
        this.book_index = book_index;
    }

    public int getBook_icon() {
        return book_icon;
    }

    public void setBook_icon(int book_icon) {
        this.book_icon = book_icon;
    }
}
