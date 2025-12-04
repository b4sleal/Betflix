package com.example.betflix.core.models;

public class Belonging {
    public int id;
    public String title;
    public String icon;
    public int amount;
    public boolean sold = false;

    public Belonging(String title, String icon, int amount) {
        this.title = title;
        this.icon = icon;
        this.amount = amount;
    }

    public Belonging setSold() {
        this.sold = true;
        return this;
    }
}
