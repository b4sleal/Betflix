package com.example.betflix.ui.dashboard;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.games.Game;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.*;

public class DashboardGraphsFragment extends Fragment {

    private PieChart pieWinsLosses;
    private LineChart lineBalance;
    private PieChart pieGamesPlayed;
    private TextView mostPlayedText;

    public DashboardGraphsFragment() { /* required empty */ }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard_graphs, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        pieWinsLosses = view.findViewById(R.id.chart_wins_losses);
        lineBalance = view.findViewById(R.id.chart_balance);
        pieGamesPlayed = view.findViewById(R.id.chart_games_played);
        mostPlayedText = view.findViewById(R.id.games_most_played);

        setupChartDefaults();
    }

    @Override
    public void onResume() {
        super.onResume();
        // refresh charts with latest data
        refreshCharts();
    }

    private void setupChartDefaults() {
        // Pie charts default style
        for (PieChart p : new PieChart[] { pieWinsLosses, pieGamesPlayed }) {
            p.setUsePercentValues(false);
            p.getDescription().setEnabled(false);
            p.setDrawHoleEnabled(false);
//            p.setHoleRadius(20f);
//            p.setTransparentCircleRadius(45f);
            p.setEntryLabelColor(Color.WHITE);
            p.setEntryLabelTextSize(11f);
            Legend l = p.getLegend();
            l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
            l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
            l.setTextColor(Color.parseColor("#BBBBBB"));
        }

        // Line chart defaults
        lineBalance.getDescription().setEnabled(false);
        lineBalance.setTouchEnabled(false);
        lineBalance.setDrawGridBackground(false);
        lineBalance.getAxisRight().setEnabled(false);
        lineBalance.getXAxis().setTextColor(Color.parseColor("#BBBBBB"));
        lineBalance.getAxisLeft().setTextColor(Color.parseColor("#BBBBBB"));
        lineBalance.getLegend().setEnabled(false);
    }

    private void refreshCharts() {
        TransactionManager tm = Betflix.transaction();
        int wins = tm.totalWonCount;
        int lossesCount = tm.totalLossCount;

        setupWinsLossPie(wins, lossesCount);

        setupGamesPlayedPie();

        setupBalanceLine(tm);
    }

    private void setupWinsLossPie(int winsCount, int lossesCount) {
        List<PieEntry> entries = new ArrayList<>();
        Log.d("test", "" + lossesCount + " " + winsCount);
        if ((winsCount + lossesCount) > 0) {
            if (winsCount > 0) entries.add(new PieEntry(winsCount, "Wins"));
            if (lossesCount > 0) entries.add(new PieEntry(lossesCount, "Losses"));
        } else {
            entries.add(new PieEntry(0.1f, "Wins"));
            entries.add(new PieEntry(0.1f, "Losses"));
        }

        PieDataSet ds = new PieDataSet(entries, "");
        ds.setSliceSpace(2f);
        ds.setSelectionShift(6f);
        ds.setColors(Color.parseColor("#00E676"), Color.parseColor("#FF5252"));
        ds.setValueTextColor(Color.WHITE);
        ds.setValueTextSize(12f);

        PieData data = new PieData(ds);
        pieWinsLosses.setData(data);

        Description desc = new Description();
        desc.setText("");
        pieWinsLosses.setDescription(desc);

        pieWinsLosses.invalidate();
        pieWinsLosses.animateY(600);
    }

    private void setupGamesPlayedPie() {
        LinkedHashMap<String, Game> map = Betflix.games().getGames();
        List<PieEntry> entries = new ArrayList<>();
        PieDataSet ds;

        String most = null;
        int mostCount = -1;

        for (Game e : map.values()) {
            if (e.playCount > 0) entries.add(new PieEntry(e.playCount, e.title));
            if (e.playCount > mostCount) { mostCount = e.playCount; most = e.title; }
        }

        if (entries.isEmpty()) {
            // fallback: use sessions per game from Betflix.settings or zeroed sample
            entries.add(new PieEntry(0.1f, "Slots"));
            entries.add(new PieEntry(0.1f, "Blackjack"));
            entries.add(new PieEntry(0.1f, "Roulette"));
            ds = new PieDataSet(entries, "");
            ds.setColors(Color.parseColor("#4FC3F7"), Color.parseColor("#FFB74D"), Color.parseColor("#CE93D8"));
            ds.setValueTextColor(Color.WHITE);
            pieGamesPlayed.setData(new PieData(ds));
            pieGamesPlayed.invalidate();
            pieGamesPlayed.animateY(600);
            mostPlayedText.setText("Most played: None");
        } else {
            ds = new PieDataSet(entries, "");
            ds.setColors(Color.parseColor("#4FC3F7"), Color.parseColor("#FFB74D"), Color.parseColor("#CE93D8"), Color.parseColor("#81C784"));
            ds.setValueTextColor(Color.WHITE);
            ds.setSliceSpace(2f);

            pieGamesPlayed.setData(new PieData(ds));
            pieGamesPlayed.invalidate();
            pieGamesPlayed.animateY(600);

            if (most != null) mostPlayedText.setText(getString(R.string.most_played_fmt, most, mostCount));
            else mostPlayedText.setText("Most played: -");
        }
    }

    private void setupBalanceLine(TransactionManager tm) {
        // 1. Always start at the known starting balance
        float running = 100f;

        // 2. Get history in chronological order (oldest → newest)
        List<Transaction> hist = new ArrayList<>(tm.getHistory());
        Collections.reverse(hist);

        List<Entry> entries = new ArrayList<>();
        int x = 0;

        // First point = starting balance
        entries.add(new Entry(x++, running));

        for (Transaction t : hist) {
            switch (t.type) {
                case LOSS:
                    if ("Pocket".equals(t.source)) running += t.amount;
                    break;
                case WIN:
                case QUIZ:
                case WELFARE:
                case SOLD:
                    running += t.amount;
                    break;
            }

            entries.add(new Entry(x++, running));
        }

        // If user has no history, show simple straight line (100)
        if (entries.size() <= 1) {
            entries.clear();
            entries.add(new Entry(0, 100));
            entries.add(new Entry(1, 100));
        }

        // === Create and style the line ===
        LineDataSet ds = new LineDataSet(entries, "Balance");
        ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        ds.setDrawFilled(true);
        ds.setDrawCircles(false);
        ds.setLineWidth(2f);
        ds.setColor(Color.parseColor("#00E676"));
        ds.setFillColor(Color.parseColor("#00E676"));
        ds.setFillAlpha(30);
        ds.setDrawValues(false);

        LineData data = new LineData(ds);
        lineBalance.setData(data);
        lineBalance.invalidate();
        lineBalance.animateY(600);
    }
}