package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.*;
import com.example.betflix.databinding.FragmentWalletBinding;
import com.example.betflix.activities.Quizzes;
import com.example.betflix.ui.quiz.Quiz;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.time.LocalDate;
import java.util.List;

public class WalletFragment extends Fragment {
    private FragmentWalletBinding binding;
    private GridLayout moneySourceContainer;
    private LinearLayout belongingsSourceContainer;
    private TextView balanceAmount, debtAmount, netTitle, quizText, quizPercent;
    private MaterialButton netCard, quizButton, status, welfareButton;
    private LinearProgressIndicator netProgress, quizProgress;
    private WalletManager manager;

    // Initialze manager
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        manager = Betflix.wallet();
        Betflix.animator().removeAnimation("progress_" + manager.getActiveSource());
    }

    // Inflate the layout for this fragment
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentWalletBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Betflix.badges().badgeComplete("Checking the Books");

        moneySourceContainer = view.findViewById(R.id.sourceOfMoneyGrid);
        belongingsSourceContainer = view.findViewById(R.id.belongings_container);
        netProgress = view.findViewById(R.id.netWorthProgress);
        netTitle = view.findViewById(R.id.net_worth_value);
        netCard = view.findViewById(R.id.netBadge);
        balanceAmount = view.findViewById(R.id.wallet_balance);
        debtAmount = view.findViewById(R.id.wallet_debt);
        quizButton = view.findViewById(R.id.quiz_btn);
        welfareButton = view.findViewById(R.id.welfare_btn);
        status = view.findViewById(R.id.collect_status);
        quizProgress = view.findViewById(R.id.quizProgress);
        quizText = view.findViewById(R.id.quiz_count);
        quizPercent = view.findViewById(R.id.quiz_percent);


        init();
    }

    // Initialize views
    private void init() {
        setupButtons();

        populateWalletSources();
        updateFinancialBalance();
        populateBelongingsSources();
        updateWelfare();
        updateQuiz();
    }
    private void updateQuiz() {
        List<Quiz> quizzes = manager.getCompletedQuizzes();
        int completed = 0;
        int total = quizzes.size();

        for (Quiz q: quizzes) {
            if (q.status == Quiz.Status.COMPLETED) completed++;
        }

        int progress = (int)((completed * 100f) / total);

        quizText.setText(completed + getString(R.string.of) + total + getString(R.string.quizzes_complete));
        quizPercent.setText(progress + "%");

        Betflix.animator().animateOnce(
                "progress_quiz",
                () -> quizProgress.post(() ->
                        ObjectAnimator.ofInt(quizProgress, "progress", quizProgress.getProgress(), progress)
                                .setDuration(3000)
                                .start()),
                () -> quizProgress.post(() -> quizProgress.setProgress(progress))
        );
    }

    private void setupButtons() {
        // Go to quiz activity
        quizButton.setOnClickListener(v -> {
            Toast.makeText(getContext(), R.string.quiz_activity_opened_good_luck, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getContext(), Quizzes.class));
        });

        // Collect daily welfare
        welfareButton.setOnClickListener(v -> {
            LocalDate today = LocalDate.now();
            String saved = manager.getWelfare();
            Betflix.badges().badgeComplete("Last Resort");

            if (saved.isEmpty() || !LocalDate.parse(saved).isEqual(today)) {
                Toast.makeText(getContext(), R.string.collected_welfare, Toast.LENGTH_SHORT).show();
                manager.setWelfare(today);
                welfareButton.animate().alpha(0.45f).setDuration(700).start();
            } else {
                Toast.makeText(getContext(), R.string.you_already_collected_today_s_welfare, Toast.LENGTH_SHORT).show();
            }

            refreshAllWallet();
        });
    }

    // Update balance, debt, net worth
    private void updateFinancialBalance() {
        int balance = manager.getBalance("Pocket");
        int debt = manager.getDebt();

        double netWorth = balance - debt;
        int color = getColor(netWorth >= 0 ? R.color.green : R.color.red);
        int progress = calculateProgress(balance, debt, netWorth);

        netProgress.setIndicatorColor(color);
        Betflix.animator().animateOnce(
                "progress_networth",
                () -> netProgress.post(() ->
                        ObjectAnimator.ofInt(netProgress, "progress", netProgress.getProgress(), progress)
                                .setDuration(3000)
                                .start()),
                () -> netProgress.post(() -> netProgress.setProgress(progress))
        );

        netTitle.setTextColor(color);
        netCard.setText(netWorth >= 0 ? getString(R.string.positive) : getString(R.string.negative));
        netCard.setTextColor(netWorth >= 0 ? getColor(R.color.white) : getColor(R.color.red));
        netCard.setBackgroundColor(netWorth >= 0 ? getColor(R.color.green2) : getColor(R.color.red3));

        Betflix.animator().balanceViewAnimate(netTitle, balance - debt, "networth");
        Betflix.animator().balanceViewAnimate(balanceAmount, balance, "balance");
        Betflix.animator().balanceViewAnimate(debtAmount, debt, "debt");
        Betflix.animator().removeAnimation("progress_networth");
    }

    // Generate cards for each wallet source
    private void populateWalletSources() {
        if (moneySourceContainer.getChildCount() == 0) {
            for (MoneySource moneySource: manager.moneySources.values()) {
                MoneySourceCard card = new MoneySourceCard(requireContext()).bind(moneySource);
                moneySourceContainer.addView(card);

                card.spendButton.setOnClickListener(v -> {
                    if (moneySource.amount <= 0) {
                        Toast.makeText(getContext(), R.string.no_funds_available, Toast.LENGTH_SHORT).show();
                        return;
                    } else if (moneySource.active) return;

                    manager.setActiveSource(moneySource);
                    refreshAllWallet();
                });
            }
        }
    }

    // Update cards with the current balance and progress
    private void updateWalletSourceCards() {
        for (int i = 0; i < moneySourceContainer.getChildCount(); i++) {
            MoneySourceCard card = (MoneySourceCard) moneySourceContainer.getChildAt(i);
            card.bind(manager.moneySources.get(card.titleView.getText().toString()));
        }
    }

    // Generate cards for each belonging source to sell
    private void populateBelongingsSources() {
        belongingsSourceContainer.removeAllViews();

        for (Belonging data : manager.belongings.values()) {
            BelongingsCard card = new BelongingsCard(requireContext()).bind(data);
            card.badgeView.setOnClickListener(v -> {
                if (data.sold) {
                    Toast.makeText(getContext(), R.string.already_sold, Toast.LENGTH_SHORT).show();
                    return;
                }

                Betflix.badges().badgeComplete("Pawn Shop");
                manager.setSold(data);
                refreshAllWallet();
            });

            belongingsSourceContainer.addView(card);
        }
    }

    // Update welfare collection status
    private void updateWelfare() {
        LocalDate today = LocalDate.now();
        String saved = manager.getWelfare();

        boolean available = saved.isEmpty() || !LocalDate.parse(saved).isEqual(today);
        status.setBackgroundColor(getColor(available ? R.color.green2 : R.color.red2));
        status.setText(available ? getString(R.string.available) : getString(R.string.collected));
        welfareButton.setText(available ? getString(R.string.collect_today_s_welfare) : getString(R.string.next_rebate_tomorrow));
        welfareButton.setAlpha(available ? 1f : 0.45f);
    }

    // Calculate progress of net worth based on balance and debt
    private int calculateProgress(int balance, int debt, double netWorth) {
        if (balance == 0 && debt == 0) return 0;
        double ratio = netWorth >= 0 ? (netWorth / balance) * 100 : (Math.abs(netWorth) / debt) * 100;
        return (int) Math.round(Math.max(0, Math.min(100, ratio)));
    }

    // Shorthand function for getting color resource
    private int getColor(int colorRes) { return requireContext().getColor(colorRes); }

    // Refresh views with current data
    private void refreshAllWallet() {
        updateWalletSourceCards();
        updateFinancialBalance();
        populateBelongingsSources();
        updateWelfare();
        updateQuiz();
    }

    // if user leaves application and resumes (e.g. come back tomorrow)
    // update welfare since its a new day
    @Override
    public void onResume() {
        super.onResume();
        refreshAllWallet();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}