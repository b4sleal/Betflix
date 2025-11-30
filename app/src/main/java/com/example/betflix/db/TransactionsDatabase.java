package com.example.betflix.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;

import com.example.betflix.ui.dashboard.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionsDatabase {
    private final BetflixDatabase helper;

    public TransactionsDatabase(Context context, BetflixDatabase helper) {
        this.helper = helper;
    }

    public interface Callback {
        void onDone(List<Transaction> transactions);
    }

    public void loadAllAsync(Callback callback) {
        new LoadTask(callback).execute();
    }

    private class LoadTask extends AsyncTask<Void, Void, List<Transaction>> {
        private final Callback callback;

        LoadTask(Callback callback) {
            this.callback = callback;
        }

        @Override
        protected List<Transaction> doInBackground(Void... voids) {
            List<Transaction> list = new ArrayList<>();

            try (SQLiteDatabase db = helper.getReadableDatabase();
                 Cursor c = db.rawQuery("SELECT * FROM transactions ORDER BY id DESC", null)) {

                if (c.moveToFirst()) {
                    do {
                        Transaction t = new Transaction(Transaction.Type.valueOf(c.getString(c.getColumnIndexOrThrow("type"))));
                        t.id = c.getInt(c.getColumnIndexOrThrow("id"));
                        t.amount = c.getInt(c.getColumnIndexOrThrow("amount"));
                        t.newBal = c.getInt(c.getColumnIndexOrThrow("newbal"));
                        t.source = c.getString(c.getColumnIndexOrThrow("source"));
                        t.category = c.getString(c.getColumnIndexOrThrow("category"));
                        t.timestamp = c.getLong(c.getColumnIndexOrThrow("timestamp"));
                        // wagers can be added later if serialized

                        list.add(t);
                    } while (c.moveToNext());
                }
            }

            return list;
        }

        @Override
        protected void onPostExecute(List<Transaction> transactions) {
            if (callback != null) callback.onDone(transactions);
        }
    }

    public void insert(Transaction t) {
        new InsertTask(t).execute();
    }

    private class InsertTask extends AsyncTask<Void, Void, Void> {
        private final Transaction t;

        InsertTask(Transaction t) {
            this.t = t;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                ContentValues values = new ContentValues();
                values.put("type", t.type.name());
                values.put("amount", t.amount);
                values.put("newbal", t.newBal);
                values.put("source", t.source);
                values.put("category", t.category);
                values.put("timestamp", t.timestamp);
                values.put("wagers", t.wagers);

                // wagers could be serialized as JSON string if needed
                db.insert("transactions", null, values);
            }
            return null;
        }
    }
}