package com.sx.interviewmemory.util;

public final class ReviewScheduleUtil {
    private static final int[] INTERVALS = new int[]{1, 3, 7, 15, 30};

    private ReviewScheduleUtil() {
    }

    public static int intervalFor(int reviewCount) {
        int index = Math.max(0, Math.min(reviewCount - 1, INTERVALS.length - 1));
        return INTERVALS[index];
    }
}
