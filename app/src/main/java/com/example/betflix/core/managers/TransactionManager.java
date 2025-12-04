package com.example.betflix.core.managers;

import android.content.Context;
import com.example.betflix.Betflix;
import com.example.betflix.core.models.Transaction;
import com.example.betflix.ui.dashboard.TransactionAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class TransactionManager {
    private Context context;
    public interface Callback { void run(Transaction transaction); }
    public final List<Transaction> history = new ArrayList<>();
    public final List<Transaction> wagers = new ArrayList<>();
    private final List<Callback> listeners = new ArrayList<>();
    public TransactionAdapter adapter;
    Transaction lastBet;
    public void listen(Callback runnable) { listeners.add(runnable); }
    public TransactionManager(Context context) {
        this.context = context;
    }
    public void setAdapter(TransactionAdapter adapter) { this.adapter = adapter; }
    public void loadAsync(Runnable callback) {
        totalWagered = Betflix.settings().getInt("totalWagered");
        sessionsPlayed = Betflix.settings().getInt("sessionsPlayed");
        biggestLoss = Betflix.settings().getInt("biggestLoss");
        totalLoss = Betflix.settings().getInt("totalLoss");
        totalLossCount = Betflix.settings().getInt("totalLossCount");
        totalEarned = Betflix.settings().getInt("totalEarned");
        totalWonCount = Betflix.settings().getInt("totalWon");
        timeSpentGambling = Betflix.settings().getLong("timeSpentGambling");

        Betflix.transactionsDb().loadAllAsync(s -> {
            history.addAll(s);
            callback.run();
        });
    }

    public int totalWagered = 0;
    public int totalWageredCount = 0;
    public int sessionsPlayed = 0;
    public int biggestLoss = 0;
    public int totalLoss = 0;
    public int totalLossCount = 0;
    public int totalEarned = 0;
    public int totalWonCount = 0;
    public long timeSpentGambling = 0;

    public List<Transaction> getHistory() { return history; }
    public void notify(Transaction transaction) {
        history.add(0, transaction);
        listeners.forEach(l -> l.run(transaction));
        updateStats(transaction);
        if (adapter != null) adapter.addTransaction(transaction);
    }

    public void commit(Transaction t) {
        notify(t);
        lastBet = t;
        Betflix.wallet().setBalance(t);
        Betflix.transactionsDb().insert(t);
    }

    public void forfeitGame(Transaction transaction) {
        Transaction T = new Transaction(transaction)
                .setAmount(0)
                .setType(Transaction.Type.QUIT);

        wagers.clear();
        commit(T);
    }

    public void wager(int amount, String game) {
        Transaction T = new Transaction(Transaction.Type.WAGER)
                .setAmount(amount)
                .setSource(Betflix.wallet().getActiveSource())
                .setCategory(game);

        if (!wagers.isEmpty()) forfeitGame(wagers.get(wagers.size() - 1));

        wagers.add(T);
        notify(T);
        Betflix.transactionsDb().insert(T);
    }

    public void raiseWager(int amount, String game) {
        Transaction T = new Transaction(Transaction.Type.WAGER)
                .setAmount(amount)
                .setSource(Betflix.wallet().getActiveSource())
                .setCategory(game);

        wagers.add(T);
        notify(T);
        Betflix.transactionsDb().insert(T);
    }

    public void win(int amount, String game) {
        String wagerString = wagers.stream().map(s -> "" + s.id).collect(Collectors.joining(","));
        Betflix.badges().badgeComplete(2);
        Transaction T = new Transaction(Transaction.Type.WIN)
                .setAmount(amount)
                .setSource("Pocket")
                .setCategory(game)
                .setWagers(wagerString);

        wagers.clear();
        commit(T);
    }

    public void lose(int amount, String game) {
        String wagerString = wagers.stream().map(s -> "" + s.id).collect(Collectors.joining(","));
        Betflix.badges().badgeComplete(3);
        Transaction T = new Transaction(Transaction.Type.LOSS)
                .setAmount(-amount)
                .setSource(Betflix.wallet().getActiveSource())
                .setCategory(game)
                .setWagers(wagerString);

        wagers.clear();
        commit(T);
    }

    public void pocket(int amount, Transaction.Type type) {
        Transaction T = new Transaction(type)
                .setAmount(amount)
                .setSource("Pocket");

        commit(T);
    }

    public void belonging(int amount, String belonging) {
        Transaction t = new Transaction(Transaction.Type.SOLD)
                .setAmount(amount)
                .setSource("Pocket")
                .setCategory(belonging);

        commit(t);
    }

    public void quiz(int amount, String quiz) {
        Transaction t = new Transaction(Transaction.Type.QUIZ)
                .setAmount(amount)
                .setSource("Pocket")
                .setCategory(quiz);

        commit(t);
    }

    public void updateGamblingTime(long time) {
        timeSpentGambling += time;
        Betflix.settings().saveLong("timeSpentGambling", timeSpentGambling);
    }

    public void updateXp(Transaction t) {
        switch (t.type) {
            case WIN:
                Betflix.profile().addXp(1 + new Random().nextInt(5));
                break;
            case LOSS:
                Betflix.profile().addXp(1 + new Random().nextInt(10));
                break;
            case QUIZ:
                Betflix.profile().addXp(10);
                break;
            case SOLD:
                Betflix.profile().addXp(5);
                break;
            case WELFARE:
                Betflix.profile().addXp(5);
                break;
            case BROKE:
                Betflix.profile().addXp(10);
        }
    }

    public void updateStats(Transaction transaction) {
        Transaction.Type type = transaction.type;
        int amount = transaction.amount;

        updateXp(transaction);

        switch (type) {
            case LOSS:
                totalLossCount += 1;
                sessionsPlayed += 1;

                if (amount < 0) {
                    if (amount < biggestLoss) {
                        biggestLoss = amount;
                        Betflix.settings().saveInt("biggestLoss", biggestLoss);
                    }
                    totalLoss += amount;
                    Betflix.settings().saveInt("totalLoss", totalLoss);
                }

                Betflix.settings().saveInt("sessionsPlayed", sessionsPlayed);
                Betflix.settings().saveInt("totalLossCount", totalLossCount);
                break;
            case WIN:
                totalWonCount += 1;
                sessionsPlayed += 1;
                Betflix.settings().saveInt("totalWon", totalWonCount);
                Betflix.settings().saveInt("sessionsPlayed", sessionsPlayed);
            case QUIZ:
            case SOLD:
            case WELFARE:
                totalEarned += amount;
                Betflix.settings().saveInt("totalEarned", totalEarned);
                break;
            case WAGER:
                totalWageredCount += 1;
                totalWagered += amount;
                Betflix.settings().saveInt("totalBet", totalWageredCount);
                Betflix.settings().saveInt("totalWagered", totalWagered);
                break;
        }

        Betflix.games().updateGameStats(transaction);
    }
}
