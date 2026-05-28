package com.mitac.screening.kafka.producer;

import com.mitac.screening.kafka.event.ScreeningCompletedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Kafka Producer for Screening Completed Events
 * Publishes screening results back to Kafka for downstream consumers.
 */
@Service
public class ScreeningEventProducer {
    private static final Logger logger = LoggerFactory.getLogger(ScreeningEventProducer.class);
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_DATE_TIME;

    @Autowired
    private KafkaTemplate<String, ScreeningCompletedEvent> kafkaTemplate;

    @Value("${kafka.topic.screening-completed-event}")
    private String screeningCompletedTopic;

    /**
     * Publish screening completed result to Kafka
     */
    public void publishScreeningResult(ScreeningCompletedEvent event) {
        if (event == null) {
            logger.warn("Cannot publish null screening result");
            return;
        }

        try {
            String messageKey = generateMessageKey(event);

            kafkaTemplate.send(screeningCompletedTopic, messageKey, event).whenComplete((sendResult, exception) -> {
                if (exception != null) {
                    logger.error("Failed to send screening result for flightNo={}, mainDocNo={}, eventId={}",
                            event.getFlightNo(), event.getMainDocNo(), event.getEventId(), exception);
                } else {
                    logger.info("Successfully sent screening result for eventId={}, topic={}, partition={}, offset={}, flightNo={}, mainDocNo={}",
                            event.getEventId(),
                            sendResult.getRecordMetadata().topic(),
                            sendResult.getRecordMetadata().partition(),
                            sendResult.getRecordMetadata().offset(),
                            event.getFlightNo(),
                            event.getMainDocNo());
                }
            });

        } catch (Exception e) {
            logger.error("Error publishing screening result for event: {}", 
                    event.getEventId(), e);
            throw new RuntimeException("Failed to publish screening result", e);
        }
    }

    /**
     * Generate Kafka message key from screening result
     * Keep one passenger flow in-order by flight/date/doc.
     */
    private String generateMessageKey(ScreeningCompletedEvent event) {
        return String.format("%s_%s_%s",
                safe(event.getFlightNo()),
                safe(event.getFlightDate()),
                safe(event.getMainDocNo()));
    }

    /**
     * Publish screening result asynchronously with callback
     */
    public void publishScreeningResultAsync(ScreeningCompletedEvent event, 
                                           PublishCallback callback) {
        if (event == null) {
            logger.warn("Cannot publish null screening result");
            if (callback != null) {
                callback.onFailure(null, new IllegalArgumentException("Event cannot be null"));
            }
            return;
        }

        try {
            String messageKey = generateMessageKey(event);

            kafkaTemplate.send(screeningCompletedTopic, messageKey, event).whenComplete((sendResult, exception) -> {
                if (exception != null) {
                    logger.error("Failed to send screening result for event: {}", 
                            event.getEventId(), exception);
                    if (callback != null) {
                        callback.onFailure(event, exception);
                    }
                } else {
                    logger.info("Successfully sent screening result for event: {}", 
                            event.getEventId());
                    if (callback != null) {
                        callback.onSuccess(event, sendResult.getRecordMetadata());
                    }
                }
            });

        } catch (Exception e) {
            logger.error("Error publishing screening result for event: {}", 
                    event.getEventId(), e);
            if (callback != null) {
                callback.onFailure(event, e);
            }
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * Callback interface for async publish operations
     */
    public interface PublishCallback {
        void onSuccess(ScreeningCompletedEvent event, org.apache.kafka.clients.producer.RecordMetadata metadata);
        void onFailure(ScreeningCompletedEvent event, Throwable exception);
    }
}
