/*
 * BYD Unlock
 *
 * Copyright (c) 2026 Stephan Schreiber
 *
 * Project concept, requirements, testing and release:
 * Stephan Schreiber (GitHub: @DottoreTozzi)
 *
 * Implementation created with development assistance
 * from OpenAI ChatGPT.
 *
 * SPDX-License-Identifier: MIT
 */

package de.tozzi.bydadbkeeperdiag;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

final class Scheduler {
    private static final long[] DELAYS_MS = {
            10_000L,
            30_000L,
            60_000L,
            120_000L,
            300_000L
    };

    private Scheduler() {
    }

    static void scheduleAll(Context context) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            Keeper.record(context, "AlarmManager unavailable");
            return;
        }

        long now = SystemClock.elapsedRealtime();
        for (int index = 0; index < DELAYS_MS.length; index++) {
            long delay = DELAYS_MS[index];
            Intent intent = new Intent(context, RetryReceiver.class)
                    .setAction("de.tozzi.bydadbkeeperdiag.RETRY")
                    .putExtra("delay_seconds", (int) (delay / 1000L));
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    1000 + index,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    now + delay,
                    pendingIntent);
        }
        Keeper.record(context, "Scheduled boot retries at 10,30,60,120,300 seconds");
    }
}
