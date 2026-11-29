package com.lisheng.wudao.util;

import java.util.Locale;

public final class WudaoNumbers {
    public static double finite(double value, double fallback) {
        return Double.isFinite(value) ? value : fallback;
    }

    public static String format(double value) {
        double abs = Math.abs(value);
        if (abs >= 10000.0D) {
            return String.format(Locale.ROOT, "%.1f万", value / 10000.0D);
        }
        if (Math.abs(value - Math.rint(value)) < 1.0E-4D) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private WudaoNumbers() {
    }
}