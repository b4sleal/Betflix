package com.example.betflix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.example.betflix.databinding.ActivityBotBinding;

public class Bot extends AppCompatActivity {

    private ActivityBotBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityBotBinding.inflate(getLayoutInflater());
        setContentView(R.layout.activity_bot);

        // slots
        ImageButton slots = findViewById(R.id.slots_button);
        slots.setOnClickListener(view -> {
            Intent intent = new Intent(Bot.this, SlotsActivity.class);
            startActivity(intent);
        });

        //  roulette
        ImageButton roulette = findViewById(R.id.roulette_button);
        roulette.setOnClickListener(view -> {
            Intent intent = new Intent(Bot.this, RouletteActivity.class);
            startActivity(intent);
        });

        //  poker
        ImageButton poker = findViewById(R.id.poker_button);
        poker.setOnClickListener(view -> {
           Intent intent = new Intent(Bot.this, PokerActivity.class);
           startActivity(intent);
        });

        //  blackjack
        ImageButton blackjack = findViewById(R.id.blackjack_button);
        blackjack.setOnClickListener(view -> {
            Intent intent = new Intent(Bot.this, BlackjackActivity.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
    });
    }
}