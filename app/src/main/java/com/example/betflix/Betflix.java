package com.example.betflix;

import android.app.Application;
import android.content.SharedPreferences;
import com.example.betflix.db.*;
import com.example.betflix.ui.games.GamesManager;
import com.example.betflix.ui.home.BadgeManager;
import com.example.betflix.ui.notifications.NotificationsManager;
import com.example.betflix.ui.dashboard.TransactionManager;
import com.example.betflix.ui.profile.ProfileManager;
import com.example.betflix.ui.quiz.QuizManager;
import com.example.betflix.ui.wallet.ViewAnimator;
import com.example.betflix.ui.wallet.WalletManager;

import java.util.ArrayList;
import java.util.List;


public class Betflix extends Application {
    private static Betflix instance;
    Util util;
    Loader loader;
    ViewAnimator animator;

    BetflixDatabase db;
    MoneySourcesDatabase moneySourcesDb;
    BelongingsDatabase belongingsDb;
    TransactionsDatabase transactionsDb;
    NotificationsDatabase notificationsDb;
    QuizzesDatabase quizzesDb;

    GamesManager games;
    WalletManager wallet;
    TransactionManager transactions;
    BadgeManager badges;
    NotificationsManager notifications;
    QuizManager quizzes;
    SettingsManager settings;
    ProfileManager profile;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        util = new Util();
        loader = new Loader();
        animator = new ViewAnimator(this);

        db = new BetflixDatabase(this);
//        db.onUpgrade(db.getWritableDatabase(), 1, 5);
//        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
//        prefs.edit().clear().apply();

        moneySourcesDb = new MoneySourcesDatabase(this, db);
        belongingsDb = new BelongingsDatabase(this, db);
        transactionsDb = new TransactionsDatabase(this, db);
        notificationsDb = new NotificationsDatabase(this, db);
        quizzesDb = new QuizzesDatabase(this, db);

        wallet = new WalletManager(this);
        badges = new BadgeManager(this);
        notifications = new NotificationsManager(this);
        transactions = new TransactionManager(this);
        quizzes = new QuizManager(this);
        settings = new SettingsManager(this);
        profile = new ProfileManager(this);
        games = new GamesManager(this);

        wallet.loadAsync(loader::onLoadComplete);
        transactions.loadAsync(loader::onLoadComplete);
        quizzes.loadAsync(loader::onLoadComplete);
        notifications.loadAsync(loader::onLoadComplete);
        badges.loadAsync(loader::onLoadComplete);

        // Tower of god
//        settings.loadAsync(() -> {
//            badges.loadAsync(() -> {
//                wallet.loadAsync(() -> {
//                    transaction.loadAsync(() -> {
//                        notifications.loadAsync(() -> {
//                            waiters.forEach(ReadyCallback::onReady);
//                            ready = true;
//                        });
//                    });
//                });
//            });
//        });
    }

    public static GamesManager games() { return instance.games; }
    public static WalletManager wallet() { return instance.wallet; }
    public static BadgeManager badges() { return instance.badges; }
    public static NotificationsManager notifications() { return instance.notifications; }
    public static TransactionManager transaction() { return instance.transactions; }
    public static ViewAnimator animator() { return instance.animator; }
    public static SettingsManager settings() { return instance.settings; }
    public static ProfileManager profile() { return instance.profile; }
    public static QuizManager quizzes() { return instance.quizzes; }
    public static Util util() { return instance.util; }
    public static BetflixDatabase db() { return instance.db; }
    public static MoneySourcesDatabase moneySourcesDb() { return instance.moneySourcesDb; }
    public static BelongingsDatabase belongingsDb() { return instance.belongingsDb; }
    public static TransactionsDatabase transactionsDb() { return instance.transactionsDb; }
    public static NotificationsDatabase notificationsDb() { return instance.notificationsDb; }
    public static QuizzesDatabase quizzesDb() { return instance.quizzesDb; }
    public static Loader loader() { return instance.loader; }

    public static class Loader {
        public interface ReadyCallback { void onReady(); }
        private List<ReadyCallback> waiters = new ArrayList<>();
        private boolean ready;
        private int completed = 0;
        private int LOADS = 5;
        public void onReady(ReadyCallback cb) {
            if (ready) cb.onReady();
            else waiters.add(cb);
        }

        public void onLoadComplete() {
            completed++;

            if (completed == LOADS) {
                ready = true;
                db().getReadableDatabase(); // database live watching
                waiters.forEach(ReadyCallback::onReady);
            }
        }
    }
}
