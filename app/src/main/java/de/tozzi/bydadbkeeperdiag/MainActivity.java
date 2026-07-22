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

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private TextView status;
    private Button startRescueButton;
    private Button stopRescueButton;
    private RescueTimer rescueTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        status = findViewById(R.id.status);
        Button enableButton = findViewById(R.id.enable_adb);
        startRescueButton = findViewById(R.id.start_rescue);
        stopRescueButton = findViewById(R.id.stop_rescue);

        enableButton.setOnClickListener(view ->
                status.setText(Keeper.runDiagnostics(this, "MANUAL_ENABLE")));
        startRescueButton.setOnClickListener(view -> startRescue());
        stopRescueButton.setOnClickListener(view -> stopRescue("RESCUE_STOPPED"));

        status.setText(Keeper.runDiagnostics(this, "ACTIVITY_START"));
        updateButtons(false);
    }

    private void startRescue() {
        if (rescueTimer != null) {
            rescueTimer.cancel();
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        updateButtons(true);
        status.setText(Keeper.runDiagnostics(this, "RESCUE_START"));
        rescueTimer = new RescueTimer(
                this,
                text -> status.setText(text),
                () -> {
                    rescueTimer = null;
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    updateButtons(false);
                });
        rescueTimer.start();
    }

    private void stopRescue(String trigger) {
        if (rescueTimer != null) {
            rescueTimer.cancel();
            rescueTimer = null;
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        updateButtons(false);
        status.setText(Keeper.runDiagnostics(this, trigger));
    }

    private void updateButtons(boolean running) {
        startRescueButton.setEnabled(!running);
        stopRescueButton.setEnabled(running);
    }
}
