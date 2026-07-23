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

final class AdbModesResult {
    final AdbResult standardAdb;
    final PropertyResult bydWirelessEnabled;
    final PropertyResult bydWirelessConnection;

    AdbModesResult(
            AdbResult standardAdb,
            PropertyResult bydWirelessEnabled,
            PropertyResult bydWirelessConnection) {
        this.standardAdb = standardAdb;
        this.bydWirelessEnabled = bydWirelessEnabled;
        this.bydWirelessConnection = bydWirelessConnection;
    }

    String compact() {
        return "adb_enabled{" + standardAdb.compact() + "} "
                + "persist.sys.adb.wiress.enable{" + bydWirelessEnabled.compact() + "} "
                + "sys.connect.adb.wiress{" + bydWirelessConnection.compact() + "}";
    }
}
