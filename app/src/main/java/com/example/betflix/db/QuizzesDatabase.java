package com.example.betflix.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import com.example.betflix.core.models.Quiz;

import java.util.ArrayList;
import java.util.List;

public class QuizzesDatabase {
    private final BetflixDatabase helper;
    Context context;

    public QuizzesDatabase(Context context, BetflixDatabase helper) {
        this.context = context;
        this.helper = helper;
    }

    public interface Callback {
        void onDone(List<Quiz> quiz);
    }

    public void loadAllAsync(Callback callback) {
        new loadAllTask(callback).execute();
    }

    private class loadAllTask extends AsyncTask<Void, Void, List<Quiz>> {
        private final QuizzesDatabase.Callback callback;

        loadAllTask(QuizzesDatabase.Callback callback) {
            this.callback = callback;
        }

        @Override
        protected List<Quiz> doInBackground(Void... voids) {
            List<Quiz> list = new ArrayList<>();

            try (SQLiteDatabase db = helper.getReadableDatabase();
                 Cursor c = db.rawQuery("SELECT * FROM quizzes ORDER BY id ASC", null)) {

                if (c.moveToFirst()) {
                    do {
                        Quiz b = new Quiz(
                                Quiz.Status.valueOf(c.getString(c.getColumnIndexOrThrow("status"))))
                                .setId(c.getInt(c.getColumnIndexOrThrow("id")))
                                .setAnswers(c.getString(c.getColumnIndexOrThrow("answers")))
                                .setTimestamp(c.getLong(c.getColumnIndexOrThrow("timestamp")));

                                list.add(b);
                    } while (c.moveToNext());
                }
            }

            return list;
        }

        @Override
        protected void onPostExecute(List<Quiz> result) {
            if (callback != null) {
                callback.onDone(result);
            }
        }
    }

    public void upsertQuiz(Quiz quiz) {
        new UpsertQuizTask(quiz).execute();
    }

    private class UpsertQuizTask extends AsyncTask<Void, Void, Void> {
        Quiz quiz;

        UpsertQuizTask(Quiz quiz) {
            this.quiz = quiz;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                ContentValues cv = new ContentValues();
                cv.put("id", quiz.id);
                cv.put("status", quiz.status.toString());
                cv.put("answers", Quiz.parseDoubleArrayString(quiz.answers));
                cv.put("timestamp", quiz.timestamp);

                db.replace("quizzes", null, cv);
            }
            return null;
        }
    }

    public void resetQuizAsync(int quizId) {
        new ResetQuizTask(quizId).execute();
    }

    private class ResetQuizTask extends AsyncTask<Void, Void, Void> {
        int quizId;

        ResetQuizTask(int quizId) {
            this.quizId = quizId;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                    ContentValues cv = new ContentValues();
                    cv.put("quiz_id", quizId);
                    cv.put("status", "AVAILABLE");
                    cv.put("answers", "");
                    cv.put("timestamp", 0);

                    db.replace("quizzes", null, cv);
            }
            return null;
        }
    }
}