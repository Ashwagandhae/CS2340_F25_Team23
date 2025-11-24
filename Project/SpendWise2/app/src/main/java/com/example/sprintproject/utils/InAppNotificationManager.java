package com.example.sprintproject.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;

import java.util.LinkedList;
import java.util.Queue;

public class InAppNotificationManager {
    private static InAppNotificationManager instance;

    private final Queue<NotificationData> queue = new LinkedList<>();
    private AlertDialog currentDialog;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private InAppNotificationManager() {
    }

    public static synchronized InAppNotificationManager getInstance() {
        if (instance == null) {
            instance = new InAppNotificationManager();
        }
        return instance;
    }

    public void enqueue(final Context context, final NotificationData data) {
        synchronized (queue) {
            queue.add(data);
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
        NotificationData next;
        synchronized (queue) {
            next = queue.poll();
        }
        if (next == null) {
            return;
        }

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
