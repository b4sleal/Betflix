package com.example.betflix.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import android.os.AsyncTask;
import com.example.betflix.core.models.Belonging;

import java.util.ArrayList;
import java.util.List;

public class BelongingsDatabase {

    private final BetflixDatabase helper;

    public BelongingsDatabase(Context context, BetflixDatabase helper) {
        this.helper = helper;
    }

    public interface Callback {
        void onDone(List<Belonging> belongings);
    }

    public void loadAllAsync(Callback callback) {
        new LoadTask(callback).execute();
    }

    private class LoadTask extends AsyncTask<Void, Void, List<Belonging>> {
        private final Callback callback;

        LoadTask(Callback callback) {
            this.callback = callback;
        }

        @Override
        protected List<Belonging> doInBackground(Void... voids) {
            List<Belonging> list = new ArrayList<>();
            try (SQLiteDatabase db = helper.getReadableDatabase();
                 Cursor c = db.rawQuery("SELECT * FROM belongings ORDER BY id ASC", null)) {

                if (c.moveToFirst()) {
                    do {
                        Belonging b = new Belonging(
                                c.getString(c.getColumnIndexOrThrow("title")),
                                "", // icon can be mapped in UI layer
                                c.getInt(c.getColumnIndexOrThrow("amount"))
                        );
                        b.sold = c.getInt(c.getColumnIndexOrThrow("sold")) != 0;
                        list.add(b);
                    } while (c.moveToNext());
                }
            }
            return list;
        }

        @Override
        protected void onPostExecute(List<Belonging> result) {
            if (callback != null) {
                callback.onDone(result);
            }
        }
    }

    public void replace(Belonging b) {
        new ReplaceTask(b).execute();
    }

    private class ReplaceTask extends AsyncTask<Void, Void, Void> {
        private final Belonging b;

        ReplaceTask(Belonging b) {
            this.b = b;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                ContentValues values = new ContentValues();
                values.put("title", b.title);
                values.put("amount", b.amount);
                values.put("sold", b.sold ? 1 : 0);
                db.replace("belongings", null, values);
            }
            return null;
        }
    }
}