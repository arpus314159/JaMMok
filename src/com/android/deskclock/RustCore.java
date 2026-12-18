package com.android.deskclock;

public final class RustCore {
    public static final boolean IS_LOADED;

    static {
        boolean loaded = false;
        try {
            System.loadLibrary("rust_core");
            loaded = true;
        } catch (Throwable ignored) {
        }
        IS_LOADED = loaded;
    }

    private RustCore() {}

    public static native long stopwatchTotalTime(long accumulated, long lastStart, long now);
    public static native long stopwatchDelta(long lastTime, long currentTime);
    public static native int weekdaysDistanceNext(int bits, int calendarDay);
    public static native int weekdaysDistancePrev(int bits, int calendarDay);
    public static native int weekdaysCount(int bits);

    public static long safeStopwatchTotalTime(long accumulated, long lastStart, long now) {
        if (!IS_LOADED) {
            return accumulated + Math.max(0, now - lastStart);
        }
        try {
            return stopwatchTotalTime(accumulated, lastStart, now);
        } catch (Throwable ignored) {
            return accumulated + Math.max(0, now - lastStart);
        }
    }

    public static long safeStopwatchDelta(long lastTime, long currentTime) {
        if (!IS_LOADED) {
            return currentTime - lastTime;
        }
        try {
            return stopwatchDelta(lastTime, currentTime);
        } catch (Throwable ignored) {
            return currentTime - lastTime;
        }
    }

    public static int safeWeekdaysDistanceNext(int bits, int calendarDay) {
        if (!IS_LOADED) {
            return fallbackNext(bits, calendarDay);
        }
        try {
            return weekdaysDistanceNext(bits, calendarDay);
        } catch (Throwable ignored) {
            return fallbackNext(bits, calendarDay);
        }
    }

    public static int safeWeekdaysDistancePrev(int bits, int calendarDay) {
        if (!IS_LOADED) {
            return fallbackPrev(bits, calendarDay);
        }
        try {
            return weekdaysDistancePrev(bits, calendarDay);
        } catch (Throwable ignored) {
            return fallbackPrev(bits, calendarDay);
        }
    }

    public static int safeWeekdaysCount(int bits) {
        if (!IS_LOADED) {
            return Integer.bitCount(bits & 0x7F);
        }
        try {
            return weekdaysCount(bits);
        } catch (Throwable ignored) {
            return Integer.bitCount(bits & 0x7F);
        }
    }

    private static int dayToBit(int day) {
        switch (day) {
            case 2: return 0x01;
            case 3: return 0x02;
            case 4: return 0x04;
            case 5: return 0x08;
            case 6: return 0x10;
            case 7: return 0x20;
            case 1: return 0x40;
            default: return 0;
        }
    }

    private static int fallbackNext(int bits, int startDay) {
        int masked = bits & 0x7F;
        if (masked == 0) return -1;
        int day = startDay;
        for (int count = 0; count < 7; count++) {
            if ((masked & dayToBit(day)) != 0) return count;
            day = (day >= 7) ? 1 : day + 1;
        }
        return -1;
    }

    private static int fallbackPrev(int bits, int startDay) {
        int masked = bits & 0x7F;
        if (masked == 0) return -1;
        int day = startDay;
        for (int count = 1; count <= 7; count++) {
            day = (day <= 1) ? 7 : day - 1;
            if ((masked & dayToBit(day)) != 0) return count;
        }
        return -1;
    }
}
