package com.example.betflix.ui.profile;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentProfileBinding;
import com.example.betflix.ui.home.Badge;
import com.example.betflix.ui.quiz.Quiz;

import java.io.File;
import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.util.Locale;


public class ProfileFragment extends Fragment {
    public interface OnProfilePictureChangedListener {
        void onProfilePictureChanged(Bitmap newPhoto);
    }
    private OnProfilePictureChangedListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnProfilePictureChangedListener) {
            listener = (OnProfilePictureChangedListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnProfilePictureChangedListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    FragmentProfileBinding binding;
    private ProfileManager profileManager;

    private ImageView[] styleViews;
    private TextView[] styleLabels;

    private int selectedStyleIndex = 0;
    private long lastToast = 0;

    private static final long TOAST_LIMIT = 500;

    // === CAMERA RESULT HANDLER ===
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        profileManager = new ProfileManager(requireContext());
        JourneyAdapter adapter = new JourneyAdapter(getContext());
        binding.journeyContainer.setAdapter(adapter);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(false);
        layoutManager.setReverseLayout(true);
        binding.journeyContainer.setLayoutManager(layoutManager);
        binding.journeyContainer.post(() -> binding.journeyContainer.scrollToPosition(0));

        setupAvatarSelection();
        setupButtons();
        setupCameraLauncher();

        loadProfileData();
        loadStats();

        binding.notifButton.setChecked(!Betflix.settings().getBoolean("notifEnabled", true));
        binding.notifButton.setOnCheckedChangeListener((v, disabled) -> {
            Betflix.settings().saveBoolean("notifEnabled", !disabled);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
        loadStats();
    }

    // ------------------------------------------------------------------------
    // CAMERA HANDLING
    // ------------------------------------------------------------------------
    private void setupCameraLauncher() {

        // Permission handler (old way you used in previous project)
        requestPermissionLauncher =
                registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (isGranted) {
                        launchCamera();
                    } else {
                        Toast.makeText(getContext(),
                               R.string.camera_permission_denied_check_your_settings,
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // Camera result handler (same as old project)
        cameraLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                        if (bitmap != null) saveCameraPhoto(bitmap);
                    } else {
                        Toast.makeText(getContext(),
                                R.string.picture_not_saved_check_your_app_permissions,
                                Toast.LENGTH_SHORT).show();
                    }
                });

        binding.btnEditIcon.setOnClickListener(v -> checkCameraPermission());
    }

    private void checkCameraPermission() {
        String permission = android.Manifest.permission.CAMERA;

        if (requireContext().checkSelfPermission(permission)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {

            launchCamera();

        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void launchCamera() {
        try {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), R.string.camera_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void saveCameraPhoto(Bitmap bitmap) {
        try {
            File file = new File(requireContext().getFilesDir(), "profile_photo.jpg");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.close();

            profileManager.setUserCustomPhoto(true);

            if (listener != null) {
                listener.onProfilePictureChanged(bitmap);
            }

            Glide.with(this)
                    .load(file)
                    .circleCrop()
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(binding.imgMainAvatar);
        } catch (Exception e) {
            Toast.makeText(getContext(), R.string.failed_to_save_photo, Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------------------
    // AVATAR SELECTION
    // ------------------------------------------------------------------------
    private void setupAvatarSelection() {

        styleViews = new ImageView[]{
                binding.avatar1,
                binding.avatar2,
                binding.avatar3,
                binding.avatar4,
                binding.avatar5,
                binding.avatar6,
                binding.avatar7,
                binding.avatar8
        };

        styleLabels = new TextView[]{
                binding.styleLabel1,
                binding.styleLabel2,
                binding.styleLabel3,
                binding.styleLabel4,
                binding.styleLabel5,
                binding.styleLabel6,
                binding.styleLabel7,
                binding.styleLabel8
        };

        for (int i = 0; i < styleViews.length; i++) {
            int idx = i;
            styleViews[i].setOnClickListener(v -> {
                profileManager.setUserCustomPhoto(false);
                selectedStyleIndex = idx;
                profileManager.setAvatarStyleIndex(idx);
                updateStyleUI();
                loadMainAvatar();
                toastOnce(styleLabels[idx].getText() + getString(R.string.selected));
                if (listener != null) {
                    listener.onProfilePictureChanged(null);
                }
            });
        }

        binding.btnEditProfile.setOnClickListener(v -> showEditNameDialog());
    }

    private void updateStyleUI() {
        for (int i = 0; i < styleViews.length; i++) {
            boolean selected = (i == selectedStyleIndex);

            styleViews[i].setAlpha(selected ? 1f : 0.7f);
            styleViews[i].setScaleX(selected ? 1.15f : 1f);
            styleViews[i].setScaleY(selected ? 1.15f : 1f);
            styleLabels[i].setTextColor(selected ? 0xFF3B82F6 : 0xFF94A3B8);
        }
    }

    private void loadAvatarPreviews() {
        RequestOptions opt = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .circleCrop()
                .placeholder(R.mipmap.betflix_logo_round);

        for (int i = 0; i < styleViews.length; i++) {
            String url = profileManager.getAvatarUrlForStyle(i);
            Glide.with(this)
                    .load(url)
                    .apply(opt)
                    .into(styleViews[i]);
        }
    }

    private void loadMainAvatar() {

        if (profileManager.hasUserCustomPhoto()) {
            File file = new File(requireContext().getFilesDir(), "profile_photo.jpg");
            if (file.exists()) {
                Glide.with(this)
                        .load(file)
                        .circleCrop()
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .into(binding.imgMainAvatar);
                return;
            }
        }

        String url = profileManager.getAvatarUrl();
        Glide.with(this)
                .load(url)
                .circleCrop()
                .into(binding.imgMainAvatar);
    }

    // ------------------------------------------------------------------------
    // PROFILE DATA
    // ------------------------------------------------------------------------
    private void loadProfileData() {
        binding.txtUsername.setText(profileManager.getUsername());
        binding.txtMemberSince.setText(getString(R.string.member_since) + profileManager.getMemberSince());

        selectedStyleIndex = profileManager.getAvatarStyleIndex();
        updateStyleUI();

        loadMainAvatar();
        loadAvatarPreviews();

        int progress = profileManager.getLevelProgress();
        Betflix.animator().animateProgress("progress_profile_aware", binding.awarenessProgress, progress, 3000);

        binding.awarenessLevel.setText("Awareness Level " + profileManager.getLevel());
        binding.awarenessProgressText.setText(String.format("%d%% / 100%%", progress));
    }

    // ------------------------------------------------------------------------
    // STATS (BADGES, QUIZZES, MONEY)
    // ------------------------------------------------------------------------
    private void loadStats() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
        nf.setMaximumFractionDigits(0);

        Betflix.animator().balanceViewAnimate(binding.txtBalance, Betflix.wallet().getBalance(), "profile_bal");
        Betflix.animator().balanceViewAnimate(binding.txtDebt, Betflix.wallet().getDebt(), "profile_debt");

        // BADGES COMPLETED
        int badgeCount = 0;
        for (Badge b : Betflix.badges().getBadges()) {
            if (b.completed) badgeCount++;
        }
        Betflix.animator().numberViewAnimate(binding.txtGamesPlayed, badgeCount, "profile_badges");

        // QUIZZES COMPLETED
        int quizzesDone = 0;
        for (Quiz q : Betflix.quizzes().getQuizList()) {
            if (q.status == Quiz.Status.COMPLETED) quizzesDone++;
        }
        Betflix.animator().numberViewAnimate(binding.txtGamesWon, quizzesDone, "profile_quizzes");
    }


    // ------------------------------------------------------------------------
    // EDIT NAME
    // ------------------------------------------------------------------------
    private void showEditNameDialog() {
        EditText input = new EditText(requireContext());
        input.setText(profileManager.getUsername());

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.edit_username)
                .setView(input)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String rawName = input.getText().toString().trim();

                    String newName = rawName.length() > 24
                            ? rawName.substring(0, 24)
                            : rawName;

                    if (newName.length() >= 2) {
                        profileManager.setUsername(newName);
                        binding.txtUsername.setText(newName);
                        loadMainAvatar();
                        loadAvatarPreviews();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // ------------------------------------------------------------------------
    // RESET DATA
    // ------------------------------------------------------------------------
    private void setupButtons() {
        binding.btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.reset_all_data)
                    .setMessage(R.string.this_will_permanently_erase_all_progress)
                    .setPositiveButton(R.string.reset, (d, w) -> {
                        profileManager.resetProfile();
                        Betflix.settings().saveInt("debt", 0);
                        loadProfileData();
                        loadStats();
                        Toast.makeText(getContext(), R.string.reset_complete, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }

    // ------------------------------------------------------------------------
    private void toastOnce(CharSequence msg) {
        long now = System.currentTimeMillis();
        if (now - lastToast > TOAST_LIMIT) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            lastToast = now;
        }
    }


    private void updateJourney() {

    }
}