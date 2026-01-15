package com.rollingstone.service;


import com.rollingstone.config.TemporalExpressions;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class FeatureFlags {
    private final Environment env;
    private final Clock clock;

    public FeatureFlags(Environment env, Clock clock) {
        this.env = env; this.clock = clock;
    }

    public boolean bruteForceEnabled() {
        String raw = env.getProperty("bruteForce.protection.enabled");
        return TemporalExpressions.resolveBoolean(raw, clock);
    }
}
