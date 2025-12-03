package com.example.betflix;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

import com.example.betflix.games.Slots.SlotsViewScroller.SlotsFragment;
import com.example.betflix.games.Slots.SlotsViewScroller.Util;

public class SlotsUnitTest {
    @Test
    public void payoutMultipliers_matchDesignForBet100() throws Exception {
        float small = getStaticFloat("SMALL_PRIZE_MULTIPLIER");
        float big   = getStaticFloat("BIG_PRIZE_MULTIPLIER");
        float jack  = getStaticFloat("JACKPOT_MULTIPLIER");

        int bet = 100;

        int smallPrize   = Math.round(bet * small);
        int bigPrize     = Math.round(bet * big);
        int jackpotPrize = Math.round(bet * jack);

        assertEquals(0, smallPrize);     // 2-of-a-kind = free/refund
        assertEquals(800, bigPrize);     // 8x
        assertEquals(4800, jackpotPrize);// 48x
    }

    @Test
    public void payoutMultipliers_matchDesignForBet20() throws Exception {
        float small = getStaticFloat("SMALL_PRIZE_MULTIPLIER");
        float big   = getStaticFloat("BIG_PRIZE_MULTIPLIER");
        float jack  = getStaticFloat("JACKPOT_MULTIPLIER");

        int bet = 20;

        int smallPrize   = Math.round(bet * small);
        int bigPrize     = Math.round(bet * big);
        int jackpotPrize = Math.round(bet * jack);

        assertEquals(0, smallPrize);
        assertEquals(160, bigPrize);
        assertEquals(960, jackpotPrize);
    }

    @Test
    public void payoutMultipliers_matchDesignForBet500() throws Exception {
        float small = getStaticFloat("SMALL_PRIZE_MULTIPLIER");
        float big   = getStaticFloat("BIG_PRIZE_MULTIPLIER");
        float jack  = getStaticFloat("JACKPOT_MULTIPLIER");

        int bet = 500;

        int smallPrize   = Math.round(bet * small);
        int bigPrize     = Math.round(bet * big);
        int jackpotPrize = Math.round(bet * jack);

        assertEquals(0, smallPrize);
        assertEquals(4000, bigPrize);
        assertEquals(24000, jackpotPrize);
    }

    @Test
    public void betBounds_haveExpectedValues() throws Exception {
        int minBet = getStaticInt("BET_MIN");
        int maxBet = getStaticInt("BET_MAX");

        // UPDATE THESE TO YOUR REAL DESIGN VALUES
        assertEquals("Min bet should match design", 20, minBet);
        assertEquals("Max bet should match design", 500, maxBet);
    }

    @Test
    public void outcomeDistribution_hasExpectedCounts() throws Exception {
        int symbolCount = getStaticInt("SYMBOL_COUNT");
        assertEquals("Current design assumes 8 symbols", 8, symbolCount);

        int jackpots = 0;
        int big = 0;
        int small = 0;
        int loss = 0;

        for (int v1 = 0; v1 < symbolCount; v1++) {
            for (int v2 = 0; v2 < symbolCount; v2++) {
                for (int v3 = 0; v3 < symbolCount; v3++) {
                    boolean allSame   = (v1 == v2 && v2 == v3);
                    boolean isJackpot = allSame && (v1 == Util.TRIPLE);

                    if (isJackpot) {
                        jackpots++;
                    } else if (allSame) {
                        big++;
                    } else if (v1 == v2 || v2 == v3 || v1 == v3) {
                        small++;
                    } else {
                        loss++;
                    }
                }
            }
        }

        int total = jackpots + big + small + loss;
        assertEquals(symbolCount * symbolCount * symbolCount, total);

        // For 8 symbols (0–7): 512 total
        assertEquals(1, jackpots);   // TRIPLE/TRIPLE/TRIPLE
        assertEquals(7, big);        // other 3-of-a-kind
        assertEquals(168, small);    // exactly 2-of-a-kind
        assertEquals(336, loss);     // no matches
    }

    // Helper methods
    private int getStaticInt(String fieldName) throws Exception {
        Class<?> c = SlotsFragment.class;
        Field field = c.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.getInt(null);
    }

    private float getStaticFloat(String fieldName) throws Exception {
        Class<?> c = SlotsFragment.class;
        Field field = c.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.getFloat(null);
    }
}
