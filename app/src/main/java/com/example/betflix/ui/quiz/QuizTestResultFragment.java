package com.example.betflix.ui.quiz;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.core.models.Quiz;
import com.example.betflix.databinding.FragmentQuizTestResultBinding;
import com.example.betflix.ui.common.CardData;

public class QuizTestResultFragment extends Fragment {
    public interface OnQuizTestResultListener {
        void onNextQuestionRequested();
        void quizComplete();
    }

    private OnQuizTestResultListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnQuizTestResultListener) {
            listener = (OnQuizTestResultListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnQuizTestResultListener");
        }
    }

    FragmentQuizTestResultBinding b;
    int current;
    Quiz quiz;

    public static QuizTestResultFragment newInstance(int quizId, Quiz.Answer result, int current) {
        Bundle args = new Bundle();
        args.putString("quiz_result", result.toString());
        args.putInt("quiz_current", current);
        args.putInt("quiz_id", quizId);
        QuizTestResultFragment f = new QuizTestResultFragment();
        f.setArguments(args);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle saved) {
        b = FragmentQuizTestResultBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedState) {
        super.onViewCreated(v, savedState);
        String res = getArguments().getString("quiz_result");
        current = getArguments().getInt("quiz_current");
        int quizId = getArguments().getInt("quiz_id");
        quiz = Betflix.quizzes().getQuizList().get(quizId - 1);
        Quiz.Answer result = Quiz.Answer.valueOf(res);

        if (result == Quiz.Answer.CORRECT) {
            applyCorrectTheme();
        } else if (result == Quiz.Answer.WRONG){
            applyWrongTheme();
        }

        boolean last = current >= quiz.questions.size();

        b.nextQuestion.setText(last ? R.string.finish : R.string.next);
        b.nextQuestion.setOnClickListener(c -> {
            if (last) listener.quizComplete();
            else listener.onNextQuestionRequested();
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        if (current >= quiz.questions.size()) listener.quizComplete();
    }

    // ------------------------------------------------
    // GREEN SUCCESS THEME
    // ------------------------------------------------
    private void applyCorrectTheme() {
        int green = getColor(R.color.quiz_green);
        int greenBG = getColor(R.color.quiz_green_transparent); // #3300bc7d
        int outline = getColor(R.color.card_outline);

        // background card
        b.badgesContainer.setCardBackgroundColor(greenBG);
        b.badgesContainer.setStrokeColor(outline);

        // icon card
        b.iconCard.setStrokeColor(getColor(R.color.badge_fill));
        b.icon.setBackgroundColor(green);
        b.icon.setImageResource(R.drawable.circle_check);

        // X icon stays grey
        b.iconx.setColorFilter(getColor(R.color.grey_text_light));

        b.title.setText(R.string.correct);
        b.title.setTextColor(green);

        // points / reward
        b.points.setText(R.string._10_points);
        b.points.setTextColor(green);

        b.reward.setText("+$5");
        b.reward.setTextColor(green);

        // divider
        b.divider.setBackgroundColor(outline);

        // button
        b.nextQuestion.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));

        // edu card (green type)
        b.eduCard.setTitle(getString(R.string.educational_fact));
        b.eduCard.data.setType(CardData.Type.LEARN);
        b.eduCard.setIcon(R.drawable.brain);
        b.eduCard.bind(b.eduCard.data);
    }

    // ------------------------------------------------
    // RED FAILURE THEME
    // ------------------------------------------------
    private void applyWrongTheme() {
        int red = getColor(R.color.quiz_red);        // #dc2549
        int redBG = getColor(R.color.quiz_red_transparent); // #44dc2549
        int outline = getColor(R.color.card_outline);

        b.badgesContainer.setCardBackgroundColor(redBG);
        b.badgesContainer.setStrokeColor(outline);

        b.iconCard.setStrokeColor(getColor(R.color.badge_fill));
        b.icon.setBackgroundColor(red);
        b.icon.setImageResource(R.drawable.x);

        b.title.setText("Incorrect!");
        b.title.setTextColor(red);

        b.points.setText("-0 points");
        b.points.setTextColor(red);

        b.reward.setText("-$0");
        b.reward.setTextColor(red);

        b.divider.setBackgroundColor(getColor(R.color.quiz_red_divider)); // #77dc2549

        b.nextQuestion.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));

        // edu card (red type)
        b.eduCard.setTitle(getString(R.string.good_try));
        b.eduCard.data.setType(CardData.Type.CRITICAL);
        b.eduCard.setIcon(R.drawable.book);
        b.eduCard.setDescription(getString(R.string.wrong_trouble));
        b.eduCard.bind(b.eduCard.data);
    }

    // safe helper
    private int getColor(int id) {
        return requireContext().getResources().getColor(id);
    }
}