package com.example.betflix.ui.wallet;

import com.example.betflix.R;

import java.util.LinkedHashMap;
import java.util.Map;

public class WalletManager {

    private static WalletManager instance;
    private final Map<String, WalletSource> balances = new LinkedHashMap<>();
    private String activeSource = "Pocket";
    private int totalWagered = 0;

    public static final Object[][] WALLET_DATA = {
            {"Pocket", 100, R.drawable.hands_coins},
            {"Credit Card", 1000, R.drawable.credit_card},
            {"Work Embezzlement", 7000, R.drawable.business},
            {"Family Loans", 2600, R.drawable.users},
            {"Close Friends", 800, R.drawable.handshake},
            {"University Tuition", 5000, R.drawable.school}
    };

    private WalletManager() {
        for (Object[] wallet : WALLET_DATA) {
            String title = (String) wallet[0];
            int amount = (int) wallet[1];

            balances.put(title, new WalletSource(amount, amount));
        }
    }

    public Map<String, WalletSource> getBalances() { return balances; }
    public String getActiveSource() { return activeSource; }
    public void setActiveSource(String key) { activeSource = key; }
    public static String formatAmount(int value) { return "$" + String.format("%,d", value); }

    public static WalletManager getInstance() {
        if (instance == null) instance = new WalletManager();
        return instance;
    }

    public int getBalance() {
        WalletSource src = balances.get(getActiveSource());

        return (src != null) ? src.current : 0;
    }

    public void setBalance(int value) {
        WalletSource src = balances.get(getActiveSource());
        if (src != null) src.current = Math.max(0, Math.min(value, src.max));
    }

    public void setBalance(int value, String type) {
        WalletSource src = balances.get(getActiveSource());
        if (src == null) return;

        int new_balance = Math.max(0, Math.min(value, src.max));

        switch (type) {
            case "+":
                src.current += new_balance;
                break;
            case "-":
                src.current -= new_balance;
                break;
            case "*":
                src.current *= new_balance;
                break;
            case "/":
                src.current /= new_balance;
                break;
        }
    }

    public static class WalletSource {
        public int current;
        public int max;

        public WalletSource(int current, int max) {
            this.current = current;
            this.max = max;
        }
    }
}