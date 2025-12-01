package com.example.betflix.games.Roulette;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentHomeBinding;
import com.example.betflix.ui.home.HomeViewModel;

import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Random;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link RouletteFragment#newInstance} factory method to
 * create an instance of this fragment.
 *
 */
public class RouletteFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    static String blank = "";
    Button spin_button;
    TextView roll;
    TextView active_bet;
    TextView available_bet;
    TextView bet_value;
    TextView bet_status;
    int bet;
    ImageView rouletteWheel;
    // yes this is terrorism
    int[] roul_ids = {R.id.roul_0, R.id.roul_1, R.id.roul_2, R.id.roul_3, R.id.roul_4, R.id.roul_5, R.id.roul_6, R.id.roul_7, R.id.roul_8, R.id.roul_9, R.id.roul_10, R.id.roul_11, R.id.roul_12, R.id.roul_13, R.id.roul_14, R.id.roul_15, R.id.roul_16, R.id.roul_17, R.id.roul_18, R.id.roul_19, R.id.roul_20, R.id.roul_21, R.id.roul_22, R.id.roul_23, R.id.roul_24, R.id.roul_25, R.id.roul_26, R.id.roul_27, R.id.roul_28, R.id.roul_29, R.id.roul_30, R.id.roul_31, R.id.roul_32, R.id.roul_33, R.id.roul_34, R.id.roul_35, R.id.roul_36};
    int bet_choice;
    Random r;
    int degree = 0, degree_old = 0;
    // this was 37 but i had an extra zero
    // because there is 38 sectors on the wheel (9.47 degrees each)
    private static final float FACTOR = 4.7368f;

    private FragmentHomeBinding binding;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public RouletteFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment RouletteFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static RouletteFragment newInstance(String param1, String param2) {
        RouletteFragment fragment = new RouletteFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = inflater.inflate(R.layout.fragment_roulette, container, false);

        spin_button = root.findViewById(R.id.spin_button);
        Log.i("RouletteFragment", "Linked spin_button");
        roll = root.findViewById(R.id.roll_text);
        rouletteWheel = root.findViewById(R.id.imRoulette);
        bet_status = root.findViewById(R.id.bet_status);
        available_bet = root.findViewById(R.id.roul_commonscore);
        String t = "Avail: " + Betflix.wallet().getBalance();
        available_bet.setText(t);
        r = new Random();

        spin_button.setOnClickListener(v -> {
            if (bet > Betflix.wallet().getBalance()) {
                bet_status.setText(R.string.roul_invalid_bet);
            }
            else {
                Betflix.transaction().wager(bet, "Roulette");

                degree_old = degree % 360;
                degree = r.nextInt(360) + 720;
                RotateAnimation rotate = new RotateAnimation(degree_old, degree,
                        RotateAnimation.RELATIVE_TO_SELF, 0.5f, RotateAnimation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(3600);
                rotate.setFillAfter(true);
                rotate.setInterpolator(new DecelerateInterpolator());
                rotate.setAnimationListener(new Animation.AnimationListener() {

                    @Override
                    public void onAnimationStart(Animation animation) {
                        roll.setText(blank);
                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        Integer[] landedon = currentNumber(360 - (degree % 360));
                        String text = "";
                        if (landedon[1] == 0) {
                            text = "Red " + landedon[0];
                        }
                        else if (landedon[1] == 1) {
                            text = "Black " + landedon[0];
                        }
                        else {
                            text = "Green " + landedon[0];
                        }
                        roll.setText(text);
                        Boolean status = winning_status(bet_choice, landedon[0], landedon[1]);

                        if (status) {
                            int winAmount = bet * winnings(bet_choice);
                            Betflix.transaction().win(winAmount, "Roulette");
                            Betflix.profile().recordGameResult(true, winAmount);
                            text = "Won " + winAmount;
                        }
                        else {
                            Betflix.transaction().lose(bet, "Roulette");
                            Betflix.profile().recordGameResult(false, 0);
                            text = "Lost " + bet;
                        }

                        bet_status.setText(text);
                        text = "Avail: " + Betflix.wallet().getBalance();
                        available_bet.setText(text);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });
                rouletteWheel.startAnimation(rotate);
            }
        });
        // terrorism starts here
        active_bet = root.findViewById(R.id.bet_text);
        // handle the numerical bets (0 - 36)
        Button[] roul_numbuttons = new Button[37];
        for (int i = 0; i < 37; i++) {
            roul_numbuttons[i] = root.findViewById(roul_ids[i]);
            int finalI = i;
            roul_numbuttons[i].setOnClickListener(v -> {
                bet_choice = finalI;
                active_bet.setText(currentBet(bet_choice));
            });
        }
        // handle the other bets
        Button roul_even = root.findViewById(R.id.roul_even);
        Button roul_odd = root.findViewById(R.id.roul_odd);
        Button roul_red = root.findViewById(R.id.roul_red);
        Button roul_black = root.findViewById(R.id.roul_black);
        Button roul_toprow = root.findViewById(R.id.roul_toprow);
        Button roul_midrow = root.findViewById(R.id.roul_midrow);
        Button roul_botrow = root.findViewById(R.id.roul_botrow);
        Button roul_firsttwelve = root.findViewById(R.id.roul_first12);
        Button roul_secondtwelve = root.findViewById(R.id.roul_second12);
        Button roul_thirdtwelve = root.findViewById(R.id.roul_third12);
        Button roul_firsteightteen = root.findViewById(R.id.roul_first18);
        Button roul_lasteightteen = root.findViewById(R.id.roul_last18);

        roul_even.setOnClickListener(v -> {
            bet_choice = 100;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_odd.setOnClickListener(v -> {
            bet_choice = 101;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_red.setOnClickListener(v -> {
            bet_choice = 102;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_black.setOnClickListener(v -> {
            bet_choice = 103;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_toprow.setOnClickListener(v -> {
            bet_choice = 210;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_midrow.setOnClickListener(v -> {
            bet_choice = 211;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_botrow.setOnClickListener(v -> {
            bet_choice = 212;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_firsttwelve.setOnClickListener(v -> {
            bet_choice = 200;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_secondtwelve.setOnClickListener(v -> {
            bet_choice = 201;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_thirdtwelve.setOnClickListener(v -> {
            bet_choice = 202;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_firsteightteen.setOnClickListener(v -> {
            bet_choice = 104;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_lasteightteen.setOnClickListener(v -> {
            bet_choice = 105;
            active_bet.setText(currentBet(bet_choice));
        });

        // handle betting
        bet_value = root.findViewById(R.id.roul_currentbet);
        Button clearbets = root.findViewById(R.id.roul_clearbet);
        clearbets.setOnClickListener(v -> {
            bet = 0;
            bet_value.setText(Integer.toString(bet));
                });
        Button whitechip = root.findViewById(R.id.roul_bet1);
        Button redchip = root.findViewById(R.id.roul_bet5);
        Button bluechip = root.findViewById(R.id.roul_bet10);
        Button greenchip = root.findViewById(R.id.roul_bet25);
        Button blackchip = root.findViewById(R.id.roul_bet100);

        whitechip.setOnClickListener(v -> {
            bet += 1;
            bet_value.setText(Integer.toString(bet));
                });
        redchip.setOnClickListener(v -> {
            bet += 5;
            bet_value.setText(Integer.toString(bet));
        });
        bluechip.setOnClickListener(v -> {
            bet += 10;
            bet_value.setText(Integer.toString(bet));
        });
        greenchip.setOnClickListener(v -> {
            bet += 25;
            bet_value.setText(Integer.toString(bet));
        });
        blackchip.setOnClickListener(v -> {
            bet += 100;
            bet_value.setText(Integer.toString(bet));
        });

        return root;
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    Boolean winning_status(int bet_choice, int landed, int color) {
        if (bet_choice < 37) {
            return landed == bet_choice;
        }
        else if (bet_choice % 200 < 100) {
            if (bet_choice == 200 && (1 <= landed && landed <= 12)) {
                return true;
            }
            else if (bet_choice == 201 && (13 <= landed && landed <= 24)) {
                return true;
            }
            else if (bet_choice == 202 && (25 <= landed && landed <= 36)) {
                return true;
            }
            else if (bet_choice == 210 && (landed % 3 == 0)) {
                return true;
            }
            else if (bet_choice == 211 && (landed % 3 == 2)) {
                return true;
            }
            else if (bet_choice == 212 && (landed % 3 == 1)) {
                return true;
            }
            else return false;
        }
        else {
            if (bet_choice == 100 && (landed % 2 == 0) && color != 2) {
                return true;
            }
            else if (bet_choice == 101 && (landed % 2 == 1) && color != 2) {
                return true;
            }
            else if (bet_choice == 102 && color == 0) {
                return true;
            }
            else if (bet_choice == 103 && color == 0) {
               return true;
            }
            else if (bet_choice == 104 && (1 <= landed && landed <= 18)) {
                return true;
            }
            else if (bet_choice == 105 && (19 <= landed && landed <= 36)) {
                return true;
            }
            else return false;
        }
    }

    private Integer winnings(int bet_choice) {
        if (bet_choice == 0) {
            return 17;
        }
        else if (bet_choice < 37) {
            return 35;
        }
        else if (bet_choice % 200 < 100) {
            return 3;
        }
        else return 2;
    }

    private String currentBet(int bet_choice) {
        String text = "";
        if (bet_choice < 37) {
            text = Integer.toString(bet_choice);
        }
        else if (bet_choice % 200 < 100) {
            if (bet_choice == 200) {
                text = "1 - 12";
            }
            if (bet_choice == 201) {
                text = "13 - 24";
            }
            if (bet_choice == 202) {
                text = "25 - 36";
            }
            if (bet_choice == 210) {
                text = "Top Row";
            }
            if (bet_choice == 211) {
                text = "Middle Row";
            }
            if (bet_choice == 212) {
                text = "Bottom Row";
            }
        }
        else {
            if (bet_choice == 100) {
                text = "Even";
            }
            if (bet_choice == 101) {
                text = "Odd";
            }
            if (bet_choice == 102) {
                text = "Red";
            }
            if (bet_choice == 103) {
                text = "Black";
            }
            if (bet_choice == 104) {
                text = "1 - 18";
            }
            if (bet_choice == 105) {
                text = "19 - 36";
            }
        }
        return text;
    }
    private Integer[] currentNumber(int degrees) {
        Integer[] values = {0, 0};
        // first is numeric value, second is color (0 = red, 1 = black, 2 = green)
        if (degrees >= (FACTOR * 1) && degrees < (FACTOR * 3)){
            // Red 27
            values[0] = 27;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 3) && degrees < (FACTOR * 5)) {
            // Black 10
            values[0] = 10;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 5) && degrees < (FACTOR * 7)){
            // Red 35
            values[0] = 35;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 7) && degrees < (FACTOR * 9)){
            // Black 29
            values[0] = 29;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 9) && degrees < (FACTOR * 11)){
            // Red 12
            values[0] = 12;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 11) && degrees < (FACTOR * 13)){
            // Black 8
            values[0] = 8;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 13) && degrees < (FACTOR * 15)){
            // Red 19
            values[0] = 19;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 15) && degrees < (FACTOR * 17)){
            // Black 31
            values[0] = 31;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 17) && degrees < (FACTOR * 19)){
            // Red 18
            values[0] = 18;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 19) && degrees < (FACTOR * 21)){
            // Black 6
            values[0] = 6;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 21) && degrees < (FACTOR * 23)){
            // Red 21
            values[0] = 21;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 23) && degrees < (FACTOR * 25)){
            // Black 33
            values[0] = 33;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 25) && degrees < (FACTOR * 27)){
            //Red 16
            values[0] = 16;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 27) && degrees < (FACTOR * 29)){
            // Black 4
            values[0] = 4;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 29) && degrees < (FACTOR * 31)){
            // Red 23
            values[0] = 23;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 31) && degrees < (FACTOR * 33)){
            // Black 35
            values[0] = 35;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 33) && degrees < (FACTOR * 35)){
            // Red 14
            values[0] = 14;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 35) && degrees < (FACTOR * 37)){
            // Black 2
            values[0] = 2;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 37) && degrees < (FACTOR * 39)){
            // Green 0
            values[0] = 0;
            values[1] = 2;
        }
        else if (degrees >= (FACTOR * 39) && degrees < (FACTOR * 41)){
            // Black 28
            values[0] = 28;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 41) && degrees < (FACTOR * 43)){
            // Red 9
            values[0] = 9;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 43) && degrees < (FACTOR * 45)){
            // Black 26
            values[0] = 26;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 45) && degrees < (FACTOR * 47)){
            // Red 30
            values[0] = 30;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 47) && degrees < (FACTOR * 49)){
            // Black 11
            values[0] = 11;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 49) && degrees < (FACTOR * 51)){
            // Red 7
            values[0] = 7;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 51) && degrees < (FACTOR * 53)){
            // Black 20
            values[0] = 20;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 53) && degrees < (FACTOR * 55)){
            // Red 32
            values[0] = 32;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 55) && degrees < (FACTOR * 57)){
            // Black 17
            values[0] = 17;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 57) && degrees < (FACTOR * 59)){
            // Red 5
            values[0] = 5;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 59) && degrees < (FACTOR * 61)){
            // Black 22
            values[0] = 22;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 61) && degrees < (FACTOR * 63)){
            // Red 34
            values[0] = 34;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 63) && degrees < (FACTOR * 65)){
            // Black 15
            values[0] = 15;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 65) && degrees < (FACTOR * 67)){
            // Red 3
            values[0] = 3;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 67) && degrees < (FACTOR * 69)){
            // Black 24
            values[0] = 24;
            values[1] = 1;
        }
        else if (degrees >= (FACTOR * 69) && degrees < (FACTOR * 71)){
            // Red 36
            values[0] = 36;
            values[1] = 0;
        }
        else if (degrees >= (FACTOR * 71) && degrees < (FACTOR * 73)){
            // Black 13
            values[0] = 13;
            values[1] = 1;
        }
        else if(degrees >= (FACTOR * 73) && degrees < (FACTOR * 75)){
            // Red 1
            values[0] = 1;
            values[1] = 0;
        }
        else if(degrees >= (FACTOR * 75) && degrees < 360 || degrees >= 0 && degrees < (FACTOR * 77)){
            // Green 0
            values[0] = 0;
            values[1] = 2;
        }
        return values;
    }
}