package com.example.betflix.games.Roulette;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
    Button spin_button;
    TextView roll;
    ImageView rouletteWheel;

    Random r;
    int degree = 0, degree_old = 0;
    //his was 37 but i had an extra zero
    //becau[se there is 38 sectors on the wheel (9.47 degrees each)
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

        r = new Random();

        spin_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                        roll.setText("");
                    }

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        roll.setText(currentNumber(360 - (degree % 360)));
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {

                    }
                });
                rouletteWheel.startAnimation(rotate);
            }
        });
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    private String currentNumber(int degrees) {
        String text = "";
        if (degrees >= (FACTOR * 1) && degrees < (FACTOR * 3)){
            text = "27 red";
        }
        else if (degrees >= (FACTOR * 3) && degrees < (FACTOR * 5)){
            text = "10 black";
        }
        else if (degrees >= (FACTOR * 5) && degrees < (FACTOR * 7)){
            text = "35 red";
        }
        else if (degrees >= (FACTOR * 7) && degrees < (FACTOR * 9)){
            text = "29 black";
        }
        else if (degrees >= (FACTOR * 9) && degrees < (FACTOR * 11)){
            text = "12 red";
        }
        else if (degrees >= (FACTOR * 11) && degrees < (FACTOR * 13)){
            text = "8 black";
        }
        else if (degrees >= (FACTOR * 13) && degrees < (FACTOR * 15)){
            text = "19 red";
        }
        else if (degrees >= (FACTOR * 15) && degrees < (FACTOR * 17)){
            text = "31 black";
        }
        else if (degrees >= (FACTOR * 17) && degrees < (FACTOR * 19)){
            text = "18 red";
        }
        else if (degrees >= (FACTOR * 19) && degrees < (FACTOR * 21)){
            text = "6 black";
        }
        else if (degrees >= (FACTOR * 21) && degrees < (FACTOR * 23)){
            text = "21 red";
        }
        else if (degrees >= (FACTOR * 23) && degrees < (FACTOR * 25)){
            text = "33 black";
        }
        else if (degrees >= (FACTOR * 25) && degrees < (FACTOR * 27)){
            text = "16 red";
        }
        else if (degrees >= (FACTOR * 27) && degrees < (FACTOR * 29)){
            text = "4 black";
        }
        else if (degrees >= (FACTOR * 29) && degrees < (FACTOR * 31)){
            text = "23 red";
        }
        else if (degrees >= (FACTOR * 31) && degrees < (FACTOR * 33)){
            text = "35 black";
        }
        else if (degrees >= (FACTOR * 33) && degrees < (FACTOR * 35)){
            text = "14 red";
        }
        else if (degrees >= (FACTOR * 35) && degrees < (FACTOR * 37)){
            text = "2 black";
        }
        else if (degrees >= (FACTOR * 37) && degrees < (FACTOR * 39)){
            text = "zero";
        }
        else if (degrees >= (FACTOR * 39) && degrees < (FACTOR * 41)){
            text = "28 black";
        }
        else if (degrees >= (FACTOR * 41) && degrees < (FACTOR * 43)){
            text = "9 red";
        }
        else if (degrees >= (FACTOR * 43) && degrees < (FACTOR * 45)){
            text = "26 black";
        }
        else if (degrees >= (FACTOR * 45) && degrees < (FACTOR * 47)){
            text = "30 red";
        }
        else if (degrees >= (FACTOR * 47) && degrees < (FACTOR * 49)){
            text = "11 black";
        }
        else if (degrees >= (FACTOR * 49) && degrees < (FACTOR * 51)){
            text = "7 red";
        }
        else if (degrees >= (FACTOR * 51) && degrees < (FACTOR * 53)){
            text = "20 black";
        }
        else if (degrees >= (FACTOR * 53) && degrees < (FACTOR * 55)){
            text = "32 red";
        }
        else if (degrees >= (FACTOR * 55) && degrees < (FACTOR * 57)){
            text = "17 black";
        }
        else if (degrees >= (FACTOR * 57) && degrees < (FACTOR * 59)){
            text = "5 red";
        }
        else if (degrees >= (FACTOR * 59) && degrees < (FACTOR * 61)){
            text = "22 black";
        }
        else if (degrees >= (FACTOR * 61) && degrees < (FACTOR * 63)){
            text = "34 red";
        }
        else if (degrees >= (FACTOR * 63) && degrees < (FACTOR * 65)){
            text = "15 black";
        }
        else if (degrees >= (FACTOR * 65) && degrees < (FACTOR * 67)){
            text = "3 red";
        }
        else if (degrees >= (FACTOR * 67) && degrees < (FACTOR * 69)){
            text = "24 black";
        }
        else if (degrees >= (FACTOR * 69) && degrees < (FACTOR * 71)){
            text = "36 red";
        }
        else if (degrees >= (FACTOR * 71) && degrees < (FACTOR * 73)){
            text = "13 black";
        }
        else if(degrees >= (FACTOR * 73) && degrees < (FACTOR * 75)){
            text = "1 red";
        }
        else if(degrees >= (FACTOR * 75) && degrees < 360 || degrees >= 0 && degrees < (FACTOR * 77)){
            text = "zero";
        }
        return text;
    }
}