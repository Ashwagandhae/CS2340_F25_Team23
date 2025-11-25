package com.example.sprintproject.models;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;

import java.util.LinkedList;
import java.util.Queue;

public class InAppNotificationManager {
    private static InAppNotificationManager instance;

    private final Queue<Notifiable> queue = new LinkedList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private AlertDialog currentDialog;

    private InAppNotificationManager() {
    }

    public static synchronized InAppNotificationManager getInstance() {
        if (instance == null) {
            instance = new InAppNotificationManager();
        }
        return instance;
    }

    // Backwards-compatible enqueue that accepts NotificationData
    public void enqueue(final Context context, final NotificationData data) {
        enqueue(context, (Notifiable) new NotificationWrapper(data));
    }

    // Preferred enqueue that accepts Notifiable (supports decorators)
    public void enqueue(final Context context, final Notifiable notifiable) {
        synchronized (queue) {
            queue.add(notifiable);
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                showNextIfIdle(context);
            }
        });
    }

    private void showNextIfIdle(final Context context) {
        if (currentDialog != null && currentDialog.isShowing()) {
            return;
        }
        Notifiable nextNotifiable;
        synchronized (queue) {
            nextNotifiable = queue.poll();
        }
        if (nextNotifiable == null) {
            return;
        }

        final NotificationData next = nextNotifiable.toNotificationData(context);
        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(next.getTitle());
        b.setMessage(next.getMessage());

        String actionLabel = next.getActionLabel();
        if (actionLabel != null && next.getActionCallback() != null) {
            b.setPositiveButton(actionLabel, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        next.getActionCallback().onAction(context, next);
                    } catch (Exception ignored) {
                    }
                    dialog.dismiss();
                }
            });
        }

        b.setNegativeButton("Dismiss", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        b.setCancelable(true);
        currentDialog = b.create();

        currentDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                currentDialog = null;
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        showNextIfIdle(context);
                    }
                });
            }
        });

        currentDialog.show();
    }

    public void clearAll() {
        synchronized (queue) {
            queue.clear();
        }
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                if (currentDialog != null && currentDialog.isShowing()) {
                    currentDialog.dismiss();
                }
            }
        });
    }

    public boolean hasPending() {
        synchronized (queue) {
            return !queue.isEmpty() || (currentDialog != null && currentDialog.isShowing());
        }
    }
}
