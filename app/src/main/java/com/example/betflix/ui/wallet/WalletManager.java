package com.example.betflix.ui.wallet;

import android.content.Context;
import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.dashboard.Transaction;
import com.example.betflix.ui.notifications.Notification;
import com.example.betflix.ui.quiz.Quiz;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.*;

public class WalletManager {

    public interface Callback { void run(Transaction transaction); }

    private final List<WalletManager.Callback> listeners = new ArrayList<>();

    public void listen(WalletManager.Callback runnable) { listeners.add(runnable); }

    public final LinkedHashMap<String, Belonging> belongings = new LinkedHashMap<>() {{
        put("Laptop", new Belonging("Laptop", "laptop", 50));
        put("Watch", new Belonging("Watch", "watch", 50));
        put("Gaming Console", new Belonging("Gaming Console", "gamepad", 100));
        put("Sons Laptop", new Belonging("Sons Laptop", "laptop", 200));
        put("Wedding Ring", new Belonging("Wedding Ring", "gem", 800));
    }};

    public final LinkedHashMap<String, MoneySource> moneySources = new LinkedHashMap<>() {{
        put("Pocket", new MoneySource("Pocket", "hands_coins", 100, 100));
        put("Credit Card", new MoneySource("Credit Card", "credit_card", 1000, 1000));
        put("Work Embezzlement", new MoneySource("Work Embezzlement", "business", 7000, 7000));
        put("Family Loan", new MoneySource("Family Loan", "users", 2600, 2600));
        put("Close Friends", new MoneySource("Close Friends", "handshake", 800, 800));
        put("University", new MoneySource("University", "school", 5000, 5000));
    }};

    private final Context context;

    public WalletManager(Context context) {
        this.context = context.getApplicationContext();
    }
    public void loadAsync(Runnable callback) {
        loadMoneySource(() -> loadBelongings(callback));
    }

    private void loadMoneySource(Runnable callback) {
        Betflix.moneySourcesDb().loadAllAsync(list -> {
            if (list.isEmpty()) {
                for (MoneySource source : moneySources.values()) {
                    Betflix.moneySourcesDb().replace(source);
                }
                setActiveSource(moneySources.get("Pocket"));
            } else {
                for (MoneySource source : list) {
                    for (MoneySource s : moneySources.values()) if (s.title.equals(source.title)) source.icon = s.icon;
                    moneySources.put(source.title, source);
                }
                moneySources.get(getActiveSource()).setActive(true);
            }

            callback.run();
        });
    }

    private void loadBelongings(Runnable callback) {
        Betflix.belongingsDb().loadAllAsync(list -> {
            if (list.isEmpty()) {
                for (Belonging belonging : belongings.values()) {
                    Betflix.belongingsDb().replace(belonging);
                }
            } else {
                for (Belonging belonging : list) {
                    for (Belonging s : belongings.values()) if (s.title.equals(belonging.title)) belonging.icon = s.icon;
                    belongings.put(belonging.title, belonging);
                }
            }

            callback.run();
        });
    }

    public String getActiveSource() { return Betflix.settings().getString("active_source"); }
    public void setActiveSource(MoneySource source) {
        Betflix.settings().saveString("active_source", source.title);
        moneySources.forEach((s, m) -> m.setActive(false));
        source.setActive(true);
    }

    public int getBalance() { return getBalance(getActiveSource()); }
    public int getBalance(String title) { return moneySources.get(title).amount; }
    public int getDebt() { return Betflix.settings().getInt("debt"); }

    public List<Quiz> getCompletedQuizzes() {
        return Betflix.quizzes().getQuizList();
    }

    public void setBalance(Transaction data) {
        MoneySource source = moneySources.get(data.source);
        int newBal = source.amount + data.amount;
        data.newBal = Math.max(0, newBal);
        source.amount = data.newBal;

        if (data.amount > 0) {
            source.max = Math.max(source.max, data.newBal);
        } else {
            int debt = getDebt() + data.amount;
            Betflix.settings().saveInt("debt", debt);
            if (debt < -1000) Betflix.badges().badgeComplete("Deep in Debt");
            if (data.amount < -1000) Betflix.badges().badgeComplete("Real-World Cost");
        }

        Betflix.moneySourcesDb().replace(source);
        Betflix.animator().removeAnimation("progress_" + data.source);

        updateStats(data);
        emptyBalance(data);
        moreSources(data);
        allGone();
        for (WalletManager.Callback listener : listeners) listener.run(data);
    }

    public void updateStats(Transaction t) {
        int debt = Betflix.settings().getInt("debt");

        if (debt > 1000) Betflix.badges().badgeComplete("Deep in Debt");
    }
    public void emptyBalance(Transaction t) {
        int i = 6;

        for (MoneySource item : moneySources.values()) {
            if (t.source.equals(item.title) && t.newBal == 0 && t.type == Transaction.Type.LOSS) {
                Betflix.badges().badgeComplete(i);

                Transaction broke = new Transaction(Transaction.Type.BROKE)
                        .setSource(t.source);

                Betflix.transaction().commit(broke);

                Notification data = new Notification(CardData.Type.CRITICAL)
                        .setTitle("Balance Depleted! ")
                        .setDescription("Balance $0 for " + t.source);

                Notification data2 = new Notification(data)
                        .setTitle(t.source + " has been depleted! ")
                        .setDescription("You've used up this source of money.")
                        .setBadgeText("$0");

                Betflix.notifications().show(data, data2);

                careerGone(t);
            }

            i++;
        }
    }

    public void allGone() {
        for (Belonging s : belongings.values()) {
            if (!s.sold) return;
        }

        Betflix.badges().badgeComplete("Liquidated");

        if (getCareer("Work Embezzlement") != 0) {
            if (getCareer("University") != 0) {
                if (getCareer("Credit Card") != 0) {
                    Betflix.badges().badgeComplete("Rock Bottom");
                }
            }
        }
    }

    private void careerGone(Transaction t) {
        long ts = System.currentTimeMillis();

        if (getCareer(t.source) == 0) {
            Betflix.settings().saveLong(t.source, ts);
            moneySources.get(t.source).careerTimestamp = ts;
        }
    }

    private void moreSources(Transaction t) {
        Betflix.settings().saveBoolean(t.source + "_used", true);
        int count = 0;

        for (MoneySource s : moneySources.values()) {
            if (!s.title.equals("Pocket"))
                if (Betflix.settings().getBoolean(s.title + "_used", false))
                    count++;
        }

        if (count == 3) {
            Betflix.badges().badgeComplete("Chasing Funds");
        }
    }

    public Long getCareer(String source) {
        return Betflix.settings().getLong(source);
    }

    public void setSold(Belonging data) {
        data.setSold();
        Betflix.belongingsDb().replace(data);
        belongings.get(data.title).sold = true;

        if (data.title.equals("Wedding Ring")) {
            Betflix.badges().badgeComplete("Eviction Notice");
        }

        Betflix.transaction().belonging(data.amount, data.title);
        Betflix.animator().removeAnimation("progress_" + getActiveSource());
    }

    public void setWelfare(LocalDate date) {
        Betflix.settings().saveString("welfare", date.toString());
        Betflix.transaction().pocket(75, Transaction.Type.WELFARE);
        Betflix.animator().removeAnimation("progress_" + getActiveSource());
    }

    public String getWelfare() {
        return Betflix.settings().getString("welfare");
    }
}