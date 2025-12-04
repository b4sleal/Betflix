package com.example.betflix.ui.quiz;

import android.content.Context;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.core.utils.Util;
import com.example.betflix.core.managers.QuizManager;
import com.example.betflix.core.models.Quiz;
import com.example.betflix.databinding.FragmentQuizListBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;


public class QuizListFragment extends Fragment {

    FragmentQuizListBinding binding;
    private OnQuizSelectedListener listener;
    private QuizManager quizManager;
    private LinearLayout quizContainer;
    public interface OnQuizSelectedListener {
        void onQuizSelected(int quizId);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnQuizSelectedListener) {
            listener = (OnQuizSelectedListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnQuizSelectedListener");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentQuizListBinding.inflate(inflater, container, false);
        quizManager = Betflix.quizzes();

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        quizContainer = view.findViewById(R.id.quiz_list);

        populateList();
    }

    @Override
    public void onResume() {
        super.onResume();
        populateList();
    }

    private void populateList() {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        List<Quiz> quizzes = quizManager.getQuizList();

        quizContainer.removeAllViews();

        for (int i = 0; i < quizzes.size(); i ++) {
            View view = inflater.inflate(R.layout.fragment_quiz_list_card, quizContainer, false);
            View card = view.findViewById(R.id.card);
            Quiz quiz = quizzes.get(i);

            TextView title = view.findViewById(R.id.title);
            TextView desc = view.findViewById(R.id.description);
            TextView subtext = view.findViewById(R.id.subtext);
            ImageView icon = view.findViewById(R.id.icon);
            MaterialButton badge = view.findViewById(R.id.badge);
            View divider = view.findViewById(R.id.divider);
            MaterialCardView iconCard = view.findViewById(R.id.icon_card);
            int amount = Math.max(1, (int)Math.floor(quiz.questions.size() / 5f));
            title.setText(quiz.title);
            desc.setText(quiz.description);
            subtext.setText(quiz.questions.size() + getString(R.string.questions) + amount + getString(R.string.min));
            icon.setImageResource(quiz.icon);

            switch (quiz.status) {
                case COMPLETED:
                    badge.setText(R.string.completed);
                    badge.setBackgroundColor(getResources().getColor(R.color.quiz_green));
                    break;
                case ACTIVE:
                    badge.setText(R.string.in_progress);
                    break;
                case FAILED:
                    badge.setText(R.string.failed);
                    badge.setBackgroundColor(getResources().getColor(R.color.quiz_red));
                    break;
                case UNAVAILABLE:
                    badge.setText("???");
                    badge.setBackgroundColor(getContext().getColor(R.color.badge_fill));
                    break;
                default:
                    badge.setText("+" + Util.formatAmount(quiz.reward));
            }

            if (quiz.status == Quiz.Status.UNAVAILABLE) {
                subtext.setText(R.string.complete_previous_quiz_to_unlock);
                divider.setBackgroundColor(getContext().getColor(R.color.card_background_inner));
                card.setAlpha(0.5f);
                icon.setImageResource(R.drawable.lock);
                icon.setColorFilter(getContext().getColor(R.color.badge_fill));
                iconCard.setCardBackgroundColor(getContext().getColor(R.color.card_background_inner));
                iconCard.setStrokeColor(getContext().getColor(R.color.badge_fill));
                card.setOnClickListener(v -> {
                    Toast toast = Toast.makeText(getContext(), R.string.complete_the_previous_quiz_to_unlock, Toast.LENGTH_SHORT);
                    toast.show();
                });
            }

            card.setOnClickListener(v ->
                    listener.onQuizSelected(quiz.id)
            );

            if (quiz == quizzes.get(quizzes.size() - 1)) divider.setVisibility(View.GONE);

            quizContainer.addView(view);
        }
    }
}