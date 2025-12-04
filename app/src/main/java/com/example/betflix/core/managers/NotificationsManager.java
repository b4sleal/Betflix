package com.example.betflix.core.managers;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.core.models.Notification;
import com.example.betflix.ui.notifications.NotificationsAdapter;

import java.util.ArrayList;
import java.util.List;

public class NotificationsManager {
    private final Context context;
    private NotificationsAdapter permAdapter;
    private final List<NotificationsAdapter> tempAdapters = new ArrayList<>();
    public final List<Notification> persistentList = new ArrayList<>(); // shared across fragments
    public final List<Notification> tempList = new ArrayList<>();
    public boolean tempEnabled;
    public NotificationsManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void loadAsync(Runnable callback) {
        tempEnabled = Betflix.settings().getBoolean("notifEnabled", true);

        Betflix.notificationsDb().loadAllAsync(list -> {
            persistentList.addAll(list);
            callback.run();
        });
    }

    public List<Notification> getNotifications() { return persistentList; }

    public void attachPermAdapter(NotificationsAdapter adapter) { this.permAdapter = adapter; }
    public void attachTempAdapter(NotificationsAdapter adapter) { this.tempAdapters.add(adapter); }

    public void show(@NonNull Notification tempData, @NonNull Notification permData) {
        persistentList.add(0, permData);
        if (tempEnabled) tempList.add(0, tempData);
        if (tempEnabled) tempAdapters.forEach(adapter -> adapter.addTemp(tempData));
        if (permAdapter != null) permAdapter.addPermanent(permData);

        Betflix.notifications().notify(permData);
        Betflix.notificationsDb().insert(permData);
    }

    public void refreshTempAdapters(int index) {
        for (NotificationsAdapter adapter : tempAdapters) {
            adapter.notifyItemRemoved(index);
        }
    }

    public void createTempContainer(AppCompatActivity context , int resId) {
        RecyclerView notif_overlay = context.findViewById(resId);

        notif_overlay.setLayoutManager(new LinearLayoutManager(context));
        notif_overlay.setItemAnimator(null);

        NotificationsAdapter adapter = new NotificationsAdapter(context, tempList);
        notif_overlay.setAdapter(adapter);

        Betflix.notifications().attachTempAdapter(adapter);
        Betflix.notifications().listen(notif ->
                notif_overlay.post(() -> notif_overlay.scrollToPosition(0))
        );
    }

    public interface Callback { void run(Notification data); }

    private final List<NotificationsManager.Callback> listeners = new ArrayList<>();

    public void listen(NotificationsManager.Callback runnable) { listeners.add(runnable); }
    public void notify(Notification data) {
        listeners.forEach(l -> l.run(data));
    }

    public void deleteNotification(Notification data) {
        persistentList.remove(data);
        Betflix.notificationsDb().deleteById(data.id);
    }
}
