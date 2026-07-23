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

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? "UNKNOWN" : String.valueOf(intent.getAction());
        Keeper.enableBoth(context, "BOOT_RECEIVER:" + action);
        Scheduler.scheduleAll(context);
    }
}
