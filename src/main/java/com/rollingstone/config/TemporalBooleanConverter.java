package com.rollingstone.config;


import org.springframework.boot.context.properties.ConfigurationPropertiesBinding;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
@ConfigurationPropertiesBinding
public class TemporalBooleanConverter implements Converter<String, Boolean> {

    private final Clock clock;

    public TemporalBooleanConverter(Clock clock) { this.clock = clock; }

    @Override
    public Boolean convert(String source) {
        if (source == null) return null;
        String s = source.trim();
        if (!s.startsWith("_TS:")) {
            return Boolean.parseBoolean(s);
        }
        // Format: _TS:<ISO-8601>//<before>//<after>
        String[] parts = s.substring(4).split("//", 3);
        if (parts.length != 3) throw new IllegalArgumentException("Invalid _TS: " + s);

        Instant cutoff = Instant.parse(parts[0].trim());
        String before = parts[1].trim();
        String after  = parts[2].trim();

        boolean pickAfter = !Instant.now(clock).isBefore(cutoff); // flip at cutoff
        return Boolean.parseBoolean(pickAfter ? after : before);
    }
}

