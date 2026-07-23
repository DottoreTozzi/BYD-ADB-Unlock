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

final class AdbResult {
    final int before;
    final boolean writeAttempted;
    final boolean writeAccepted;
    final int after;

    AdbResult(int before, boolean writeAttempted, boolean writeAccepted, int after) {
        this.before = before;
        this.writeAttempted = writeAttempted;
        this.writeAccepted = writeAccepted;
        this.after = after;
    }

    String compact() {
        return "before=" + before
                + " attempted=" + writeAttempted
                + " accepted=" + (writeAttempted
                        ? Boolean.toString(writeAccepted)
                        : "n/a")
                + " after=" + after;
    }
}
