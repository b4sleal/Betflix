package com.example.betflix.core.models;

public class Badge {
    public enum Type { MINI, LARGE, POPUP }
    public String title;
    public String description;
    public String eduText;
    public String link;
    public int icon;
    public String date = "";
    public Type type = Type.MINI;
    public boolean completed = false;
    public long timestamp;

    public Badge(String title, String description, String eduText, String link, int icon) {
        this.title = title;
        this.description = description;
        this.eduText = eduText;
        this.link = link;
        this.icon = icon;
    }

    public Badge(Badge data) {
        if (data == null) {
            throw new IllegalArgumentException("Badge copy constructor received null");
        }
        this.title = data.title;
        this.description = data.description;
        this.eduText = data.eduText;
        this.link = data.link;
        this.icon = data.icon;
        this.date = data.date;
        this.type = data.type;
        this.completed = data.completed;
    }

    public Badge setType(Type type) {
        this.type = type;
        return this;
    }

    public Badge setTitle(String title) { this.title = title; return this; }
    public Badge setDescription(String description) { this.description = description; return this; }
    public Badge setEduText(String eduText) { this.eduText = eduText; return this; }
    public Badge setLink(String link) { this.link = link; return this; }
    public Badge setIcon(int icon) { this.icon = icon; return this; }
    public Badge setDate(String date) { this.date = date; return this; }
    public Badge setCompleted(boolean completed) { this.completed = completed; return this; }
}