/*
 * Copyright © 2026 OSV
 *
 * Licensed under the MIT License;
 */
package com.osv.utils.offheap;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.InputStream;
import java.util.Map;

public record BufferConfig(int capacity, ModeBuffer modeBuffer, int alignment) {
    private static final int LIMIT_CAPACITY = 1 << 24;
    private static final Yaml YAML = new Yaml(new SafeConstructor(new LoaderOptions()));

    public BufferConfig(int capacity, ModeBuffer modeBuffer, int alignment) {
        this.capacity = validateCapacity(capacity);
        this.modeBuffer = modeBuffer;
        this.alignment = alignment;
    }

    private static int validateCapacity(int cap) {
        if (cap <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        int ret = Integer.highestOneBit(cap - 1) << 1;
        return Math.min(ret, LIMIT_CAPACITY);
    }

    public static BufferConfig fromResource(String resource) {
        try (InputStream is = BufferConfig.class.getClassLoader().getResourceAsStream(resource)) {
            if (is == null) {
                throw new IllegalArgumentException("resource not found: " + resource);
            }

            Map<String, Object> map = YAML.load(is);

            @SuppressWarnings("unchecked")
            Map<String, Object> rb = (Map<String, Object>) map.get("buffer");

            if (rb == null) {
                throw new IllegalArgumentException("missing 'buffer' section in config: " + resource);
            }

            int cap = toInt(rb.getOrDefault("capacity", 1024), 4096);
            ModeBuffer mb = ModeBuffer.valueOf((String) rb.get("modeBuffer"));

            int al = toInt(rb.getOrDefault("alignment", 32), 64);

            return new BufferConfig(cap, mb, al);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config from: " + resource, e);
        }
    }

    private static int toInt(Object value, int fallback) {
        if (value instanceof Number n) return n.intValue();
        if (value instanceof String s) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }
}