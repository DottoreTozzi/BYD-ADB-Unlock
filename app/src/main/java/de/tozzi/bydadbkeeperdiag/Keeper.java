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

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Process;
import android.provider.Settings;
import android.util.Log;

import java.util.Locale;

public final class Keeper {
    static final String TAG = "BYDAdbRescue";
    static final String ADB_ENABLED = "adb_enabled";
    static final String KEY_TEST = "de_tozzi_bydadbkeeperdiag_test";
    static final String KEY_TICK = "de_tozzi_bydadbkeeperdiag_tick";
    static final String KEY_REMAINING = "de_tozzi_bydadbkeeperdiag_remaining";
    static final String KEY_RESULT = "de_tozzi_bydadbkeeperdiag_last_result";

    private static final String WRITE_SECURE_SETTINGS =
            "android.permission.WRITE_SECURE_SETTINGS";
    private static final int UNKNOWN = -99;
    private static final int HISTORY_LIMIT = 32_768;

    private Keeper() {
    }

    public static boolean hasPermission(Context context) {
        return context.checkSelfPermission(WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static AdbResult enable(Context context, String trigger) {
        if (!hasPermission(context)) {
            String message = trigger + " permission=false";
            Log.w(TAG, message);
            save(context, message);
            return new AdbResult(readAdbEnabled(context), false, readAdbEnabled(context));
        }

        ContentResolver resolver = context.getContentResolver();
        int before = Settings.Global.getInt(resolver, ADB_ENABLED, UNKNOWN);
        boolean put = Settings.Global.putInt(resolver, ADB_ENABLED, 1);
        int after = Settings.Global.getInt(resolver, ADB_ENABLED, UNKNOWN);
        AdbResult result = new AdbResult(before, put, after);
        String message = trigger + " " + result.compact();
        Log.w(TAG, message);
        save(context, message);
        return result;
    }

    public static String runDiagnostics(Context context, String trigger) {
        boolean permission = hasPermission(context);
        int before = readAdbEnabled(context);
        AdbResult result = permission
                ? enable(context, trigger)
                : new AdbResult(before, false, before);

        boolean testWrite = false;
        int testRead = -1;
        boolean testDelete = false;
        if (permission) {
            ContentResolver resolver = context.getContentResolver();
            testWrite = Settings.Global.putInt(resolver, KEY_TEST, 4242);
            testRead = Settings.Global.getInt(resolver, KEY_TEST, -1);
            testDelete = Settings.Global.putString(resolver, KEY_TEST, null);
        }
        boolean testOk = testWrite && testRead == 4242 && testDelete;

        String text = context.getString(
                R.string.status_report,
                BuildConfig.VERSION_NAME,
                context.getString(R.string.build_variant),
                trigger,
                currentUserId(),
                Process.myUid(),
                permission,
                result.before,
                result.writeAccepted,
                result.after,
                testOk);
        Log.w(TAG, text);
        save(context, text);
        return text;
    }

    public static String rescueTick(
            Context context,
            int attempt,
            int remaining,
            String title) {
        if (!hasPermission(context)) {
            return runDiagnostics(context, "RESCUE_PERMISSION_ERROR");
        }

        AdbResult result = enable(context, "RESCUE_TICK_" + attempt);
        ContentResolver resolver = context.getContentResolver();
        boolean tickPut = Settings.Global.putInt(resolver, KEY_TICK, attempt);
        boolean remainingPut = Settings.Global.putInt(resolver, KEY_REMAINING, remaining);
        boolean resultPut = Settings.Global.putString(resolver, KEY_RESULT, result.compact());

        String text = context.getString(
                R.string.rescue_report,
                BuildConfig.VERSION_NAME,
                context.getString(R.string.build_variant),
                title,
                attempt,
                remaining,
                result.before,
                result.writeAccepted,
                result.after,
                tickPut,
                remainingPut,
                resultPut,
                result.compact(),
                KEY_TICK,
                KEY_REMAINING,
                KEY_RESULT);
        Log.w(TAG, text);
        save(context, text);
        return text;
    }

    static void record(Context context, String message) {
        Log.w(TAG, message);
        save(context, message);
    }

    private static int currentUserId() {
        return Process.myUid() / 100000;
    }

    private static int readAdbEnabled(Context context) {
        return Settings.Global.getInt(
                context.getContentResolver(), ADB_ENABLED, UNKNOWN);
    }

    private static void save(Context context, String text) {
        Context storage = context.createDeviceProtectedStorageContext();
        SharedPreferences preferences = storage.getSharedPreferences("diagnostics", 0);
        String entry = String.format(
                Locale.US,
                "%d user=%d %s\n---\n",
                System.currentTimeMillis(),
                currentUserId(),
                text);
        String history = preferences.getString("history", "") + entry;
        if (history.length() > HISTORY_LIMIT) {
            history = history.substring(history.length() - HISTORY_LIMIT);
        }
        preferences.edit().putString("history", history).apply();
    }
}
