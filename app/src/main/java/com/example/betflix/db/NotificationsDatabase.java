package com.example.betflix.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;

import com.example.betflix.ui.common.CardData;
import com.example.betflix.core.models.Notification;

import java.util.ArrayList;
import java.util.List;

public class NotificationsDatabase {

    private final BetflixDatabase helper;

    public NotificationsDatabase(Context context, BetflixDatabase helper) {
        this.helper = helper;
    }

    public interface Callback {
        void onDone(List<Notification> notifications);
    }

    public void loadAllAsync(Callback callback) {
        new LoadTask(callback).execute();
    }

    private class LoadTask extends AsyncTask<Void, Void, List<Notification>> {
        private final Callback callback;

        LoadTask(Callback callback) {
            this.callback = callback;
        }

        @Override
        protected List<Notification> doInBackground(Void... voids) {
            List<Notification> list = new ArrayList<>();

            try (SQLiteDatabase db = helper.getReadableDatabase();
                 Cursor c = db.rawQuery("SELECT * FROM notifications ORDER BY id DESC", null)) {

                if (c.moveToFirst()) {
                    do {
                        Notification n = new Notification(
                                CardData.Type.valueOf(c.getString(c.getColumnIndexOrThrow("type")))
                        );

                        n.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                        n.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
                        n.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
                        n.setBadgeText(c.getString(c.getColumnIndexOrThrow("badgeText")));
                        n.setIconRes(c.getInt(c.getColumnIndexOrThrow("iconRes")));

                        list.add(n);
                    } while (c.moveToNext());
                }
            }
            return list;
        }

        @Override
        protected void onPostExecute(List<Notification> notifications) {
            if (callback != null) {
                callback.onDone(notifications);
            }
        }
    }

    public void insert(Notification notification) {
        new InsertTask(notification).execute();
    }

    private class InsertTask extends AsyncTask<Void, Void, Void> {
        private final Notification notification;

        InsertTask(Notification notification) {
            this.notification = notification;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                ContentValues values = new ContentValues();
                values.put("type", notification.type.name());
                values.put("title", notification.title);
                values.put("description", notification.description);
                values.put("badgeText", notification.badgeText);
                values.put("iconRes", notification.iconRes);

                db.insert("notifications", null, values);
            }
            return null;
        }
    }

    public void deleteById(int id) {
        new DeleteTask(id).execute();
    }

    private class DeleteTask extends AsyncTask<Void, Void, Void> {
        private final int id;

        DeleteTask(int id) {
            this.id = id;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                db.delete("notifications", "id = ?", new String[] {String.valueOf(id)});
            }
            return null;
        }
    }
}