package com.example.betflix.ui.quiz;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentQuizTestInfoBinding;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class QuizTestInfoFragment extends Fragment {

    public interface OnQuizTestInfoListener {
        void onAnswerSubmitted(Quiz.Answer answer);
    }

    private OnQuizTestInfoListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnQuizTestInfoListener) {
            listener = (OnQuizTestInfoListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnQuizTestInfoListener");
        }
    }

    FragmentQuizTestInfoBinding b;

    int quizId;
    int currentQuestion;

    Quiz quiz;
    Quiz.Type type;
    List<String> optionList;         // options for this question
    List<String> solutionList;       // correct answer indexes as strings
    Set<Integer> selected = new HashSet<>(); // selected answers

    public static QuizTestInfoFragment newInstance(int quizId, int currentQuestion) {
        Bundle args = new Bundle();
        args.putInt("quiz_id", quizId);
        args.putInt("current", currentQuestion);
        QuizTestInfoFragment f = new QuizTestInfoFragment();
        f.setArguments(args);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle saved) {
        b = FragmentQuizTestInfoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        quizId = getArguments().getInt("quiz_id");
        currentQuestion = getArguments().getInt("current");

        quiz = Betflix.quizzes().getQuizList().get(quizId - 1);

        type = quiz.types.get(currentQuestion);
        optionList = quiz.options.get(currentQuestion);
        solutionList = quiz.solutions.get(currentQuestion);

        setupUI();
        setupClicks();

        b.submitAnswer.setOnClickListener(click -> {
            if (selected.isEmpty()) return;
            clickable(false);
            evaluateAnswer();
        });
    }

    private void clickable(boolean click) {
        b.cardOpt1.setClickable(click);
        b.cardOpt2.setClickable(click);
        b.cardOpt3.setClickable(click);
        b.cardOpt4.setClickable(click);
        b.submitAnswer.setClickable(click);
    }

    // ------------------------------
    // 1. Fill UI with real question
    // ------------------------------
    private void setupUI() {
        b.questionText.setText(quiz.questions.get(currentQuestion));

        // Options always exist in optionList
        b.opt1Text.setText(optionList.get(0));
        b.opt2Text.setText(optionList.get(1));
        if (optionList.size() > 2) b.opt3Text.setText(optionList.get(2));
        if (optionList.size() > 3) b.opt4Text.setText(optionList.get(3));

        // TRUE / FALSE → hide bottom options
        if (type == Quiz.Type.TRUE_OR_FALSE) {
            b.cardOpt3.setVisibility(View.GONE);
            b.cardOpt4.setVisibility(View.GONE);
        } else {
            b.cardOpt3.setVisibility(View.VISIBLE);
            b.cardOpt4.setVisibility(View.VISIBLE);
        }

        updateVisuals();
    }

    // ------------------------------
    // 2. Handle tapping options
    // ------------------------------
    private void setupClicks() {

        b.cardOpt1.setOnClickListener(v -> selectOption(0));
        b.cardOpt2.setOnClickListener(v -> selectOption(1));

        if (type != Quiz.Type.TRUE_OR_FALSE) {
            b.cardOpt3.setOnClickListener(v -> selectOption(2));
            b.cardOpt4.setOnClickListener(v -> selectOption(3));
        }
    }

    private void selectOption(int index) {

        if (type == Quiz.Type.SELECT || type == Quiz.Type.TRUE_OR_FALSE) {
            // Single-select → clear all first
            selected.clear();
            selected.add(index);
        }
        else if (type == Quiz.Type.MULTIPLE_CHOICE) {
            // Toggle
            if (selected.contains(index))
                selected.remove(index);
            else
                selected.add(index);
        }

        updateVisuals();
    }

    // ------------------------------
    // 3. Update UI (checked / selected)
    // ------------------------------
    private void updateVisuals() {

        setOptionUI(b.cardOpt1, b.opt1Button, selected.contains(0));
        setOptionUI(b.cardOpt2, b.opt2Button, selected.contains(1));

        if (type != Quiz.Type.TRUE_OR_FALSE) {
            setOptionUI(b.cardOpt3, b.opt3Button, selected.contains(2));
            setOptionUI(b.cardOpt4, b.opt4Button, selected.contains(3));
        }
    }

    private void setOptionUI(MaterialCardView card, android.widget.ImageView icon, boolean active) {
        if (active) {
            card.setCardBackgroundColor(getResources().getColor(R.color.light_blue_bg));
            card.setStrokeColor(getResources().getColor(R.color.light_blue));
            icon.setImageResource(type == Quiz.Type.MULTIPLE_CHOICE ? R.drawable.radio_checked2 : R.drawable.radio_checked);
        } else {
            card.setCardBackgroundColor(getResources().getColor(R.color.card_background_inner));
            card.setStrokeColor(getResources().getColor(R.color.card_outline));
            icon.setImageResource(type == Quiz.Type.MULTIPLE_CHOICE ? R.drawable.radio_unchecked2 : R.drawable.radio_unchecked);
        }
    }

    // ------------------------------
    // 4. Evaluate answer and notify parent
    // ------------------------------
    private void evaluateAnswer() {
        // Convert selection to List<String> to store in quiz.answers
        List<String> answerStore = new ArrayList<>();
        for (int i : selected) answerStore.add(String.valueOf(i + 1));
        quiz.answers.add(answerStore);

        boolean isCorrect = quiz.compareAnswers(answerStore, currentQuestion);
        Quiz.Answer result = isCorrect ? Quiz.Answer.CORRECT : Quiz.Answer.WRONG;

        listener.onAnswerSubmitted(result);
    }
}