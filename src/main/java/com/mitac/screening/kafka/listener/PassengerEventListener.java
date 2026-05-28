package com.mitac.screening.kafka.listener;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import com.mitac.screening.kafka.event.ScreeningCompletedEvent;
import com.mitac.screening.kafka.service.KafkaTestResultStore;
import com.mitac.screening.kafka.service.ScreeningOrchestrator;
import com.mitac.screening.kafka.service.SqlAuditService;
import com.mitac.screening.kafka.producer.ScreeningEventProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Kafka Consumer Listener for Passenger Versioned Events
 * Listens to apnr.passenger.versioned.iapi topic and triggers screening orchestration.
 */
@Service
public class PassengerEventListener {
    private static final Logger logger = LoggerFactory.getLogger(PassengerEventListener.class);

    @Autowired
    private ScreeningOrchestrator screeningOrchestrator;

    @Autowired
    private ScreeningEventProducer screeningEventProducer;

    @Autowired
    private SqlAuditService sqlAuditService;

    @Autowired
    private KafkaTestResultStore kafkaTestResultStore;

    /**
     * Batch listener for PassengerVersionedEvent
     * Processes multiple messages in a batch to improve throughput
     */
    @KafkaListener(
        topics = "${kafka.topic.passenger-versioned-event}",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "batchFactory"
    )
    public void listenBatch(List<PassengerVersionedEvent> events) {
        logger.info("Received batch of {} passenger events", events.size());
        
        for (PassengerVersionedEvent event : events) {
            processSingleEvent(event);
        }
    }

    private void processSingleEvent(PassengerVersionedEvent event) {
        if (event == null) {
            logger.warn("Received null passenger event");
            return;
        }

        try {
            logger.info("Processing iapi passenger event: flightNo={}, flightDate={}, mainDocNo={}, immigrationType={}",
                    event.getFlightNo(), event.getFlightDate(), event.getMainDocNo(), event.getImmigrationType());

            // Validate event
            validateEvent(event);

            // Start SQL capture for test console
            sqlAuditService.startCapture();

            // Orchestrate screening
            ScreeningCompletedEvent screeningResult = screeningOrchestrator.orchestrateScreening(event);

            // Drain captured SQL before publishing (so result store has them before the test page polls)
            List<String> capturedSqls = sqlAuditService.drainCapture();

            // Store result for test console polling (keyed by recordReference)
            if (event.getRecordReference() != null && !event.getRecordReference().isBlank()) {
                kafkaTestResultStore.put(event.getRecordReference(), screeningResult, capturedSqls);
            }

            // Publish result back to Kafka
            screeningEventProducer.publishScreeningResult(screeningResult);

            logger.info("Screening result published: flightNo={}, mainDocNo={}, status={}, txn={}",
                    event.getFlightNo(), event.getMainDocNo(), screeningResult.getStatus(), screeningResult.getTxn());

        } catch (IllegalArgumentException e) {
            logger.warn("Invalid passenger event: {}", e.getMessage());
            // Could publish to DLQ here if configured
        } catch (Exception e) {
            logger.error("Error processing passenger event: flightNo={}, mainDocNo={}",
                    event.getFlightNo(), event.getMainDocNo(), e);
            // Could publish to DLQ here if configured
        }
    }

    /**
     * Validate passenger event data
     */
    private void validateEvent(PassengerVersionedEvent event) {
        if (isBlank(event.getFlightNo())) {
            throw new IllegalArgumentException("flightNo is required");
        }
        if (isBlank(event.getFlightDate())) {
            throw new IllegalArgumentException("flightDate is required");
        }
        if (isBlank(event.getMainDocNo())) {
            throw new IllegalArgumentException("mainDocNo is required");
        }
        if (isBlank(event.getNationality())) {
            throw new IllegalArgumentException("nationality is required");
        }
        if (isBlank(event.getPassengerEnName())) {
            throw new IllegalArgumentException("passengerEnName is required");
        }
        if (isBlank(event.getDateOfBirth())) {
            throw new IllegalArgumentException("dateOfBirth is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
