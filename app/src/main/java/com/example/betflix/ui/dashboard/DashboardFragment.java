package com.example.betflix.ui.dashboard;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentDashboardBinding;
import com.example.betflix.ui.games.GamesMenuFragment;
import com.example.betflix.ui.wallet.WalletManager;

public class DashboardFragment extends Fragment implements DashboardMenuFragment.OnGraphSelectedListener {

    private FragmentDashboardBinding binding;
    boolean isTablet;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        DashboardViewModel dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        binding = FragmentDashboardBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        isTablet = getResources().getBoolean(R.bool.is_tablet);

        if (savedInstanceState == null) {
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.dashboard_menu_container, new DashboardMenuFragment())
                    .commit();

            if (isTablet) {
                getChildFragmentManager()
                        .beginTransaction()
                        .replace(R.id.dashboard_graphs_container, new DashboardGraphsFragment())
                        .commit();
            }
        }

    }

    @Override
    public void onGraphSelected() {
        getChildFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.slide_in_left, android.R.anim.fade_out,
                        android.R.anim.fade_in, android.R.anim.slide_out_right)
                .replace(R.id.dashboard_menu_container, new DashboardGraphsFragment()) // replace the current container
                .addToBackStack(null)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}