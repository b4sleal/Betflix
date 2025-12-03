package com.example.betflix.activities;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.notifications.NotificationsAdapter;
import com.example.betflix.ui.quiz.Quiz;
import com.example.betflix.ui.quiz.QuizManager;
import com.example.betflix.ui.quiz.QuizTestInfoFragment;
import com.example.betflix.ui.quiz.QuizTestResultFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

public class QuizTest extends AppCompatActivity
        implements QuizTestInfoFragment.OnQuizTestInfoListener,
        QuizTestResultFragment.OnQuizTestResultListener {

    private Quiz quiz;
    private int quizId;
    private int current = 0;
    private QuizManager quizManager;
    private NotificationsAdapter adapter;
    private RecyclerView notif_overlay;
    private boolean isTablet;
    MaterialToolbar toolbar;

    private TextView questionStatus;
    private TextView questionProgressText;
    private LinearProgressIndicator progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_test);
        getWindow().setNavigationBarColor(getColor(R.color.app_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));
        setupToolbar();
        setSupportActionBar(findViewById(R.id.main_toolbar));

        isTablet = findViewById(R.id.quiz_test_container) != null;
        quizManager = Betflix.quizzes();
        quizId = getIntent().getIntExtra("quiz_id", -1);
        quiz = quizManager.getQuizList().get(quizId - 1);

        Intent data = new Intent();
        data.putExtra("quiz_id", quiz.id);
        setResult(RESULT_OK, data);

        if (current == 0 && isTablet) findViewById(R.id.quiz_test_info_container).setVisibility(View.INVISIBLE);
        if (quiz.status != Quiz.Status.ACTIVE) quiz.setAnswers("");
        if (quiz.status != Quiz.Status.COMPLETED) quiz.setStatus(Quiz.Status.ACTIVE);

        current = quiz.answers.size();

        // Bind header UI
        questionStatus = findViewById(R.id.question_status);
        questionProgressText = findViewById(R.id.question_progress_text);
        progressBar = findViewById(R.id.question_progress);
        progressBar.post(() -> progressBar.setProgress(0));

        findViewById(R.id.exit).setOnClickListener(v -> finish());
        findViewById(R.id.exit_icon).setOnClickListener(v -> finish());

        showQuestion();
        updateProgress();
    }

    private void showQuestion() {
        QuizTestInfoFragment info = QuizTestInfoFragment.newInstance(quizId, current);

        if (isTablet) {
            // Left side
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_test_container, info)
                    .commit();

            // Right side — blank initial
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_test_info_container,
                            QuizTestResultFragment.newInstance(quiz.id, Quiz.Answer.EMPTY, current))
                    .commit();

        } else {
            // Phone — single container
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_test, info)
                    .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                    .commit();
        }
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

    @Override
    public void onAnswerSubmitted(Quiz.Answer result) {
        QuizTestResultFragment r = QuizTestResultFragment.newInstance(quizId, result, current + 1);
        current++;

        if (isTablet) {
             getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_test_info_container, r)
                     .runOnCommit(() -> {
                         findViewById(R.id.quiz_test_info_container).setVisibility(View.VISIBLE);
                     })
                    .commit();
        } else {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.quiz_test, r)
                    .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                    .commit();
        }

        updateProgress();
    }

    @Override
    public void quizComplete() {
        int pass = (int) Math.ceil(quiz.questions.size() * 0.7);
        int score = 0;

        for (int i = 0; i < quiz.questions.size(); i++)
            if (quiz.compareAnswers(quiz.answers.get(i), i)) score += 1;

        if (score == quiz.questions.size())
            Betflix.badges().badgeComplete("Quiz Whiz");

        if (score >= pass) {
            if (quiz.status != Quiz.Status.COMPLETED)
                quiz.setTimestamp(System.currentTimeMillis());

            Betflix.badges().badgeComplete("Curious Learner");

            quiz.setStatus(Quiz.Status.COMPLETED);
            Quiz nextQuiz = quizManager.nextQuiz(quizId);

            if (nextQuiz != null) nextQuiz.setStatus(Quiz.Status.AVAILABLE);
            else Betflix.badges().badgeComplete("Scholar");

        } else quiz.setStatus(Quiz.Status.FAILED);

        finish(); // done quiz → exit activity
    }

    @Override
    public void onPause() {
        super.onPause();
        if (current >= quiz.questions.size()) quizComplete();
    }

    @Override
    public void onNextQuestionRequested() {
        if (isTablet) findViewById(R.id.quiz_test_info_container).setVisibility(View.INVISIBLE);

        showQuestion();
    }

    private void updateProgress() {
        int total = quiz.questions.size();
        int pct = (int) ((current * 100f) / total);

        questionStatus.setText("Question " + current + "/" + total);
        questionProgressText.setText(pct + "%");

        progressBar.post(() ->
                ObjectAnimator.ofInt(progressBar, "progress", progressBar.getProgress(), pct)
                        .setDuration(1500)
                        .start());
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
                                "- Select, Multiple Choice, and True/False. Score 70% to pass!"
                )
                .setPositiveButton("OK", null)
                .show();
    }
}