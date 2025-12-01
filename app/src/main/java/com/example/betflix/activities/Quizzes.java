package com.example.betflix.activities;

import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.notifications.NotificationsAdapter;
import com.example.betflix.ui.quiz.*;

import java.util.ArrayList;

public class Quizzes extends AppCompatActivity
        implements QuizListFragment.OnQuizSelectedListener,
        QuizListInfoFragment.OnQuizTestListener {

    private boolean isTablet;
    private NotificationsAdapter adapter;
    private RecyclerView notif_overlay;
    private QuizManager quizManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        getWindow().setNavigationBarColor(getColor(R.color.navbar_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));

        isTablet = findViewById(R.id.quiz_detail_container) != null;
        quizManager = Betflix.quizzes();

        if (savedInstanceState == null) {
            if (isTablet) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.quiz_list_container, new QuizListFragment())
                        .commit();
                // Tablet default detail message or blank fragment
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.quiz_detail_container, QuizListInfoFragment.newInstance(1))
                        .commit();
            } else {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.quiz_container, new QuizListFragment())
                        .commit();
            }
        }

        Betflix.notifications().createTempContainer(this, R.id.notification_overlay_container);

//        notif_overlay = findViewById(R.id.notification_overlay_container);
//
//        notif_overlay.setLayoutManager(new LinearLayoutManager(this));
//        notif_overlay.setItemAnimator(null);
//
//        adapter = new NotificationsAdapter(this, new ArrayList<>());
//        notif_overlay.setAdapter(adapter);
//        Betflix.notifications().attachTempAdapter(adapter);
//        Betflix.notifications().listen(notif ->
//                notif_overlay.post(() -> notif_overlay.scrollToPosition(0))
//        );
    }

    // User selected a quiz from the list
    @Override
    public void onQuizSelected(int quizId) {
        QuizListInfoFragment info = QuizListInfoFragment.newInstance(quizId);

        if (isTablet) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_list_container, new QuizListFragment())
                    .commit();

            // Replace right side (tablet)
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_detail_container, info)
                    .commit();

        } else {
            // Replace full screen (phone)
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_container, info)
                    .addToBackStack(null)
                    .commit();
        }
    }

    // User pressed "Begin Quiz"
    @Override
    public void onQuizTest(int quizId) {
        // LAUNCH THE NEW ACTIVITY (no fragments here anymore)
        Intent intent = new Intent(this, QuizTest.class);
        intent.putExtra("quiz_id", quizId);
        startActivityForResult(intent, 10);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 10)  {
            int quizId = data.getIntExtra("quiz_id", -1);
            Quiz quiz = quizManager.getQuizList().get(quizId - 1);
            Quiz nextQuiz = quizManager.nextQuiz(quizId);
            quizManager.saveQuiz(quiz);

            if (nextQuiz != null) quizManager.saveQuiz(nextQuiz);
            if (quiz.status == Quiz.Status.COMPLETED || quiz.status == Quiz.Status.FAILED) {
                quizManager.showNotif(quiz, quiz.status == Quiz.Status.COMPLETED);
            }

            if (quiz.status == Quiz.Status.COMPLETED) {
                quizManager.addReward(quiz);
                quiz.setReward(0);
            }
        }
    }
}