package com.rollingstone.controller;


import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.Instant;

@RestController
@RequestMapping("/flags")
public class FlagTestController {

    private final Environment env;
    private final Clock clock;

    // Uses app-provided Clock if present; otherwise falls back to UTC system clock
    public FlagTestController(Environment env, ObjectProvider<Clock> clockProvider) {
        this.env = env;
        this.clock = clockProvider.getIfAvailable(Clock::systemUTC);
    }

    record EvalResponse(
            String key,
            String raw,
            Boolean value,
            String nowUtc,
            String cutoffUtc,
            String beforeValue,
            String afterValue,
            String state // "before", "at-or-after", "static", or "missing"
    ) {}

    /** Evaluate a flag right now (uses injected Clock) */
    @GetMapping("/value")
    public EvalResponse value(@RequestParam String key) {
        String raw = env.getProperty(key);
        Instant now = Instant.now(clock);
        return evaluate(key, raw, now);
    }

    /** Evaluate a flag as if "now" were the provided Instant (ISO-8601, UTC) */
    @GetMapping("/valueAt")
    public EvalResponse valueAt(@RequestParam String key, @RequestParam String at) {
        String raw = env.getProperty(key);
        Instant when = Instant.parse(at); // e.g., 2025-09-30T00:00:00Z
        return evaluate(key, raw, when);
    }

    /** Convenience endpoint for your example key */
    @GetMapping("/brute-force")
    public EvalResponse bruteForce() {
        return value("bruteForce.protection.enabled");
    }

    // --- helpers ---

    private EvalResponse evaluate(String key, String raw, Instant at) {
        if (raw == null) {
            return new EvalResponse(key, null, null, at.toString(), null, null, null, "missing");
        }
        String s = raw.trim();
        Boolean result;
        String cutoffStr = null, before = null, after = null, state;

        if (s.startsWith("_TS:")) {
            // Format: _TS:<ISO-8601>//<before>//<after>
            String[] parts = s.substring(4).split("//", 3);
            if (parts.length != 3) throw new IllegalArgumentException("Invalid _TS: " + s);

            Instant cutoff = Instant.parse(parts[0].trim());
            cutoffStr = cutoff.toString();
            before = parts[1].trim();
            after  = parts[2].trim();

            boolean pickAfter = !at.isBefore(cutoff); // flips at the cutoff instant
            result = Boolean.parseBoolean(pickAfter ? after : before);
            state = at.isBefore(cutoff) ? "before" : "at-or-after";
        } else {
            // plain boolean string like "true" / "false"
            result = Boolean.parseBoolean(s);
            state = "static";
        }

        return new EvalResponse(key, raw, result, at.toString(), cutoffStr, before, after, state);
    }
}

