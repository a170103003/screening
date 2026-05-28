package com.mitac.screening.kafka.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import com.mitac.screening.kafka.service.KafkaTestResultStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST endpoints backing the Kafka test console at /kafka-test.html.
 * <p>
 * POST /api/kafka-test/send       – publish a PassengerVersionedEvent to the inbound topic.
 * GET  /api/kafka-test/result/{id} – poll for the ScreeningCompletedEvent + captured SQL.
 */
@RestController
@RequestMapping("/api/kafka-test")
public class KafkaTestController {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    @Qualifier("stringKafkaTemplate")
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaTestResultStore resultStore;

    @Value("${kafka.topic.passenger-versioned-event:apnr.passenger.versioned.iapi}")
    private String passengerTopic;

    /**
     * Parse the JSON body as PassengerVersionedEvent and send it to the inbound Kafka topic.
     *
     * @param body Raw JSON string (from textarea in the test page).
     * @return The recordReference used as lookup key, or an error description.
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> send(@RequestBody String body) {
        try {
            PassengerVersionedEvent event = objectMapper.readValue(body, PassengerVersionedEvent.class);

            if (event.getRecordReference() == null || event.getRecordReference().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "recordReference is required to track the result"));
            }

            String messageKey = safe(event.getFlightNo()) + "_"
                    + safe(event.getFlightDate()) + "_"
                    + safe(event.getMainDocNo());

            kafkaTemplate.send(passengerTopic, messageKey, objectMapper.writeValueAsString(event));

            return ResponseEntity.ok(Map.of(
                    "recordReference", event.getRecordReference(),
                    "topic", passengerTopic,
                    "messageKey", messageKey
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to parse or send: " + e.getMessage()));
        }
    }

    /**
     * Poll for the screening result of a previously sent event.
     *
     * @param recordReference Key used when the event was sent.
     * @return JSON with "event" (ScreeningCompletedEvent) and "sqls" (INSERT SQL list),
     *         or HTTP 202 when the result is not yet available.
     */
    @GetMapping("/result/{recordReference}")
    public ResponseEntity<Map<String, Object>> result(@PathVariable String recordReference) {
        KafkaTestResultStore.Entry entry = resultStore.get(recordReference);
        if (entry == null) {
            return ResponseEntity.accepted()
                    .body(Map.of("status", "PENDING"));
        }
        return ResponseEntity.ok(Map.of(
                "status", "DONE",
                "event", entry.event(),
                "sqls", entry.sqls()
        ));
    }

    private String safe(String v) {
        return v == null ? "" : v.trim();
    }
}
