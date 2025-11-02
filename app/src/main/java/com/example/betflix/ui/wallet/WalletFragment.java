package com.example.betflix.ui.wallet;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.R;
import com.example.betflix.ui.wallet.WalletManager;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.example.betflix.ui.wallet.WalletManager.WALLET_DATA;

public class WalletFragment extends Fragment {

    private GridLayout gridLayout;
    private TextView balanceAmount;
    private WalletManager manager;

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        manager = WalletManager.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wallet, container, false);

        gridLayout = view.findViewById(R.id.sourceOfMoneyGrid);
        balanceAmount = view.findViewById(R.id.wallet_balance);

        populateWalletSources();

        return view;
    }

    private void populateWalletSources() {
        gridLayout.removeAllViews();

        for (Object[] data : WALLET_DATA) {
            String title = (String) data[0];
            WalletManager.WalletSource src = manager.getBalances().get(title);

            int progress = (int) ((src.current / (float) src.max) * 100);
            int iconRes = (int) data[2];

            WalletMoneySource.CardState state;

            if (src.current <= 0) {
                state = WalletMoneySource.CardState.USED;
                // change icons if user depleted that source here

            } else if (title.equals(manager.getActiveSource())) {
                state = WalletMoneySource.CardState.SELECTED;
            } else {
                state = WalletMoneySource.CardState.AVAILABLE;
            }



            WalletMoneySource card = new WalletMoneySource(requireContext())
                    .setup(title, WalletManager.formatAmount(src.current), iconRes, progress, state);

             card.getSpendButton().setOnClickListener(v -> {
                if (src.current <= 0) {
                    Toast.makeText(getContext(), "No funds available", Toast.LENGTH_SHORT).show();
                    return;
                }

                manager.setActiveSource(title);
                populateWalletSources();
                updateBalance();
            });

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            card.setLayoutParams(params);

            gridLayout.addView(card);
        }

        updateBalance();
    }

    private void updateBalance() {
        if (balanceAmount != null) {
            balanceAmount.setText(WalletManager.formatAmount(WalletManager.getInstance().getBalance()));
        }
    }
}