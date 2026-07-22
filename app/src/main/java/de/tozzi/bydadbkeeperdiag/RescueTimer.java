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

import android.content.Context;
import android.os.CountDownTimer;

import java.util.function.Consumer;

final class RescueTimer extends CountDownTimer {
    private static final int DURATION_SECONDS = 180;

    private final Context context;
    private final Consumer<String> update;
    private final Runnable finished;
    private int attempt;

    RescueTimer(Context context, Consumer<String> update, Runnable finished) {
        super(DURATION_SECONDS * 1000L, 1000L);
        this.context = context;
        this.update = update;
        this.finished = finished;
    }

    @Override
    public void onTick(long millisUntilFinished) {
        attempt++;
        int remaining = (int) Math.ceil(millisUntilFinished / 1000.0);
        update.accept(Keeper.rescueTick(
                context,
                attempt,
                remaining,
                context.getString(R.string.rescue_active)));
    }

    @Override
    public void onFinish() {
        attempt = DURATION_SECONDS;
        update.accept(Keeper.rescueTick(
                context,
                attempt,
                0,
                context.getString(R.string.rescue_finished)));
        finished.run();
    }
}
