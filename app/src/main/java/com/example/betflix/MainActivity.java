package com.example.betflix;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.ui.NavigationUI;
import com.example.betflix.databinding.MainActivityBinding;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private MainActivityBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);
        getWindow().setNavigationBarColor(getColor(R.color.navbar_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));

        // Get NavController
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_activity_bot);
        NavController navController = navHostFragment.getNavController();

        // Setup NavController
        BottomNavigationView navView = findViewById(R.id.nav_view);
        NavigationUI.setupWithNavController(navView, navController);

        MaterialToolbar toolbar = findViewById(R.id.main_toolbar);
        MaterialCardView registerCard = findViewById(R.id.register);
        MaterialCardView loginCard = findViewById(R.id.login);

        registerCard.setOnClickListener(v -> {
            Toast.makeText(this, "Register clicked!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, Register.class);
            startActivity(intent);
        });

        loginCard.setOnClickListener(v -> {
            Toast.makeText(this, "Register clicked!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, Login.class);
            startActivity(intent);
        });

//        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                // If we can pop something from the stack (like going from Roulette -> Games), do it
//
//            }
//        });
    }
}