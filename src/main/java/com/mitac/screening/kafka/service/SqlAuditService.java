package com.mitac.screening.kafka.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Captures SQL statements (with bound values) per-thread for the Kafka test console.
 * Each persistence service calls {@link #capture(String, Object...)} just before executeUpdate().
 * The test controller calls {@link #startCapture()} before orchestration and
 * {@link #drainCapture()} after to retrieve the collected statements.
 */
@Service
public class SqlAuditService {

    private static final ThreadLocal<List<String>> CAPTURE = new ThreadLocal<>();

    /** Enable SQL capture for the current thread. */
    public void startCapture() {
        CAPTURE.set(new ArrayList<>());
    }

    /** Disable capture and return (and clear) all collected SQL strings. */
    public List<String> drainCapture() {
        List<String> collected = CAPTURE.get();
        CAPTURE.remove();
        return collected == null ? Collections.emptyList() : Collections.unmodifiableList(collected);
    }

    /** Returns true when capture is active on the current thread. */
    public boolean isCapturing() {
        return CAPTURE.get() != null;
    }

    /**
     * Record a SQL statement with bound parameter values substituted inline.
     * The {@code params} array replaces '?' placeholders in order.
     * Call this just before {@code PreparedStatement.executeUpdate()}.
     */
    public void capture(String sql, Object... params) {
        List<String> list = CAPTURE.get();
        if (list == null || sql == null) {
            return;
        }
        list.add(formatSql(sql, params));
    }

    // ───────────────────────────────────────────────
    // Helpers
    // ───────────────────────────────────────────────

    private String formatSql(String sql, Object[] params) {
        if (params == null || params.length == 0) {
            return sql.trim();
        }
        StringBuilder sb = new StringBuilder();
        int paramIdx = 0;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (c == '?' && paramIdx < params.length) {
                sb.append(formatValue(params[paramIdx++]));
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private String formatValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        // Escape single quotes for display
        return "'" + value.toString().replace("'", "''") + "'";
    }
}
