package com.example.betflix.core.models;

public class MoneySource {
    public String title;
    public String icon;
    public int amount;
    public int max;
    public boolean active = false;
    public long careerTimestamp;

    public MoneySource(String title, String icon, int amount, int max) {
        this.title = title;
        this.icon = icon;
        this.amount = amount;
        this.max = max;
    }

    public MoneySource setActive(boolean active) {
        this.active = active;
        return this;
    }
}
