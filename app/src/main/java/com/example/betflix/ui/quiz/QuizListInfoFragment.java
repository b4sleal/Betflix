package com.example.betflix.ui.quiz;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.example.betflix.databinding.FragmentQuizListInfoBinding;


public class QuizListInfoFragment extends Fragment {

    FragmentQuizListInfoBinding binding;
    QuizManager quizManager;
    Quiz quiz;
    int quizId;
    private OnQuizTestListener listener;
    public interface OnQuizTestListener {
        void onQuizTest(int quizId);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnQuizTestListener) {
            listener = (OnQuizTestListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnQuizTestListener");
        }
    }

    public static QuizListInfoFragment newInstance(int quizId) {
        Bundle args = new Bundle();
        args.putInt("quiz_id", quizId);
        QuizListInfoFragment f = new QuizListInfoFragment();
        f.setArguments(args);

        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentQuizListInfoBinding.inflate(inflater, container, false);
        quizManager = Betflix.quizzes();

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        quizId = getArguments().getInt("quiz_id");
        quiz = quizManager.getQuizList().get(quizId - 1);

        populate(quiz);
    }

    @Override
    public void onResume() {
        super.onResume();
        populate(quiz);
    }

    private void populate(Quiz quiz) {
        binding.title.setText(quiz.title);
        binding.description.setText(quiz.description);
        binding.icon.setImageResource(quiz.icon);

        binding.totalQuestionsAmount.setText(String.valueOf(quiz.questions.size()));
        binding.rewardAmount.setText(Util.formatAmount(quiz.reward));
        binding.badge.setText(quiz.status.name());

        long select = quiz.types.stream().filter(t -> t == Quiz.Type.SELECT).count();
        long multi = quiz.types.stream().filter(t -> t == Quiz.Type.MULTIPLE_CHOICE).count();
        long tf = quiz.types.stream().filter(t -> t == Quiz.Type.TRUE_OR_FALSE).count();

        binding.qtype1Amount.setText(String.valueOf(select));
        binding.qtype2Amount.setText(String.valueOf(multi));
        binding.qtype3Amount.setText(String.valueOf(tf));

        binding.resourceCard.setOnClickListener(v -> {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(quiz.eduLink)));
            Betflix.badges().badgeComplete("Fact-Checker");
            Betflix.profile().addXp(10, quizId + "link");
        });

        if (quiz.status != Quiz.Status.UNAVAILABLE) {
            binding.beginQuiz.setOnClickListener(v -> {
                listener.onQuizTest(quiz.id);
            });
            binding.card.setAlpha(1f);
            binding.beginQuiz.setText(R.string.begin_quiz);
            binding.beginQuiz.setBackgroundColor(getContext().getColor(R.color.quiz_blue));
            binding.badge.setBackgroundColor(getContext().getColor(R.color.quiz_blue));

            if (quiz.status == Quiz.Status.ACTIVE) {
                binding.beginQuiz.setText(R.string.continue_quiz);
            } else if (quiz.status == Quiz.Status.COMPLETED) {
                binding.badge.setBackgroundColor(getResources().getColor(R.color.quiz_green));
                binding.beginQuiz.setBackgroundColor(getResources().getColor(R.color.quiz_green));
                binding.beginQuiz.setText(R.string.repeat_quiz);
            } else if (quiz.status == Quiz.Status.FAILED) {
                binding.beginQuiz.setText(R.string.retry_quiz);
                binding.badge.setBackgroundColor(getResources().getColor(R.color.quiz_red));
                binding.beginQuiz.setBackgroundColor(getResources().getColor(R.color.quiz_red));
            }
        } else {
            binding.card.setAlpha(0.5f);
            binding.beginQuiz.setText(R.string.complete_previous_quiz);
            binding.beginQuiz.setBackgroundColor(getContext().getColor(R.color.badge_fill));
            binding.badge.setBackgroundColor(getContext().getColor(R.color.badge_fill));
            binding.qtype1Amount.setText("???");
            binding.qtype2Amount.setText("???");
            binding.qtype3Amount.setText("???");
            binding.totalQuestionsAmount.setText("???");
            binding.rewardAmount.setText("???");
        }
    }
}