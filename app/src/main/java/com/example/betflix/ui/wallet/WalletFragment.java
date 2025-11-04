package com.example.betflix.ui.wallet;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.R;
import com.google.android.material.card.MaterialCardView;

import static com.example.betflix.ui.wallet.WalletManager.*;

public class WalletFragment extends Fragment {

    private GridLayout moneySourceContainer;
    private LinearLayout belongingsSourceContainer;
    private TextView balanceAmount;
    private WalletManager manager;

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        manager = WalletManager.getInstance();
        manager.deleteData("progress_" + manager.getActiveSource());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wallet, container, false);

        moneySourceContainer = view.findViewById(R.id.sourceOfMoneyGrid);
        belongingsSourceContainer = view.findViewById(R.id.belongings_container);
        balanceAmount = view.findViewById(R.id.wallet_balance);

        populateWalletSources();
        populateBelongingsSources();

        return view;
    }

    private void populateWalletSources() {
        if (moneySourceContainer.getChildCount() == 0) {
            for (Object[] data : WALLET_DATA) {
                String title = (String) data[0];

                WalletMoneySource card = new WalletMoneySource(requireContext());
                card.setTag(title);

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                card.setLayoutParams(params);

                moneySourceContainer.addView(card);

                card.getSpendButton().setOnClickListener(v -> {
                    if (manager.getBalance(title) <= 0) {
                        Toast.makeText(getContext(), "No funds available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    manager.saveData("active_source", title);
                    manager.deleteData("progress_" + title);
                    card.progressBar.setProgress(0);

                    updateWalletSourceCards();
                    updateBalance();
                });
            }
        }

        updateWalletSourceCards();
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

    private void populateBelongingsSources() {
        belongingsSourceContainer.removeAllViews();

        for (Object[] data : BELONGINGS_DATA) {
            String title = (String) data[0];
            int amt = (int) data[1];
            int icon = (int) data[2];

            WalletBelongings card = new WalletBelongings(requireContext())
                    .setup(title, amt, icon);

            card.getSellButton().setOnClickListener(v -> {
                if (manager.hasData(title + "Sold")) {
                    Toast.makeText(getContext(), "Nigga u already sold this", Toast.LENGTH_SHORT).show();
                    return;
                }

                manager.saveData(title + "Sold", "true");
                manager.setBalance(amt, "+", "Pocket");
                manager.deleteData("progress_" + manager.getActiveSource());

                populateBelongingsSources();
                updateWalletSourceCards();
                updateBalance();
            });

            card.setLayoutParams(new MaterialCardView.LayoutParams(
                    MaterialCardView.LayoutParams.MATCH_PARENT,
                    MaterialCardView.LayoutParams.WRAP_CONTENT
            ));

            belongingsSourceContainer.addView(card);
        }

        updateBalance();
    }

    private void updateBalance() {
        if (balanceAmount != null) {
            balanceAmount.setText(manager.getBalanceFormat());
        }
    }
}