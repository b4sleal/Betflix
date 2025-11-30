package com.example.betflix.ui.quiz;

import android.content.Context;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.notifications.Notification;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;

public class QuizManager {
    private final Context context;
    private final List<Quiz> quizList = new ArrayList<>();
    public QuizManager(Context context) {
        this.context = context;

        for (int i = 1; i <= 5; i ++ ) {
            String key = "quiz" + i;

            Quiz quiz = new Quiz(Quiz.Status.UNAVAILABLE)
                    .setId(i)
                    .setTitle(getString(key + "_name"))
                    .setDescription(getString(key + "_description"))
                    .setEduLink(getString(key + "_edulink"))
                    .setIcon(getDrawable(getString(key + "_icon")))
                    .setReward(Integer.parseInt(getString(key + "_reward")))
                    .setQuestions(getString(key + "_questions"))
                    .setOptions(getString(key + "_options"))
                    .setSolutions(getString(key + "_solutions"));

            quizList.add(quiz);
        }

        quizList.get(0).setStatus(Quiz.Status.AVAILABLE);
    }

    public void loadAsync(Runnable callback) {
        Betflix.quizzesDb().loadAllAsync(quizzes -> {
            if (quizzes.isEmpty()) {
                for (Quiz q: quizList)
                   Betflix.quizzesDb().upsertQuiz(q);
            } else {
                for (Quiz q: quizzes) {

                    Quiz quiz = quizList.get(q.id - 1)
                            .setStatus(q.status)
                            .setAnswers(q.answers)
                            .setTimestamp(q.timestamp);

                    if (q.status == Quiz.Status.COMPLETED) quiz.setReward(0);
                }
            }

            callback.run();
        });
    }

    public List<Quiz> getQuizList() { return quizList; }

    public void saveQuiz(Quiz quiz) {
        Betflix.quizzesDb().upsertQuiz(quiz);
    }

    public Quiz nextQuiz(int quizId) {
        if (quizId != quizList.size()) {
            return quizList.get(quizId);
        } else {
            return null;
        }
    }

    public void addReward(Quiz quiz) {
        Betflix.transaction().quiz(quiz.reward, quiz.title);
    }

    public void addAwareness(Quiz quiz) {

    }

    public void showNotif(Quiz quiz, boolean pass) {
        CardData.Type type = pass ? CardData.Type.INFO : CardData.Type.CRITICAL;
        String title = pass ? "Quiz Completed!" : "Quiz Failed!";
        String title2 = "Quiz " + quiz.title + (pass ? " Completed!" : " Failed!");
        String description = pass ? "Good job!" : "Nice try!";
        String description2 = pass ?
                "Congratulations on passing! You've been awarded $" + quiz.reward + " in your wallet! The next quiz is available to learn and take!"
                : "You didnt meet the requirements to pass this quiz, a link is posted if you wish to learn more and try again!";
        Notification data1 = new Notification(type)
                .setTitle(title)
                .setDescription(description)
                .setIconRes(R.drawable.book);

        Notification data2 = new Notification(data1)
                .setTitle(title2)
                .setDescription(description2);

        if (pass) data1.setBadgeText("+$" + quiz.reward);
        if (pass) data2.setBadgeText("+$" + quiz.reward);

        Betflix.notifications().show(data1, data2);
    }

    private int getDrawable(String name) {
        return context
                .getResources()
                .getIdentifier(name, "drawable", context.getPackageName());
    }

    private String getString(String name) {
        return context.getString(context
                .getResources()
                .getIdentifier(name, "string", context.getPackageName()));
    }
}