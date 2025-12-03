package com.example.betflix.ui.profile;

import android.content.Context;
import android.graphics.Bitmap;
import androidx.annotation.NonNull;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.notifications.Notification;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileManager {
    private final Context context;
    
    // Keys for SharedPreferences
    public static final String KEY_USERNAME = "profile_username";
    public static final String KEY_AVATAR_STYLE = "profile_avatar_style";
    public static final String KEY_MEMBER_SINCE = "profile_member_since";
    public static final String KEY_GAMES_PLAYED = "profile_games_played";
    public static final String KEY_GAMES_WON = "profile_games_won";
    public static final String KEY_BIGGEST_WIN = "profile_biggest_win";
    public static final String KEY_TOTAL_WINNINGS = "profile_total_winnings";
    public static final String KEY_HAS_PHOTO = "profile_has_camera_photo";

    // Default values
    public static final String DEFAULT_USERNAME = "Player";
    public static final int DEFAULT_AVATAR_STYLE = 0;

    // DiceBear Avatar Styles - Trending for gaming profiles
    public static final String[] AVATAR_STYLES = {
        "adventurer",      // Fantasy RPG look (Best for games)
        "adventurer-neutral", // Neutral fantasy style
        "pixel-art",       // Retro gaming pixel art
        "bottts",          // Sci-fi robots
        "avataaars",       // Cartoon style avatars
        "lorelei",         // Anime-inspired
        "micah",           // Stylized portraits
        "notionists"       // Modern flat design
    };
    
    // Display names for the styles
    public static final String[] AVATAR_STYLE_NAMES = {
        "Adventurer",
        "Hero",
        "Pixel Art",
        "Robot",
        "Cartoon",
        "Anime",
        "Portrait",
        "Modern"
    };
    
    // DiceBear API base URL
    private static final String DICEBEAR_BASE_URL = "https://api.dicebear.com/9.x/";

    public ProfileManager(Context context) {
        this.context = context;
        initializeProfile();
    }
    public boolean hasUserCustomPhoto() {
        return Betflix.settings().getBoolean(KEY_HAS_PHOTO, false);
    }

    public void setUserCustomPhoto(boolean hasPhoto) {
        Betflix.settings().saveBoolean(KEY_HAS_PHOTO, hasPhoto);
    }
    /**
     * Initialize profile with default values if first time
     */
    private void initializeProfile() {
        String memberSince = Betflix.settings().getString(KEY_MEMBER_SINCE);
        if (memberSince == null || memberSince.isEmpty()) {
            // First time user - set member since date
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            String today = sdf.format(new Date());
            Betflix.settings().saveString(KEY_MEMBER_SINCE, today);
        }
    }
    
    // ========== USERNAME ==========
    
    public String getUsername() {
        String username = Betflix.settings().getString(KEY_USERNAME);
        return (username == null || username.isEmpty()) ? DEFAULT_USERNAME : username;
    }
    
    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            Betflix.settings().saveString(KEY_USERNAME, username.trim());
        }
    }
    
    // ========== AVATAR (DiceBear API) ==========
    
    public int getAvatarStyleIndex() {
        return Betflix.settings().getInt(KEY_AVATAR_STYLE);
    }
    
    public void setAvatarStyleIndex(int styleIndex) {
        if (styleIndex >= 0 && styleIndex < AVATAR_STYLES.length) {
            Betflix.settings().saveInt(KEY_AVATAR_STYLE, styleIndex);
        }
    }
    
    public String getAvatarStyle() {
        int styleIndex = getAvatarStyleIndex();
        if (styleIndex >= 0 && styleIndex < AVATAR_STYLES.length) {
            return AVATAR_STYLES[styleIndex];
        }
        return AVATAR_STYLES[DEFAULT_AVATAR_STYLE];
    }
    
    /**
     * Get the DiceBear avatar URL for the current user
     * The URL is deterministic - same username always generates same avatar
     */
    public String getAvatarUrl() {
        return getAvatarUrl(getUsername(), getAvatarStyle());
    }
    
    /**
     * Get a DiceBear avatar URL for a specific username and style
     */
    public static String getAvatarUrl(String username, String style) {
        // URL encode the username for safety
        String seed = username.replace(" ", "_");
        return DICEBEAR_BASE_URL + style + "/png?seed=" + seed + "&size=256&backgroundColor=0F172A";
    }
    
    /**
     * Get avatar URL for a specific style index (for preview grid)
     */
    public String getAvatarUrlForStyle(int styleIndex) {
        if (styleIndex >= 0 && styleIndex < AVATAR_STYLES.length) {
            return getAvatarUrl(getUsername(), AVATAR_STYLES[styleIndex]);
        }
        return getAvatarUrl();
    }
    
    // ========== MEMBER SINCE ==========
    
    public String getMemberSince() {
        String memberSince = Betflix.settings().getString(KEY_MEMBER_SINCE);
        return (memberSince == null || memberSince.isEmpty()) ? context.getString(R.string.today) : memberSince;
    }
    
    // ========== STATS ==========
    
    public int getGamesPlayed() {
        return Betflix.settings().getInt(KEY_GAMES_PLAYED);
    }
    
    public void incrementGamesPlayed() {
        Betflix.settings().increaseInt(KEY_GAMES_PLAYED);
    }
    
    public int getGamesWon() {
        return Betflix.settings().getInt(KEY_GAMES_WON);
    }
    
    public void incrementGamesWon() {
        Betflix.settings().increaseInt(KEY_GAMES_WON);
    }
    
    public long getBiggestWin() {
        return Betflix.settings().getLong(KEY_BIGGEST_WIN);
    }
    
    public void updateBiggestWin(long amount) {
        if (amount > getBiggestWin()) {
            Betflix.settings().saveLong(KEY_BIGGEST_WIN, amount);
        }
    }
    
    public long getTotalWinnings() {
        return Betflix.settings().getLong(KEY_TOTAL_WINNINGS);
    }
    
    public void addToTotalWinnings(long amount) {
        if (amount > 0) {
            long current = getTotalWinnings();
            Betflix.settings().saveLong(KEY_TOTAL_WINNINGS, current + amount);
        }
    }
    
    // ========== RESET ==========
    
    public void resetProfile() {
        Betflix.settings().saveString(KEY_USERNAME, DEFAULT_USERNAME);
        Betflix.settings().saveInt(KEY_AVATAR_STYLE, DEFAULT_AVATAR_STYLE);
        Betflix.settings().saveInt(KEY_GAMES_PLAYED, 0);
        Betflix.settings().saveInt(KEY_GAMES_WON, 0);
        Betflix.settings().saveLong(KEY_BIGGEST_WIN, 0);
        Betflix.settings().saveLong(KEY_TOTAL_WINNINGS, 0);
        // Keep member since date - just reset stats
    }
    
    /**
     * Record a game result - call this after each game
     */
    public void recordGameResult(boolean won, long winAmount) {
        incrementGamesPlayed();
        if (won) {
            incrementGamesWon();
            if (winAmount > 0) {
                updateBiggestWin(winAmount);
                addToTotalWinnings(winAmount);
            }
        }
    }

    // ======= PROFILE ==

    public int getLevel() {
        return Betflix.settings().getInt("level", 1);
    }

    public int getCurrentXp() {
        return Betflix.settings().getInt("xp", 0);
    }

    /** * HELPER: Calculates the TOTAL cumulative XP required to reach a specific level.
     * Formula: 5 * (L-1) * (L+2) matches your request (20, 50, 90, etc.)
     */
    public int getXpRequiredForLevel(int level) {
        if (level <= 1) return 0;
        return 5 * (level - 1) * (level + 2);
    }

    public int getLevelProgress() {
        int level = getLevel();
        int totalXp = getCurrentXp();

        // The total XP needed to have reached the CURRENT level
        int startOfCurrentLevel = getXpRequiredForLevel(level);

        // The total XP needed to reach the NEXT level
        int startOfNextLevel = getXpRequiredForLevel(level + 1);

        // How much XP is required strictly for this specific level (e.g., 20, 30, or 40)
        int xpRange = startOfNextLevel - startOfCurrentLevel;

        // How much XP the user has gained inside this specific level
        int xpProgress = totalXp - startOfCurrentLevel;

        // Safety check to prevent negative progress
        if (xpProgress < 0) xpProgress = 0;

        return (int)((xpProgress * 100f) / xpRange);
    }

    public long levelUnlocked(int level) {
        return Betflix.settings().getLong("level_" + level);
    }

    public void addXp(int amt, String key) {
        boolean exists = Betflix.settings().getBoolean(key, false);
        if (!exists) {
            addXp(amt);
            Betflix.settings().saveBoolean(key, true);
        }
    }

    public void addXp(int amt) {
        int currentXp = getCurrentXp() + amt;
        Betflix.settings().saveInt("xp", currentXp);

        int currentLevel = getLevel();

        // Check if we have enough XP to reach the NEXT level
        while (currentXp >= getXpRequiredForLevel(currentLevel + 1)) {
            currentLevel++;
            Betflix.settings().saveLong("level_" + currentLevel, System.currentTimeMillis());
            Betflix.settings().saveInt("level", currentLevel);

            Notification data1 = new Notification(CardData.Type.INFO)
                    .setTitle("Awareness Level Up!")
                    .setDescription("You reached level " + currentLevel)
                    .setIconRes(R.drawable.trending_up);

            Notification data2 = new Notification(data1)
                    .setTitle("You are now level " + currentLevel + "!")
                    .setDescription("Check out your profile for more details!");

            Betflix.notifications().show(data1, data2);
        }
    }
}
