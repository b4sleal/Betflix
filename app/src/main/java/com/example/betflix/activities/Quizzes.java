package com.example.betflix.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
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
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

public class Quizzes extends AppCompatActivity
        implements QuizListFragment.OnQuizSelectedListener,
        QuizListInfoFragment.OnQuizTestListener {

    private boolean isTablet;
    private NotificationsAdapter adapter;
    private RecyclerView notif_overlay;
    private QuizManager quizManager;
    MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        getWindow().setNavigationBarColor(getColor(R.color.app_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));
        setupToolbar();
        setSupportActionBar(findViewById(R.id.main_toolbar));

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
                        .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                        .commit();
            }
        }

        Betflix.notifications().createTempContainer(this, R.id.notification_overlay_container);

    }

    public void setupToolbar() {
        BetflixToolbar tb = new BetflixToolbar(findViewById(R.id.main_toolbar));
        tb.updateProfileIcon(this);
        tb.listen(new BetflixToolbar.ToolbarListener() {
            @Override public void onBackClick() {onBackPressed();}
            @Override public void onLogoClick() {}
            @Override public void onNotifClick() {}
            @Override public void onProfileClick() {}
        });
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
                    .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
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
                if (quiz.reward == 0) return;
                quizManager.showNotif(quiz, quiz.status == Quiz.Status.COMPLETED);
            }

            if (quiz.status == Quiz.Status.COMPLETED && quiz.reward > 0) {
                quizManager.addReward(quiz);
                quiz.setReward(0);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.help) {
            showHelpDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    public boolean onCreateOptionsMenu (Menu m) {
        getMenuInflater().inflate(R.menu.help_menu, m);
        return true;
    }

    private void showHelpDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Help")
                .setMessage(
                        "Author: Team Betflix\n" +
                                "Version: 1.0.0\n\n" +
                                "Instructions:\n" +
                                "- Navigate using the bottom menu.\n" +
                                "- Tap the icons at the top to open notifications or profile.\n" +
                                "- Tap the back button to navigate back, or exit app.\n" +
                                "- Click the link card to learn, click a quiz to begin, earn rewards!"
                )
                .setPositiveButton("OK", null)
                .show();
    }
}