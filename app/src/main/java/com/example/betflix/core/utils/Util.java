package com.example.betflix.core.utils;

import java.text.NumberFormat;

public class Util {
    public interface Runnable<T> {
        void run(T param);
    }
    public String getTimeFrom(long time) {
        long seconds = time / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        seconds %= 60;
        minutes %= 60;

        String result = "";

        if (hours > 0) {
            result += hours + "h";
        } else if (minutes > 0) {
            result += minutes + "m";
        } else if (seconds > 0 || result.isEmpty()) { // show seconds if it's the only unit
            result += seconds + "s";
        }

        return result.trim();
    }

    public static String formatAmount(int value) { return NumberFormat.getCurrencyInstance().format(value); }
    public static String formatAmount(float value) { return NumberFormat.getCurrencyInstance().format(value); }


}
