package com.example.betflix.ui.common;

public class CardData{
    public enum Type { CRITICAL, SUCCESS, BADGE_UNLOCKED, INFO, STAT, LEARN, LINK, TRANSACTION, GAME}
    public String title = "";
    public String description = "";
    public String badgeText = "";
    public String button1Text = "";
    public String button2Text = "";
    public String subtextText = "";
    public String subtextBadge = "";
    public String link = "";
    public int iconRes = 0;
    public int subtextIconRes = 0;
    public Type type;

    public CardData(Type type) { this.type = type; }

    public void setType(Type type) {
        if (type == null) return;
        this.type = type;
    }

    public void setTitle(String title) {
        if (title == null) return;
        this.title = title;
    }

    public void setDescription(String description) {
        if (description == null) return;
        this.description = description;
    }

    public void setBadgeText(String badgeText) {
        if (badgeText == null) return;
        this.badgeText = badgeText;
    }

    public void setButtonText(String button1Text, String button2Text) {
        if (button1Text != null) this.button1Text = button1Text;
        if (button2Text != null) this.button2Text = button2Text;
    }

    public void setSubtext(int subtextIconRes, String subtextBadge, String subtextText) {
        if (subtextIconRes != 0) this.subtextIconRes = subtextIconRes;
        if (subtextBadge != null) this.subtextBadge = subtextBadge;
        if (subtextText != null) this.subtextText = subtextText;
    }

    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }

    public void setLink(String link) {
        if (link != null) this.link = link;
    }
}