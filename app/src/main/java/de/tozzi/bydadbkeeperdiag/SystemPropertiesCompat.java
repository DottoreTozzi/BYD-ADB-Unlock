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

import android.util.Log;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

final class SystemPropertiesCompat {
    private static final String CLASS_NAME = "android.os.SystemProperties";

    private SystemPropertiesCompat() {
    }

    static String get(String key, String fallback) {
        try {
            Class<?> type = Class.forName(CLASS_NAME);
            Method method = type.getDeclaredMethod(
                    "get", String.class, String.class);
            method.setAccessible(true);
            Object value = method.invoke(null, key, fallback);
            return value == null ? fallback : String.valueOf(value);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(Keeper.TAG, "Unable to read system property " + key, unwrap(error));
            return fallback;
        }
    }

    static boolean set(String key, String value) {
        try {
            Class<?> type = Class.forName(CLASS_NAME);
            Method method = type.getDeclaredMethod(
                    "set", String.class, String.class);
            method.setAccessible(true);
            method.invoke(null, key, value);
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(Keeper.TAG, "Unable to write system property " + key, unwrap(error));
            return false;
        }
    }

    private static Throwable unwrap(Throwable error) {
        if (error instanceof InvocationTargetException
                && error.getCause() != null) {
            return error.getCause();
        }
        return error;
    }
}
