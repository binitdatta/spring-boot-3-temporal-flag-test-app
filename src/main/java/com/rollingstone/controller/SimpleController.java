package com.rollingstone.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@RestController
@RequestMapping("/flags/simple")
public class SimpleController {

    private final Environment env;
    private final Clock clock;

    // Single, unambiguous constructor. Uses system UTC clock if none is defined.
    public SimpleController(Environment env, ObjectProvider<Clock> clockProvider) {
        this.env = env;
        this.clock = clockProvider.getIfAvailable(Clock::systemUTC);
    }

    // ---------- JSON (detailed) ----------
    @GetMapping("/value")
    public EvalResponse value(@RequestParam String key) {
        String raw = env.getProperty(key);
        return evaluate(key, raw, Instant.now(clock));
    }

    @GetMapping("/valueAt")
    public EvalResponse valueAt(@RequestParam String key, @RequestParam String at) {
        String raw = env.getProperty(key);
        return evaluate(key, raw, Instant.parse(at));
    }

    @GetMapping("/brute-force")
    public EvalResponse bruteForce() {
        return value("bruteForce.protection.enabled");
    }

    // ---------- Boolean-only ----------
    @GetMapping(value = "/bool", produces = MediaType.APPLICATION_JSON_VALUE)
    public Boolean bool(@RequestParam String key,
                        @RequestParam(name = "default", required = false) Boolean defaultVal) {
        EvalResponse d = value(key);
        return resolveOrDefault(d, key, defaultVal);
    }

    @GetMapping(value = "/boolAt", produces = MediaType.APPLICATION_JSON_VALUE)
    public Boolean boolAt(@RequestParam String key,
                          @RequestParam String at,
                          @RequestParam(name = "default", required = false) Boolean defaultVal) {
        EvalResponse d = valueAt(key, at);
        return resolveOrDefault(d, key, defaultVal);
    }

    // ---------- Combined (boolean + details) ----------
    @GetMapping("/resolve")
    public ResolveResponse resolve(@RequestParam String key) {
        EvalResponse d = value(key);
        return new ResolveResponse(d.value(), d);
    }

    @GetMapping("/resolveAt")
    public ResolveResponse resolveAt(@RequestParam String key, @RequestParam String at) {
        EvalResponse d = valueAt(key, at);
        return new ResolveResponse(d.value(), d);
    }

    // ---------- Helpers ----------
    private Boolean resolveOrDefault(EvalResponse d, String key, Boolean defaultVal) {
        if (d.value() != null) return d.value();
        return Optional.ofNullable(defaultVal)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found: " + key));
    }

    private EvalResponse evaluate(String key, String raw, Instant at) {
        if (raw == null) {
            return new EvalResponse(key, null, null, at.toString(), null, null, null, "missing");
        }
        String s = raw.trim();
        Boolean result;
        String cutoffStr = null, before = null, after = null, state;

        if (s.startsWith("_TS:")) {
            String[] parts = s.substring(4).split("//", 3); // _TS:<ISO>//<before>//<after>
            if (parts.length != 3) throw new IllegalArgumentException("Invalid _TS: " + s);

            Instant cutoff = Instant.parse(parts[0].trim());
            cutoffStr = cutoff.toString();
            before = parts[1].trim();
            after  = parts[2].trim();

            boolean pickAfter = !at.isBefore(cutoff); // flips at cutoff instant
            result = Boolean.parseBoolean(pickAfter ? after : before);
            state = at.isBefore(cutoff) ? "before" : "at-or-after";
        } else {
            result = Boolean.parseBoolean(s);
            state = "static";
        }

        return new EvalResponse(key, raw, result, at.toString(), cutoffStr, before, after, state);
    }

    // ---------- Types ----------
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

    record ResolveResponse(Boolean value, EvalResponse details) {}
}
