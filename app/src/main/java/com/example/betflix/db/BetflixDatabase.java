package com.example.betflix.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BetflixDatabase extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "betflix.db";
    public static final int DATABASE_VERSION = 3;

    public BetflixDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE notifications (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "type TEXT, " +
                        "iconRes INTEGER, " +
                        "title TEXT, " +
                        "description TEXT, " +
                        "badgeText TEXT" + ")"
        );

        db.execSQL(
                "CREATE TABLE transactions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "amount INTEGER," +
                        "newbal INTEGER," +
                        "type TEXT," +
                        "source TEXT," +
                        "category TEXT," +
                        "wagers TEXT," +
                        "timestamp INTEGER" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE money_sources (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "title TEXT UNIQUE," +
                        "amount INTEGER," +
                        "max INTEGER" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE belongings (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "amount INTEGER," +
                        "title TEXT UNIQUE," +
                        "sold BOOLEAN" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE quizzes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "status TEXT, " +
                        "answers TEXT, " +
                        "timestamp INTEGER DEFAULT 0" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE roul_rolls (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "color INTEGER, " +
                        "number INTEGER" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS notifications");
        db.execSQL("DROP TABLE IF EXISTS transactions");
        db.execSQL("DROP TABLE IF EXISTS money_sources");
        db.execSQL("DROP TABLE IF EXISTS belongings");
        db.execSQL("DROP TABLE IF EXISTS settings");
        db.execSQL("DROP TABLE IF EXISTS complete_badges");
        db.execSQL("DROP TABLE IF EXISTS quizzes");
        db.execSQL("DROP TABLE IF EXISTS roul_rolls");

        onCreate(db);
    }
}
