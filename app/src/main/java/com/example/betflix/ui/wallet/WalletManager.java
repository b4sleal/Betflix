package com.example.betflix.ui.wallet;

import com.example.betflix.R;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class WalletManager {
    private static WalletManager instance;
    private final Map<String, Object> user_data = new HashMap<>();

    public static final Object[][] WALLET_DATA = {
            {"Pocket", 100, R.drawable.hands_coins},
            {"Credit Card", 1000, R.drawable.credit_card},
            {"Work Embezzlement", 7000, R.drawable.business},
            {"Family Loans", 2600, R.drawable.users},
            {"Close Friends", 800, R.drawable.handshake},
            {"University Tuition", 5000, R.drawable.school}
    };

    public static final Object[][] BELONGINGS_DATA = {
            {"Laptop2", 50, R.drawable.laptop},
            {"Laptop3", 50, R.drawable.laptop},
            {"Laptop", 700, R.drawable.laptop},
            {"Watch", 500, R.drawable.watch},
            {"Gaming Console", 900, R.drawable.gamepad}
    };

    private WalletManager() {
        for (Object[] wallet : WALLET_DATA) {
            String title = (String) wallet[0];
            int amount = (int) wallet[1];

            user_data.put(title, amount);
            user_data.put(title + "max", amount);
        }

        for (Object[] wallet : BELONGINGS_DATA) {
            String title = (String) wallet[0];
            int amount = (int) wallet[1];

            user_data.put(title, amount);
        }
    }

    public static WalletManager getInstance() {
        if (instance == null) instance = new WalletManager();
        return instance;
    }

    public boolean hasData(String key) { return user_data.containsKey(key); }
    public Object saveData(String key, Object value) { user_data.put(key, value); return value;}
    public void deleteData(String key) { user_data.remove(key); }
    public Object getData(String key) { return user_data.get(key); }
    public Object getData(String key, Object def) { return hasData(key) ? getData(key) : saveData(key, def); }

    public String getActiveSource() { return (String) getData("active_source", "Pocket"); }
    public static String formatAmount(int value) { return NumberFormat.getCurrencyInstance().format(value); }
    public static String formatAmount(float value) { return NumberFormat.getCurrencyInstance().format(value); }
    public String getBalanceFormat() { return formatAmount(getBalance()); }

    public int getBalance() { return getBalance(getActiveSource()); }
    public void setBalance(int value, String type) { setBalance(value, type, getActiveSource()); }


    public int getBalance(String title) { return (int) getData(title); }
    public void setBalance(int value, String type, String source) {
        int amt = (int) getData(source);
        int max = (int) getData(source + "max");
        int new_bal = Math.max(0, value);

        switch (type) {
            case "+":
                saveData(source, amt + new_bal);
                saveData(source + "max", Math.max(max, amt + new_bal));
                break;
            case "-":
                saveData(source, amt - new_bal);
                int debt = (int) getData("debt_" + source, 0);
                saveData("debt_" + source, debt + new_bal);
                break;

//            < optional, talk with basi (nutsogreat) if needed >
//            case "*":
//                saveData(source, amt * new_bal);
//                saveData(source + "max", Math.max(max, amt * new_bal));
//                break;
//            case "/":
//                saveData(source, amt / new_bal);
//                break;
//            case "":
//                saveData(source, new_bal);
//                saveData(source + "max", Math.max(max, new_bal));
//                break;
        }
    }
}