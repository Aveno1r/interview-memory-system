package com.sx.interviewmemory.util;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class TimeUtil {
    private TimeUtil() {
    }

    public static LocalDateTime now(Clock clock) {
        return LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC);
    }
}
