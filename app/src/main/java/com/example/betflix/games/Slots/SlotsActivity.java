package com.example.betflix.games.Slots;

import android.os.Bundle;

import com.example.betflix.R;
import com.example.betflix.games.Common;
import com.example.betflix.games.Slots.SlotsViewScroller.SlotsScroller;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;
import com.example.betflix.databinding.FragmentHomeBinding;

public class SlotsActivity extends AppCompatActivity {

    private FragmentHomeBinding binding;
    int count_done = 0;
    TextView txt_score;
    SlotsScroller slot1, slot2, slot3;
    Button slotsbutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = FragmentHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        slot1 = (SlotsScroller)findViewById(R.id.slot1);
        slot2 = (SlotsScroller)findViewById(R.id.slot2);
        slot3 = (SlotsScroller)findViewById(R.id.slot3);

        txt_score = (TextView) findViewById(R.id.txt_score);
        slotsbutton = (Button)findViewById(R.id.slotsButton);

        slotsbutton.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View v) {
                if(Common.SCORE >= 50){
                    slot1.setValueRandom(new Random().nextInt(6), new Random().nextInt((15-5)+ 1) +5);
                    slot2.setValueRandom(new Random().nextInt(6), new Random().nextInt((15-5)+ 1) +5);
                    slot3.setValueRandom(new Random().nextInt(6), new Random().nextInt((15-5)+ 1) +5);

                    Common.SCORE -= 50;
                    txt_score.setText(String.valueOf(Common.SCORE));
                }
            }
        });
    }

    public void eventEnd(int result, int count){
        if(count_done < 2){
            count_done++;
        }else{
            count_done = 0;

            if(slot1.getValue() == slot2.getValue() && slot2.getValue() == slot3.getValue()) {
                Common.SCORE += 300;
                txt_score.setText(String.valueOf(Common.SCORE));
                Toast.makeText(this, "RAAAHHHH BIG PRIZE", Toast.LENGTH_LONG).show();

            }
            else if(slot1.getValue() == slot2.getValue() ||
                    slot2.getValue() == slot3.getValue() ||
                    slot1.getValue() == slot3.getValue())
            {
                Common.SCORE += 100;
                txt_score.setText(String.valueOf(Common.SCORE));
                Toast.makeText(this, "YIPPEE SMALL PRIZE", Toast.LENGTH_LONG).show();

            }
            else{
                Toast.makeText(this, "YOU LOSE LOL", Toast.LENGTH_LONG).show();
            }
        }
    }
}
