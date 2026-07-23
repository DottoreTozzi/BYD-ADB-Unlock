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
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int MENU_REFRESH = 100;
    private static final int MENU_START_RESCUE = 101;
    private static final int MENU_STOP_RESCUE = 102;

    private TextView status;
    private RescueTimer rescueTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        status = findViewById(R.id.status);
        Button enableButton = findViewById(R.id.enable_adb);
        View overflowButton = findViewById(R.id.overflow_menu);

        enableButton.setOnClickListener(view -> status.setText(
                Keeper.runDiagnostics(this, "MANUAL_ENABLE_BOTH", true)));
        overflowButton.setOnClickListener(this::showOverflowMenu);

        status.setText(Keeper.runDiagnostics(this, "ACTIVITY_START", false));
    }

    private void showOverflowMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, MENU_REFRESH, 0, R.string.menu_refresh);
        popup.getMenu().add(0, MENU_START_RESCUE, 1, R.string.menu_start_rescue)
                .setEnabled(rescueTimer == null);
        popup.getMenu().add(0, MENU_STOP_RESCUE, 2, R.string.menu_stop_rescue)
                .setEnabled(rescueTimer != null);
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == MENU_REFRESH) {
                status.setText(Keeper.runDiagnostics(
                        this, "MANUAL_REFRESH", false));
                return true;
            }
            if (itemId == MENU_START_RESCUE) {
                startRescue();
                return true;
            }
            if (itemId == MENU_STOP_RESCUE) {
                stopRescue("RESCUE_STOPPED");
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void startRescue() {
        if (rescueTimer != null) {
            rescueTimer.cancel();
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        status.setText(Keeper.runDiagnostics(this, "RESCUE_START", true));
        rescueTimer = new RescueTimer(
                this,
                text -> status.setText(text),
                () -> {
                    rescueTimer = null;
                    getWindow().clearFlags(
                            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                });
        rescueTimer.start();
    }

    private void stopRescue(String trigger) {
        if (rescueTimer != null) {
            rescueTimer.cancel();
            rescueTimer = null;
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        status.setText(Keeper.runDiagnostics(this, trigger, false));
    }

    @Override
    protected void onDestroy() {
        if (rescueTimer != null) {
            rescueTimer.cancel();
            rescueTimer = null;
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onDestroy();
    }
}
