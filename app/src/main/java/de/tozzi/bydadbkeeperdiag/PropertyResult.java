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

final class PropertyResult {
    final String before;
    final boolean writeAttempted;
    final boolean writeCallAccepted;
    final String after;

    PropertyResult(
            String before,
            boolean writeAttempted,
            boolean writeCallAccepted,
            String after) {
        this.before = before;
        this.writeAttempted = writeAttempted;
        this.writeCallAccepted = writeCallAccepted;
        this.after = after;
    }

    String compact() {
        return "before=" + before
                + " attempted=" + writeAttempted
                + " callAccepted=" + (writeAttempted
                        ? Boolean.toString(writeCallAccepted)
                        : "n/a")
                + " after=" + after;
    }
}
