package com.example.betflix.games.Slots.SlotsViewScroller;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
    private TextView txtScore;
    private Button btnSpin;
    private SlotsScroller slot1, slot2, slot3;
    private final Random rng = new Random();
    private final Handler main = new Handler(Looper.getMainLooper());
    private static final int SPIN_COST    = 50;
    private static final int PRIZE_BIG    = 300;
    private static final int PRIZE_SMALL  = 100;
    private static final int SYMBOL_COUNT = 6;
    private static final int LOOPS_MIN    = 5;
    private static final int LOOPS_MAX    = 15;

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
        btnSpin  = root.findViewById(R.id.slotsButton);
        slot1    = root.findViewById(R.id.slot1);
        slot2    = root.findViewById(R.id.slot2);
        slot3    = root.findViewById(R.id.slot3);
        updateScoreUi();

        slot1.setEventEnd(this);
        slot2.setEventEnd(this);
        slot3.setEventEnd(this);

        btnSpin.setOnClickListener(v -> onSpinClicked());
    }

    private void onSpinClicked() {
        // Prevent spam clicking - block if already spinning
        if (isSpinning) {
            return;
        }

        // Check credits
        if (Betflix.wallet().getBalance() < SPIN_COST) {
            Toast.makeText(requireContext(), "NOT ENOUGH CREDITS!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lock spinning state and disable button
        isSpinning = true;
        btnSpin.setEnabled(false);
        btnSpin.setAlpha(0.5f);

        // Refresh UI and deduct points
        // they dont lose until after

        Betflix.transaction().wager(SPIN_COST, "Slots");

        updateScoreUi();

        // Reset reel finished counter
        reelsFinished = 0;

        int t1 = rng.nextInt(SYMBOL_COUNT);
        int t2 = rng.nextInt(SYMBOL_COUNT);
        int t3 = rng.nextInt(SYMBOL_COUNT);

        int loops1 = randomLoops();
        int loops2 = randomLoops();
        int loops3 = randomLoops();

        // START THE REELS
        slot1.setValueRandom(t1, loops1);
        slot2.setValueRandom(t2, loops2);
        slot3.setValueRandom(t3, loops3);
    }

    @Override
    public void eventEnd(int result, int count) {
        if (!isAdded()) return;

        main.post(() -> {
            reelsFinished++;
            if (reelsFinished < 3) return;   // Wait for all 3 reels to stop

            reelsFinished = 0;

            // Read symbols of each reel
            int v1 = slot1.getValue();
            int v2 = slot2.getValue();
            int v3 = slot3.getValue();

            // Score outcomes
            if (v1 == v2 && v2 == v3) {
                Betflix.transaction().win(PRIZE_BIG, "Slots");
                Toast.makeText(requireContext(), "RAAAHHHH BIG PRIZE", Toast.LENGTH_LONG).show();
            } else if (v1 == v2 || v2 == v3 || v1 == v3) {
                Betflix.transaction().win(PRIZE_SMALL, "Slots");
                Toast.makeText(requireContext(), "YIPPEE SMALL PRIZE", Toast.LENGTH_LONG).show();
            } else {
                Betflix.transaction().lose(SPIN_COST, "Slots");
                Toast.makeText(requireContext(), "YOU LOSE LOL", Toast.LENGTH_LONG).show();
            }

            // update score label
            updateScoreUi();

            // Unlock spinning state and re-enable button
            isSpinning = false;
            if (btnSpin != null) {
                btnSpin.setEnabled(true);
                btnSpin.setAlpha(1.0f);
            }
        });
    }

    private int randomLoops() {
        return rng.nextInt((LOOPS_MAX - LOOPS_MIN) + 1) + LOOPS_MIN;
    }

    private void updateScoreUi() {
        if (txtScore != null) {
            txtScore.setText(String.valueOf(Betflix.wallet().getBalance()));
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
        // Reset state to prevent issues on fragment recreation
        isSpinning = false;
        reelsFinished = 0;
        txtScore = null;
        btnSpin  = null;
        slot1    = null;
        slot2    = null;
        slot3    = null;
    }
}
