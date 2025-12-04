package com.example.betflix.games.Roulette;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentHomeBinding;
import com.example.betflix.db.BetflixDatabase;
import com.example.betflix.db.RouletteDatabase;
import com.example.betflix.ui.home.HomeViewModel;

import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;


public class RouletteFragment extends Fragment {

    // Debugging code fragment name
    private static final String name = "RouletteFragment";
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    static String blank = "";
    public ArrayList<RouletteRoll> rolls;
    RecyclerView roul_history;
    LinearLayout simple_table; GridLayout complex_table;
    Button spin_button;
    TextView roll; TextView active_bet; TextView available_bet; TextView bet_value; TextView bet_status;
    SwitchCompat toggle;
    RouletteDatabase roul_db; BetflixDatabase main_db;
    int bet = 0;
    ImageView rouletteWheel;
    // yes this is terrorism (array for holding the ids of the individual number bet buttons)
    int[] roul_ids = {R.id.roul_0, R.id.roul_1, R.id.roul_2, R.id.roul_3, R.id.roul_4, R.id.roul_5, R.id.roul_6, R.id.roul_7, R.id.roul_8, R.id.roul_9, R.id.roul_10, R.id.roul_11, R.id.roul_12, R.id.roul_13, R.id.roul_14, R.id.roul_15, R.id.roul_16, R.id.roul_17, R.id.roul_18, R.id.roul_19, R.id.roul_20, R.id.roul_21, R.id.roul_22, R.id.roul_23, R.id.roul_24, R.id.roul_25, R.id.roul_26, R.id.roul_27, R.id.roul_28, R.id.roul_29, R.id.roul_30, R.id.roul_31, R.id.roul_32, R.id.roul_33, R.id.roul_34, R.id.roul_35, R.id.roul_36};
    int bet_choice = -1;
    // used for the roulette wheel spinning
    Random r;
    int degree = 0, degree_old = 0;
    private static final float FACTOR = 4.7368f;
    // testing mode for unit testing
    private static final Boolean testing = true;

    private FragmentHomeBinding binding;

    private String mParam1;
    private String mParam2;
    // class to store rolls for the roll_history
    public static class RouletteRoll {
        private final int number;   // 0–36
        private final int color; // 0, 1, 2

        public RouletteRoll(int number, int color) {
            this.number = number;
            this.color = color;
        }

        public int getNumber() { return number; }
        public int getColor() { return color; }
    }

    public RouletteFragment() {
        // Required empty public constructor
    }
    // unused constructor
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
    // actual main function when loaded
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);
        // set bindings and views
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = inflater.inflate(R.layout.fragment_roulette, container, false);
        simple_table = root.findViewById(R.id.roul_table_simple);
        complex_table = root.findViewById(R.id.roul_table_complex);
        complex_table.setVisibility(INVISIBLE);
        simple_table.setVisibility(VISIBLE);
        // roll history
        rolls = new ArrayList<>();
        RouletteAdapter roul_adapter = new RouletteAdapter(rolls);
        roul_history = root.findViewById(R.id.roul_pastrolls);
        // setup RecyclerView LayoutManager
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(this.getContext(), LinearLayoutManager.HORIZONTAL, false);
        roul_history.setLayoutManager(layoutManager);
        roul_history.setAdapter(roul_adapter);
        // link to database
        main_db = new BetflixDatabase(this.getContext());
        roul_db = new RouletteDatabase(this.getContext(), main_db);

        // delete the db, debug code
        // roul_db.deleteAll();

        roul_db.loadAllAsync(r -> {
            for (int i = r.size() - 1; i >= 0 ; i--) {
                Log.i(name, "Value: " + r.get(i).getNumber() + " Color: " + r.get(i).getColor());
                rolls.add(r.get(i));
            }
            roul_adapter.notifyDataSetChanged();
        });

        // switch toggle for simple/complex layout mode
        toggle = root.findViewById(R.id.roul_simplify);

        toggle.setOnCheckedChangeListener(((buttonView, isChecked) -> {
            Log.i(name, "Switch toggled");
            if (isChecked) {
                complex_table.setVisibility(VISIBLE);
                simple_table.setVisibility(INVISIBLE);
            } else {
                simple_table.setVisibility(VISIBLE);
                complex_table.setVisibility(INVISIBLE);
            }
        }));

        // main roulette code and variables
        spin_button = root.findViewById(R.id.spin_button);
        //Log.i("RouletteFragment", "Linked spin_button");
        roll = root.findViewById(R.id.roll_text);
        rouletteWheel = root.findViewById(R.id.imRoulette);
        bet_status = root.findViewById(R.id.bet_status);
        available_bet = root.findViewById(R.id.roul_commonscore);
        String t = getString(R.string.avail) + Betflix.wallet().getBalance();
        available_bet.setText(t);
        r = new Random();
        AtomicInteger test_rolls = new AtomicInteger();

        // spin the wheel!
        spin_button.setOnClickListener(v -> {
            if (bet > Betflix.wallet().getBalance()) {
                bet_status.setText(R.string.roul_invalid_bet);
            }
            else if (bet_choice < 0 && bet > 0) {
                bet_status.setText(R.string.roul_make_a_bet);
            }
            else {
                // actually the spin the wheel
                Betflix.transaction().wager(bet, "Roulette");

                degree_old = degree % 360;
                if (!testing) {
                    degree = r.nextInt(360) + 720;
                }
                else {
                    test_rolls.getAndIncrement();
                    degree = degree + 12; // to land on Red 1, then Red 36, Black 24, then Red 3, then Black 15, then Black 22 then Green 0
                    Log.i(name, test_rolls + " roll result:");
                    if (degree > 72) {
                        degree = 180;
                    }

                }
                RotateAnimation rotate = new RotateAnimation(degree_old, degree,
                        RotateAnimation.RELATIVE_TO_SELF, 0.5f, RotateAnimation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(3600);
                rotate.setFillAfter(true);
                rotate.setInterpolator(new DecelerateInterpolator());
                rotate.setAnimationListener(new Animation.AnimationListener() {

                    // on starting the spin, disable the spin button
                    @Override
                    public void onAnimationStart(Animation animation) {
                        spin_button.setEnabled(false);
                        roll.setText(blank);
                    }
                    // handle payouts upon wheel stopping
                    @Override
                    public void onAnimationEnd(Animation animation) {
                        // determine what it landed on
                        // landedon[0] = value, landedon[1] = color with 0 = red, 1 = black, 2 = green
                        Integer[] landedon = currentNumber(360 - (degree % 360));
                        String text = "";
                        if (landedon[1] == 0) {
                            text = getString(R.string.red) + landedon[0];
                        } else if (landedon[1] == 1) {
                            text = getString(R.string.black) + landedon[0];
                        } else {
                            text = getString(R.string.green) + landedon[0];
                        }
                        roll.setText(text);
                        // determine if the bet won
                        Boolean status = winning_status(bet_choice, landedon[0], landedon[1]);
                        if (bet > 0) {
                            Log.i(name, "Bet on: " + bet_choice);
                            // do payouts or losses
                            if (status) {
                                int winAmount = bet * winnings(bet_choice) - bet;
                                Log.i(name, "Won " + winAmount + " on Roulette");
                                Betflix.transaction().win(winAmount, "Roulette");
                                Betflix.profile().recordGameResult(true, winAmount);
                                text = getString(R.string.won) + winAmount;
                            } else {
                                Log.i(name, "Lost " + bet + " on Roulette");
                                Betflix.transaction().lose(bet, "Roulette");
                                Betflix.profile().recordGameResult(false, 0);
                                text = getString(R.string.lost) + bet;
                            }
                        }
                        // inform the user of what has happened
                        bet_status.setText(text);
                        text = getString(R.string.avail) + Betflix.wallet().getBalance();
                        available_bet.setText(text);
                        spin_button.setEnabled(true);
                        RouletteRoll roll_result = new RouletteRoll(landedon[0], landedon[1]);
                        // log the roll result into the database and RecyclerView
                        rolls.add(roll_result);
                        roul_db.insert(roll_result.getColor(), roll_result.getNumber());
                        //Log.i(name, "Attempted to insert Color: " + roll_result.getColor() + " Value: " + roll_result.getNumber());
                        roul_adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });
                rouletteWheel.startAnimation(rotate);
            }
        });
        // terrorism starts here (many buttons and listeners for every bet choice)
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
        Button roul_simple_red = root.findViewById(R.id.roul_simple_red);
        Button roul_simple_green = root.findViewById(R.id.roul_simple_green);
        Button roul_simple_black = root.findViewById(R.id.roul_simple_black);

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
        // set click listeners to properly set bet_choice
        roul_simple_green.setOnClickListener(v -> {
            bet_choice = 0;
            active_bet.setText(currentBet(bet_choice));
        });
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
        roul_simple_red.setOnClickListener(v -> {
            bet_choice = 102;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_black.setOnClickListener(v -> {
            bet_choice = 103;
            active_bet.setText(currentBet(bet_choice));
        });
        roul_simple_black.setOnClickListener(v -> {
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
        // set listeners to properly add to bet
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
    // used to determine if a bet was successful or not
    Boolean winning_status(int bet_choice, int landed, int color) {
        Log.i(name, "bet_choice = " + bet_choice + " landed on = " + landed + " color = " + color);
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
            else if (bet_choice == 103 && color == 1) {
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
    // used to determine winning multiplier
    private Integer winnings(int bet_choice) {
        if (bet_choice == 0) {
            return 17; // 1:17
        }
        else if (bet_choice < 37) {
            return 35; // 1:35
        }
        else if (bet_choice % 200 < 100) {
            return 3; // 1:3
        }
        else return 2; // 1:2
    }
    // used to convert the current bet_choice to a string to display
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
                text = getString(R.string.top_row);
            }
            if (bet_choice == 211) {
                text = getString(R.string.middle_row);
            }
            if (bet_choice == 212) {
                text = getString(R.string.bottom_row);
            }
        }
        else {
            if (bet_choice == 100) {
                text = getString(R.string.even);
            }
            if (bet_choice == 101) {
                text = getString(R.string.odd);
            }
            if (bet_choice == 102) {
                text = getString(R.string.red2);
            }
            if (bet_choice == 103) {
                text = getString(R.string.black2);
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
    // used to determine what the wheel landed on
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
    // RecyclerView adapter
    public class RouletteAdapter extends RecyclerView.Adapter<RouletteAdapter.RollViewHolder> {

        private ArrayList<RouletteRoll> rolls;

        public RouletteAdapter(ArrayList<RouletteRoll> rolls) {
            this.rolls = rolls;
        }

        @NonNull
        @Override
        public RollViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.roul_square, parent, false);
            return new RollViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RollViewHolder holder, int position) {
            RouletteRoll roll = rolls.get(position);

            holder.textNumber.setText(String.valueOf(roll.getNumber()));

            switch (roll.getColor()) {
                case 0:
                    holder.itemView.setBackgroundColor(getResources().getColor(R.color.color_bg_red_6));
                    break;
                case 1:
                    holder.itemView.setBackgroundColor(Color.BLACK);
                    break;
                case 2:
                    holder.itemView.setBackgroundColor(getResources().getColor(R.color.roul_neutral));
                    break;
            }
        }

        public void setData(ArrayList<RouletteRoll> rolls) {
            this.rolls = rolls;
        }

        @Override
        public int getItemCount() {
            return rolls.size();
        }

        class RollViewHolder extends RecyclerView.ViewHolder {
            TextView textNumber;

            public RollViewHolder(@NonNull View itemView) {
                super(itemView);
                textNumber = itemView.findViewById(R.id.roul_square_text);
            }
        }
    }
}