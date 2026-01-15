package com.rollingstone.config;



import java.time.Clock;
import java.time.Instant;

public final class TemporalExpressions {
    private TemporalExpressions() {}

    public static boolean resolveBoolean(String raw, Clock clock) {
        if (raw == null) return false;
        String s = raw.trim();
        if (!s.startsWith("_TS:")) return Boolean.parseBoolean(s);

        String[] parts = s.substring(4).split("//", 3);
        if (parts.length != 3) throw new IllegalArgumentException("Invalid _TS: " + s);

        Instant cutoff = Instant.parse(parts[0].trim());
        String before = parts[1].trim();
        String after  = parts[2].trim();

        boolean pickAfter = !Instant.now(clock).isBefore(cutoff);
        return Boolean.parseBoolean(pickAfter ? after : before);
    }
}
