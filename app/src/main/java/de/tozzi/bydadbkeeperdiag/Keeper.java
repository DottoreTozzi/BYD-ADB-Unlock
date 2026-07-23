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
    static final String BYD_WIRELESS_ENABLED = "persist.sys.adb.wiress.enable";
    static final String BYD_WIRELESS_CONNECTION = "sys.connect.adb.wiress";
    static final String KEY_TEST = "de_tozzi_bydadbkeeperdiag_test";
    static final String KEY_TICK = "de_tozzi_bydadbkeeperdiag_tick";
    static final String KEY_REMAINING = "de_tozzi_bydadbkeeperdiag_remaining";
    static final String KEY_RESULT = "de_tozzi_bydadbkeeperdiag_last_result";

    private static final String WRITE_SECURE_SETTINGS =
            "android.permission.WRITE_SECURE_SETTINGS";
    private static final String UNKNOWN_PROPERTY = "<unavailable>";
    private static final int UNKNOWN_SETTING = -99;
    private static final int HISTORY_LIMIT = 32_768;

    private Keeper() {
    }

    public static boolean hasPermission(Context context) {
        return context.checkSelfPermission(WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static AdbModesResult enableBoth(Context context, String trigger) {
        AdbResult standardAdb = enableStandardAdb(context);
        PropertyResult wirelessEnabled = ensureProperty(
                BYD_WIRELESS_ENABLED,
                "true",
                Keeper::isTruthy);
        PropertyResult wirelessConnection = ensureProperty(
                BYD_WIRELESS_CONNECTION,
                "1",
                "1"::equals);

        AdbModesResult result = new AdbModesResult(
                standardAdb,
                wirelessEnabled,
                wirelessConnection);
        record(context, trigger + " " + result.compact());
        return result;
    }

    static AdbModesResult inspect(Context context, String trigger) {
        int adb = readAdbEnabled(context);
        AdbModesResult result = new AdbModesResult(
                new AdbResult(adb, false, false, adb),
                unchangedProperty(BYD_WIRELESS_ENABLED),
                unchangedProperty(BYD_WIRELESS_CONNECTION));
        record(context, trigger + " " + result.compact());
        return result;
    }

    public static String runDiagnostics(
            Context context,
            String trigger,
            boolean enable) {
        boolean permission = hasPermission(context);
        AdbModesResult result = enable
                ? enableBoth(context, trigger)
                : inspect(context, trigger);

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
                result.standardAdb.before,
                yesNo(context, result.standardAdb.writeAttempted),
                writeCallState(
                        context,
                        result.standardAdb.writeAttempted,
                        result.standardAdb.writeAccepted),
                result.standardAdb.after,
                result.bydWirelessEnabled.before,
                yesNo(context, result.bydWirelessEnabled.writeAttempted),
                writeCallState(
                        context,
                        result.bydWirelessEnabled.writeAttempted,
                        result.bydWirelessEnabled.writeCallAccepted),
                result.bydWirelessEnabled.after,
                result.bydWirelessConnection.before,
                yesNo(context, result.bydWirelessConnection.writeAttempted),
                writeCallState(
                        context,
                        result.bydWirelessConnection.writeAttempted,
                        result.bydWirelessConnection.writeCallAccepted),
                result.bydWirelessConnection.after,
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
        AdbModesResult result = enableBoth(
                context,
                "RESCUE_TICK_" + attempt);
        ContentResolver resolver = context.getContentResolver();
        boolean permission = hasPermission(context);
        boolean tickPut = permission
                && Settings.Global.putInt(resolver, KEY_TICK, attempt);
        boolean remainingPut = permission
                && Settings.Global.putInt(resolver, KEY_REMAINING, remaining);
        boolean resultPut = permission
                && Settings.Global.putString(resolver, KEY_RESULT, result.compact());

        String text = context.getString(
                R.string.rescue_report,
                BuildConfig.VERSION_NAME,
                context.getString(R.string.build_variant),
                title,
                attempt,
                remaining,
                result.standardAdb.before,
                yesNo(context, result.standardAdb.writeAttempted),
                writeCallState(
                        context,
                        result.standardAdb.writeAttempted,
                        result.standardAdb.writeAccepted),
                result.standardAdb.after,
                result.bydWirelessEnabled.before,
                yesNo(context, result.bydWirelessEnabled.writeAttempted),
                writeCallState(
                        context,
                        result.bydWirelessEnabled.writeAttempted,
                        result.bydWirelessEnabled.writeCallAccepted),
                result.bydWirelessEnabled.after,
                result.bydWirelessConnection.before,
                yesNo(context, result.bydWirelessConnection.writeAttempted),
                writeCallState(
                        context,
                        result.bydWirelessConnection.writeAttempted,
                        result.bydWirelessConnection.writeCallAccepted),
                result.bydWirelessConnection.after,
                tickPut,
                remainingPut,
                resultPut);
        Log.w(TAG, text);
        save(context, text);
        return text;
    }

    static void record(Context context, String message) {
        Log.w(TAG, message);
        save(context, message);
    }

    private static String yesNo(Context context, boolean value) {
        return context.getString(value ? R.string.value_yes : R.string.value_no);
    }

    private static String writeCallState(
            Context context,
            boolean attempted,
            boolean accepted) {
        if (!attempted) {
            return context.getString(R.string.write_call_not_executed);
        }
        return context.getString(accepted
                ? R.string.write_call_accepted
                : R.string.write_call_not_accepted);
    }

    private static AdbResult enableStandardAdb(Context context) {
        int before = readAdbEnabled(context);
        if (before == 1) {
            return new AdbResult(before, false, false, before);
        }
        if (!hasPermission(context)) {
            return new AdbResult(before, false, false, before);
        }

        boolean accepted = Settings.Global.putInt(
                context.getContentResolver(), ADB_ENABLED, 1);
        int after = readAdbEnabled(context);
        return new AdbResult(before, true, accepted, after);
    }

    private static PropertyResult unchangedProperty(String key) {
        String value = readProperty(key);
        return new PropertyResult(value, false, false, value);
    }

    private static PropertyResult ensureProperty(
            String key,
            String desiredValue,
            ValueMatcher matcher) {
        String before = readProperty(key);
        if (matcher.matches(before)) {
            return new PropertyResult(before, false, false, before);
        }

        boolean accepted = SystemPropertiesCompat.set(key, desiredValue);
        String after = readProperty(key);
        return new PropertyResult(before, true, accepted, after);
    }

    private static boolean isTruthy(String value) {
        return "1".equals(value)
                || "true".equalsIgnoreCase(value)
                || "y".equalsIgnoreCase(value)
                || "yes".equalsIgnoreCase(value)
                || "on".equalsIgnoreCase(value);
    }

    private static String readProperty(String key) {
        return SystemPropertiesCompat.get(key, UNKNOWN_PROPERTY);
    }

    private static int currentUserId() {
        return Process.myUid() / 100000;
    }

    private static int readAdbEnabled(Context context) {
        return Settings.Global.getInt(
                context.getContentResolver(), ADB_ENABLED, UNKNOWN_SETTING);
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

    private interface ValueMatcher {
        boolean matches(String value);
    }
}
