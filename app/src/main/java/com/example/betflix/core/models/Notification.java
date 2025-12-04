package com.example.betflix.core.models;

import com.example.betflix.ui.common.CardData;

public class Notification {
    public int id;
    public String title;
    public String description;
    public int iconRes;
    public String badgeText;
    public CardData.Type type;
    public boolean animate = true;
    public long timestamp;

    public Notification(CardData.Type type) {
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    public Notification(Notification data) {
        this.id = data.id;
        this.title = data.title;
        this.description = data.description;
        this.badgeText = data.badgeText;
        this.iconRes = data.iconRes;
        this.type = data.type;
        this.timestamp = System.currentTimeMillis();
    }

    public Notification setId(int id) { this.id = id; return this; }
    public Notification setType(CardData.Type type) { this.type = type; return this; }
    public Notification setTitle(String title) { this.title = title; return this; }
    public Notification setDescription(String description) { this.description = description; return this; }
    public Notification setBadgeText(String badgeText) { this.badgeText = badgeText; return this; }
    public Notification setIconRes(int iconRes) { this.iconRes = iconRes; return this; }
}