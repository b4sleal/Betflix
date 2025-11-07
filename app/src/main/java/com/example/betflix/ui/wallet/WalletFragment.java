package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import androidx.annotation.ColorRes;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.MainActivity;
import com.example.betflix.MoneyQuiz;
import com.example.betflix.R;
import com.example.betflix.Register;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

import static com.example.betflix.ui.wallet.WalletManager.*;

public class WalletFragment extends Fragment {

    private GridLayout moneySourceContainer;
    private LinearLayout belongingsSourceContainer;
    private TextView balanceAmount, debtAmount, netTitle;
    private MaterialButton netCard, quizButton, status, welfareButton;
    private LinearProgressIndicator netProgress;
    private WalletManager manager;
    private final WalletAnimator animator = new WalletAnimator();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        manager = WalletManager.getInstance();
        manager.deleteData("progress_" + manager.getActiveSource());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wallet, container, false);
        initViews(view);
        setupButtons();

        populateWalletSources();
        refreshAllWallet();

        return view;
    }

    private void initViews(View v) {
        moneySourceContainer = v.findViewById(R.id.sourceOfMoneyGrid);
        belongingsSourceContainer = v.findViewById(R.id.belongings_container);
        netProgress = v.findViewById(R.id.netWorthProgress);
        netTitle = v.findViewById(R.id.net_worth_value);
        netCard = v.findViewById(R.id.netBadge);
        balanceAmount = v.findViewById(R.id.wallet_balance);
        debtAmount = v.findViewById(R.id.wallet_debt);
        quizButton = v.findViewById(R.id.quiz_btn);
        welfareButton = v.findViewById(R.id.welfare_btn);
        status = v.findViewById(R.id.collect_status);
    }

    private void setupButtons() {
        quizButton.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Quiz started!! New Activity!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getContext(), MoneyQuiz.class));
        });

        welfareButton.setOnClickListener(v -> {
            LocalDate today = LocalDate.now();
            String saved = (String) manager.getData("last_welfare");

            if (saved == null || !LocalDate.parse(saved).isEqual(today)) {
                Toast.makeText(getContext(), "Collected welfare!", Toast.LENGTH_SHORT).show();
                manager.saveData("last_welfare", today.toString());
                manager.setBalance(75, "+");
                welfareButton.animate().alpha(0.45f).setDuration(700).start();
            } else {
                Toast.makeText(getContext(), "You already collected today's welfare!", Toast.LENGTH_SHORT).show();
            }

            refreshAllWallet();
        });
    }

    private void populateWalletSources() {
        if (moneySourceContainer.getChildCount() == 0) {
            for (Object[] data : WALLET_DATA) {
                String title = (String) data[0];
                WalletMoneySource card = new WalletMoneySource(requireContext());
                card.setTag(title);

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                card.setLayoutParams(params);
                moneySourceContainer.addView(card);

                card.getSpendButton().setOnClickListener(v -> {
                    if (manager.getBalance(title) <= 0) {
                        Toast.makeText(getContext(), "No funds available", Toast.LENGTH_SHORT).show();
                        return;
                    } else if (manager.getActiveSource().equals(title)) return;

                    manager.saveData("active_source", title);
                    manager.deleteData("progress_" + title);
                    manager.deleteData("balance_animator");
                    manager.deleteData("progress_networth");
                    card.progressBar.setProgress(0);

                    refreshAllWallet();
                });
            }
        }
    }

    private void populateBelongingsSources() {
        belongingsSourceContainer.removeAllViews();

        for (Object[] data : BELONGINGS_DATA) {
            String title = (String) data[0];
            int amt = (int) data[1];
            int icon = (int) data[2];

            WalletBelongings card = new WalletBelongings(requireContext()).setup(title, amt, icon);
            card.getSellButton().setOnClickListener(v -> {
                if (manager.hasData(title + "Sold")) {
                    Toast.makeText(getContext(), "Already sold!", Toast.LENGTH_SHORT).show();
                    return;
                }

                manager.saveData(title + "Sold", true);
                manager.setBalance(amt, "+", "Pocket");
                manager.deleteData("progress_" + manager.getActiveSource());

                refreshAllWallet();
            });

            belongingsSourceContainer.addView(card);
        }
    }

    private void updateWalletSourceCards() {
        for (int i = 0; i < moneySourceContainer.getChildCount(); i++) {
            WalletMoneySource card = (WalletMoneySource) moneySourceContainer.getChildAt(i);
            String title = (String) card.getTag();
            int amt = manager.getBalance(title);
            int max = (int) manager.getData(title + "max");
            int progress = (int) ((amt / (float) max) * 100);
            card.setup(title, amt, (int) WALLET_DATA[i][2], progress);
        }
    }

    private void updateWelfare() {
        LocalDate today = LocalDate.now();
        String saved = (String) manager.getData("last_welfare");

        boolean available = saved == null || !LocalDate.parse(saved).isEqual(today);
        status.setBackgroundColor(getColor(available ? R.color.green2 : R.color.red2));
        status.setText(available ? "Available" : "Collected");
        welfareButton.setText(available ? "Collect Today's Welfare" : "Next Rebate Tomorrow");
        welfareButton.setAlpha(available ? 1f : 0.45f);
    }

    private void updateFinancialBalance() {
        int balance = manager.getBalance("Pocket");
        int debt = 0;
        for (Object[] wallet : WALLET_DATA)
            debt += (int) manager.getData("debt_" + wallet[0], 0);

        double netWorth = balance - debt;
        int color = getColor(netWorth >= 0 ? R.color.green : R.color.red);
        int progress = calculateProgress(balance, debt, netWorth);

        netProgress.setIndicatorColor(color);
        animator.animateOnce(
                "progress_networth",
                () -> netProgress.post(() ->
                        ObjectAnimator.ofInt(netProgress, "progress", netProgress.getProgress(), progress)
                                .setDuration(3000)
                                .start()),
                () -> netProgress.post(() -> netProgress.setProgress(progress))
        );

        netTitle.setTextColor(color);
        netCard.setText(netWorth >= 0 ? "Positive" : "Negative");
        netCard.setTextColor(netWorth >= 0 ? getColor(R.color.white) : getColor(R.color.red));
        netCard.setBackgroundColor(netWorth >= 0 ? getColor(R.color.green2) : getColor(R.color.red3));

        animator.numberViewAnimate(netTitle, balance - debt, "networth");
        animator.numberViewAnimate(balanceAmount, balance, "balance");
        animator.numberViewAnimate(debtAmount, debt, "debt");
        manager.deleteData("progress_networth");
    }

    private int calculateProgress(int balance, int debt, double netWorth) {
        if (balance == 0 && debt == 0) return 0;
        double ratio = netWorth >= 0 ? (netWorth / balance) * 100 : (Math.abs(netWorth) / debt) * 100;
        return (int) Math.round(Math.max(0, Math.min(100, ratio)));
    }
    private int getColor(int colorRes) {
        return requireContext().getColor(colorRes);
    }

    private void refreshAllWallet() {
        updateWalletSourceCards();
        updateFinancialBalance();
        populateBelongingsSources();
        updateWelfare();
    }



    @Override
    public void onResume() {
        super.onResume();
        refreshAllWallet();
    }
}