package com.example.betflix.ui.dashboard;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentDashboardMenuBinding;
import com.example.betflix.ui.games.GamesMenuFragment;
import com.example.betflix.ui.wallet.WalletManager;
import org.jetbrains.annotations.NotNull;

public class DashboardMenuFragment extends Fragment {
    public interface OnGraphSelectedListener {
        void onGraphSelected();
    }

    private DashboardMenuFragment.OnGraphSelectedListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Fragment parent = getParentFragment();

        if (parent instanceof DashboardMenuFragment.OnGraphSelectedListener) {
            listener = (DashboardMenuFragment.OnGraphSelectedListener) parent;
        } else {
            throw new RuntimeException("Parent fragment must implement OnGameSelectedListener");
        }
    }

    FragmentDashboardMenuBinding binding;
    RecyclerView transactionContainer;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        binding = FragmentDashboardMenuBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView balView = view.findViewById(R.id.dashboard_balance);
        TextView debtView = view.findViewById(R.id.dashboard_debt);
        TextView timespentView = view.findViewById(R.id.stat_time_spent);
        TextView totalWagerView = view.findViewById(R.id.stat_total_wagered);
        TextView sessionsView = view.findViewById(R.id.stat_sessions_played);
        TextView biggestLossView = view.findViewById(R.id.stat_biggest_loss);
        TextView totalLossView = view.findViewById(R.id.stat_total_lost);
        TextView totalEarnedView = view.findViewById(R.id.stat_total_earned);
        TransactionManager tm = Betflix.transaction();
        WalletManager wm = Betflix.wallet();

        Betflix.animator().balanceViewAnimate(balView, wm.getBalance("Pocket"), "dashboard_bal");
        Betflix.animator().balanceViewAnimate(debtView, wm.getDebt(), "dashboard_debt");
        Betflix.animator().timeViewAnimate(timespentView, tm.timeSpentGambling, "dashboard_time_spent");
        Betflix.animator().balanceViewAnimate(totalWagerView, tm.totalWagered, "dashboard_total_wagered");
        Betflix.animator().numberViewAnimate(sessionsView, tm.sessionsPlayed, "dashboard_sessions_played");
        Betflix.animator().balanceViewAnimate(biggestLossView, tm.biggestLoss, "dashoard_biggest_loss");
        Betflix.animator().balanceViewAnimate(totalLossView, tm.totalLoss, "dashoard_total_loss");
        Betflix.animator().balanceViewAnimate(totalEarnedView, tm.totalEarned, "dashoard_total_earned");

        View moreDetails = view.findViewById(R.id.more_details);
        boolean isTablet = getResources().getBoolean(R.bool.is_tablet);

        if (isTablet) {
            moreDetails.setVisibility(View.INVISIBLE);
        } else {
            moreDetails.setOnClickListener(v -> listener.onGraphSelected());
        }

        transactionContainer = view.findViewById(R.id.transaction_container);
        DividerItemDecoration divider = new DividerItemDecoration(
                transactionContainer.getContext(),
                DividerItemDecoration.VERTICAL
        );

        divider.setDrawable(AppCompatResources.getDrawable(getContext(), R.drawable.tr_divider));

        transactionContainer.addItemDecoration(divider);
        transactionContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        TransactionAdapter adapter = new TransactionAdapter(getContext());
        transactionContainer.setAdapter(adapter);

        Betflix.transaction().setAdapter(adapter);
    }
}
