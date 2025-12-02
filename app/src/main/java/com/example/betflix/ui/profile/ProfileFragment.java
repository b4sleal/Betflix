package com.example.betflix.ui.profile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentProfileBinding;

import java.text.NumberFormat;
import java.util.Locale;


public class ProfileFragment extends Fragment {
    FragmentProfileBinding binding;
    private ProfileManager profileManager;
    private int selectedStyleIndex = 0;
    private ImageView[] styleViews;
    private TextView[] styleLabels;
    private long lastToastTime = 0;
    private static final long TOAST_DEBOUNCE_MS = 500;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
     //   super.onViewCreated(view, savedInstanceState);
        
        profileManager = new ProfileManager(requireContext());
        
        setupAvatarStyleSelection();
        setupButtons();
        loadProfileData();
    }
    
    @Override
    public void onResume() {
        super.onResume();
        loadStats();
        loadProfileData();
    }
    
    private void setupAvatarStyleSelection() {
        // Avatar style ImageViews (note: XML IDs like avatar_1 become avatar1 in binding)
        styleViews = new ImageView[] {
            binding.avatar1,
            binding.avatar2,
            binding.avatar3,
            binding.avatar4,
            binding.avatar5,
            binding.avatar6,
            binding.avatar7,
            binding.avatar8
        };
        
        // Style labels (note: XML IDs like styleLabel1 stay styleLabel1 in binding)
        styleLabels = new TextView[] {
            binding.styleLabel1,
            binding.styleLabel2,
            binding.styleLabel3,
            binding.styleLabel4,
            binding.styleLabel5,
            binding.styleLabel6,
            binding.styleLabel7,
            binding.styleLabel8
        };
        
        // Set click listeners for each avatar style
        for (int i = 0; i < styleViews.length && i < ProfileManager.AVATAR_STYLES.length; i++) {
            final int styleIndex = i;
            
            // Click listener to select style
            styleViews[i].setOnClickListener(v -> selectAvatarStyle(styleIndex));
        }
        
        // Edit button shows name dialog
        binding.btnEditProfile.setOnClickListener(v -> showEditNameDialog());
    }
    
    private void selectAvatarStyle(int styleIndex) {
        selectedStyleIndex = styleIndex;
        updateStyleSelectionVisual();
        
        // Update main avatar with new style
        loadMainAvatar();
        
        // Save immediately
        profileManager.setAvatarStyleIndex(styleIndex);
        
        // Debounce toast to prevent spam when rapidly tapping
        long now = System.currentTimeMillis();
        if (now - lastToastTime > TOAST_DEBOUNCE_MS) {
            Toast.makeText(getContext(), styleLabels[styleIndex].getText() + " style selected!", Toast.LENGTH_SHORT).show();
            lastToastTime = now;
        }
    }
    
    private void updateStyleSelectionVisual() {
        for (int i = 0; i < styleViews.length; i++) {
            if (i == selectedStyleIndex) {
                styleViews[i].setAlpha(1.0f);
                styleViews[i].setScaleX(1.15f);
                styleViews[i].setScaleY(1.15f);
                styleLabels[i].setTextColor(0xFF3B82F6); // Blue highlight
            } else {
                styleViews[i].setAlpha(0.7f);
                styleViews[i].setScaleX(1.0f);
                styleViews[i].setScaleY(1.0f);
                styleLabels[i].setTextColor(0xFF94A3B8); // Gray
            }
        }
    }
    
    private void loadAvatarPreviews() {
        // Load avatar preview for each style using DiceBear
        RequestOptions options = new RequestOptions()
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.mipmap.betflix_logo_round)
            .error(R.mipmap.betflix_logo_round)
            .circleCrop();
        
        for (int i = 0; i < styleViews.length && i < ProfileManager.AVATAR_STYLES.length; i++) {
            String avatarUrl = profileManager.getAvatarUrlForStyle(i);
            Glide.with(this)
                .load(avatarUrl)
                .apply(options)
                .into(styleViews[i]);
        }
    }
    
    private void loadMainAvatar() {
        // Load main avatar using DiceBear
        String avatarUrl = profileManager.getAvatarUrl();
        
        Glide.with(this)
            .load(avatarUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.mipmap.betflix_logo_round)
            .error(R.mipmap.betflix_logo_round)
            .circleCrop()
            .into(binding.imgMainAvatar);
    }
    
    private void setupButtons() {
        binding.btnReset.setOnClickListener(v -> showResetConfirmation());
    }
    
    private void showEditNameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit Username");

        final EditText input = new EditText(requireContext());
        input.setText(binding.txtUsername.getText());
        input.setTextColor(getResources().getColor(android.R.color.white, null));
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty() && newName.length() >= 2) {
                profileManager.setUsername(newName);
                binding.txtUsername.setText(newName);
                
                // Reload avatars with new username (DiceBear generates based on username)
                loadMainAvatar();
                loadAvatarPreviews();
                
                Toast.makeText(getContext(), "Username updated! Avatar regenerated.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Username must be at least 2 characters", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }
    
    private void showResetConfirmation() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Reset Data?")
            .setMessage("This will wipe your stats permanently. Are you sure?")
            .setPositiveButton("Reset", (dialog, which) -> {
                resetAllData();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void resetAllData() {
        profileManager.resetProfile();
        Betflix.settings().saveInt("debt", 0);
        loadProfileData();
        Toast.makeText(getContext(), "Data Reset!", Toast.LENGTH_SHORT).show();
    }
    
    private void loadProfileData() {
        // Load username
        String username = profileManager.getUsername();
        binding.txtUsername.setText(username);
        
        // Load avatar style
        selectedStyleIndex = profileManager.getAvatarStyleIndex();
        loadMainAvatar();
        loadAvatarPreviews();
        updateStyleSelectionVisual();
        
        // Load member since
        binding.txtMemberSince.setText("Member since " + profileManager.getMemberSince());
        
        loadStats();
    }
    
    private void loadStats() {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        currencyFormat.setMaximumFractionDigits(0);
        
        // Balance and Debt
        int balance = Betflix.wallet().getBalance();
        int debt = Betflix.wallet().getDebt();
        
        binding.txtBalance.setText(currencyFormat.format(balance));
        binding.txtDebt.setText(currencyFormat.format(Math.abs(debt)));
        
        // Game stats
        binding.txtGamesPlayed.setText(String.valueOf(profileManager.getGamesPlayed()));
        binding.txtGamesWon.setText(String.valueOf(profileManager.getGamesWon()));
    }
}
