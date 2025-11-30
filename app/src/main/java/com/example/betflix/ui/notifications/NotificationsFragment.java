package com.example.betflix.ui.notifications;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentNotificationsBinding;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.home.HomeFragment;
import com.google.android.material.card.MaterialCardView;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;
    RecyclerView recyclerView;
    NotificationsAdapter permAdapter;
    private TextView emptyNotifs;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        emptyNotifs = view.findViewById(R.id.noNotifs);
        recyclerView = view.findViewById(R.id.notification_container);

        setNotificationContainer();
        setEmptyNotifications();
    }

    private void setNotificationContainer() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        permAdapter = new NotificationsAdapter(getContext(), Betflix.notifications().getNotifications());
        recyclerView.setAdapter(permAdapter);
        Betflix.notifications().attachPermAdapter(permAdapter);
    }

    private void setEmptyNotifications() {
        if (permAdapter.getItemCount() == 0) emptyNotifs.setVisibility(View.VISIBLE);
        else emptyNotifs.setVisibility(View.GONE);

        Betflix.notifications().listen(notif -> {
            if (permAdapter.getItemCount() == 0) emptyNotifs.setVisibility(View.VISIBLE);
            else emptyNotifs.setVisibility(View.GONE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}