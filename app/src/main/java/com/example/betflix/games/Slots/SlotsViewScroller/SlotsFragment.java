package com.example.betflix.games.Slots.SlotsViewScroller;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.wallet.WalletManager;

import java.util.Random;


public class SlotsFragment extends Fragment implements IEventEnd {
    private int reelsFinished = 0;
    private boolean isSpinning = false; // Prevents spam clicking
    private TextView txtScore, txtBet;
    private Button btnSpin, btnBetMinus10, btnBetPlus10, btnBetMinus100, btnBetPlus100;
    private SlotsScroller slot1, slot2, slot3;
    private final Random rng = new Random();
    private final Handler main = new Handler(Looper.getMainLooper());
    private static final int BET_MIN = 20;
    private static final int BET_MAX = 500;
    private int currentBet = BET_MIN;      // Default value
    private int lastSpinBet = BET_MIN;     // Bet value updated upon spin

    private static final float SMALL_PRIZE_MULTIPLIER = 0.0f;
    private static final float BIG_PRIZE_MULTIPLIER   = 8.0f;
    private static final float JACKPOT_MULTIPLIER     = 48.0f;

    private static final int SYMBOL_COUNT = 8;
    private static final int LOOPS_MIN    = 5;
    private static final int LOOPS_MAX    = 15;
    final String ACTIVITY_NAME = "Slots";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_slots, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(root, savedInstanceState);

        txtScore = root.findViewById(R.id.txt_score);
        txtBet   = root.findViewById(R.id.txt_bet_amount);

        btnSpin          = root.findViewById(R.id.slotsButton);
        btnBetMinus10 = root.findViewById(R.id.btn_bet_minus_10);
        btnBetPlus10     = root.findViewById(R.id.btn_bet_plus_10);
        btnBetMinus100   = root.findViewById(R.id.btn_bet_minus_100);
        btnBetPlus100    = root.findViewById(R.id.btn_bet_plus_100);

        slot1 = root.findViewById(R.id.slot1);
        slot2 = root.findViewById(R.id.slot2);
        slot3 = root.findViewById(R.id.slot3);

        updateScoreUi();
        updateBetUi();

        slot1.setEventEnd(this);
        slot2.setEventEnd(this);
        slot3.setEventEnd(this);

        btnSpin.setOnClickListener(v -> onSpinClicked());

        // BET BUTTONS
        btnBetMinus10.setOnClickListener(v -> changeBet(-10));
        btnBetPlus10.setOnClickListener(v -> changeBet(+10));
        btnBetMinus100.setOnClickListener(v -> changeBet(-100));
        btnBetPlus100.setOnClickListener(v -> changeBet(+100));
    }


    private void onSpinClicked() {
        // Prevent Spin spam
        if (isSpinning) return;

        // Lock bet to prevent changing wager mid spin
        lastSpinBet = currentBet;
        int spinCost = lastSpinBet;

        // Check credits
        if (Betflix.wallet().getBalance() < spinCost) {
            Toast.makeText(requireContext(), R.string.not_enough_credits, Toast.LENGTH_SHORT).show();
            return;
        }

        isSpinning = true;
        if (btnSpin != null) btnSpin.setEnabled(false);

        // Update score
        Betflix.transaction().wager(spinCost, "Slots");
        updateScoreUi();

        // Reset reel finished counter
        reelsFinished = 0;

        int t1 = rng.nextInt(SYMBOL_COUNT);
        int t2 = rng.nextInt(SYMBOL_COUNT);
        int t3 = rng.nextInt(SYMBOL_COUNT);

//        // uncomment for testing purposes
//        t1 = 3;
//        t2 = 3;
//        t3 = 3;

        int loops1 = randomLoops();
        int loops2 = randomLoops();
        int loops3 = randomLoops();

        // Start spin
        slot1.setValueRandom(t1, loops1);
        slot2.setValueRandom(t2, loops2);
        slot3.setValueRandom(t3, loops3);
    }


    @Override
    public void eventEnd(int result, int count) {
        if (!isAdded()) return;

        main.post(() -> {
            reelsFinished++;
            if (reelsFinished < 3) return;   // wait for animation to finish

            reelsFinished = 0;

            int v1 = slot1.getValue();
            int v2 = slot2.getValue();
            int v3 = slot3.getValue();

            // Calculate payouts
            int spinCost = lastSpinBet;
            int smallPrize   = Math.round(spinCost * (SMALL_PRIZE_MULTIPLIER));
            int bigPrize     = Math.round(spinCost * (BIG_PRIZE_MULTIPLIER));
            int jackpotPrize = Math.round(spinCost * (JACKPOT_MULTIPLIER));

            // Subtract spincost if source is from Pocket
//            if(Betflix.wallet().getActiveSource().equals("Pocket")){
//                smallPrize -= spinCost;
//                bigPrize -= spinCost;
//                jackpotPrize -= spinCost;
//            }

            Log.i(ACTIVITY_NAME, "User bet $" + spinCost);
            boolean allSame   = (v1 == v2 && v2 == v3);
            boolean isJackpot = allSame && (v1 == Util.TRIPLE);

            if (isJackpot) {
                // Jackpot - specifically all 777
                Betflix.transaction().win(jackpotPrize, "Slots");
                Toast.makeText(requireContext(), R.string.jackpot_777, Toast.LENGTH_LONG).show();
                Log.i(ACTIVITY_NAME, "Jackpot, user won $" + jackpotPrize);

            } else if (allSame) {
                // Other 3 of a kinds
                Betflix.transaction().win(bigPrize, "Slots");
                Toast.makeText(requireContext(), R.string.raaahhhh_big_prize, Toast.LENGTH_LONG).show();
                Log.i(ACTIVITY_NAME, "3 of a kind, user won $" + bigPrize);

            } else if (v1 == v2 || v2 == v3 || v1 == v3) {
                // 2 of a kind - 0.8x payout
                Betflix.transaction().win(smallPrize, "Slots");
                Toast.makeText(requireContext(), R.string.yippee_small_prize, Toast.LENGTH_LONG).show();
                Log.i(ACTIVITY_NAME, "2 of a kind, user won a free spin");

            } else {
                Betflix.badges().badgeComplete("So Close!");
                // Loss
                Betflix.transaction().lose(spinCost, "Slots");
                Toast.makeText(requireContext(), R.string.you_lose_lol, Toast.LENGTH_LONG).show();
                Log.i(ACTIVITY_NAME, "Total loss");
            }

            updateScoreUi();

            isSpinning = false;
            if (btnSpin != null) btnSpin.setEnabled(true);
        });
    }



    private int randomLoops() {
        return rng.nextInt((LOOPS_MAX - LOOPS_MIN) + 1) + LOOPS_MIN;
    }

    private void updateScoreUi() {
        if (txtScore != null) {
            Betflix.animator().balanceViewAnimate(txtScore, Betflix.wallet().getBalance(), "slot_bal");
           // txtScore.setText("Balance: $" + Betflix.wallet().getBalance());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateScoreUi();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        txtScore = null;
        txtBet   = null;
        btnSpin  = null;
        btnBetMinus10 = null;
        btnBetPlus10  = null;
        btnBetMinus100 = null;
        btnBetPlus100  = null;
        slot1    = null;
        slot2    = null;
        slot3    = null;
    }
    private void changeBet(int delta) {
        int newBet = currentBet + delta;

        if (newBet < BET_MIN) newBet = BET_MIN;
        if (newBet > BET_MAX) newBet = BET_MAX;

        currentBet = newBet;
        updateBetUi();
    }

    private void updateBetUi() {
        if (txtBet != null) {
            txtBet.setText(getString(R.string.bet2) + currentBet);
        }
    }

}
