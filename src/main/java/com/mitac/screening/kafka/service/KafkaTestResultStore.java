package com.mitac.screening.kafka.service;

import com.mitac.screening.kafka.event.ScreeningCompletedEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store that holds screening results keyed by recordReference.
 * Results expire after TTL_SECONDS to avoid unbounded memory growth.
 */
@Service
public class KafkaTestResultStore {

    private static final long TTL_SECONDS = 300; // 5 minutes

    private final ConcurrentHashMap<String, Entry> store = new ConcurrentHashMap<>();

    /** Store a completed screening result together with captured SQL statements. */
    public void put(String recordReference, ScreeningCompletedEvent event, List<String> sqls) {
        evictExpired();
        store.put(recordReference, new Entry(event, sqls, Instant.now()));
    }

    /** Retrieve the entry for a given recordReference. Returns null if not found or expired. */
    public Entry get(String recordReference) {
        Entry entry = store.get(recordReference);
        if (entry == null) {
            return null;
        }
        if (isExpired(entry)) {
            store.remove(recordReference);
            return null;
        }
        return entry;
    }

    private void evictExpired() {
        store.entrySet().removeIf(e -> isExpired(e.getValue()));
    }

    private boolean isExpired(Entry entry) {
        return Instant.now().minusSeconds(TTL_SECONDS).isAfter(entry.storedAt());
    }

    public record Entry(ScreeningCompletedEvent event, List<String> sqls, Instant storedAt) {}
}
