package com.example.betflix.ui.notifications;

import android.content.Context;
import androidx.annotation.NonNull;
import com.example.betflix.Betflix;

import java.util.ArrayList;
import java.util.List;

public class NotificationsManager {
    private final Context context;
    private NotificationsAdapter permAdapter;
    private final List<NotificationsAdapter> tempAdapters = new ArrayList<>();
    public final List<Notification> persistentList = new ArrayList<>(); // shared across fragments

    public NotificationsManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void loadAsync(Runnable callback) {
        Betflix.notificationsDb().loadAllAsync(list -> {
            persistentList.addAll(list);
            callback.run();
        });
    }

    public List<Notification> getNotifications() { return persistentList; }

    public void attachPermAdapter(NotificationsAdapter adapter) { this.permAdapter = adapter; }
    public void attachTempAdapter(NotificationsAdapter adapter) { this.tempAdapters.add(adapter); }

    public void show(@NonNull Notification tempData, @NonNull Notification permData) {
        tempAdapters.forEach((v) -> v.addTemp(tempData));
        persistentList.add(0, permData);
        if (permAdapter != null) permAdapter.addPermanent(permData);
        Betflix.notifications().notify(permData);
        Betflix.notificationsDb().insert(permData);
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
