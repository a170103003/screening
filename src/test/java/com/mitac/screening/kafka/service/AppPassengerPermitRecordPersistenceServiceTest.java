package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppPassengerPermitRecordPersistenceServiceTest {

    private AppPassengerPermitRecordPersistenceService service;

    @BeforeEach
    void setUp() {
        service = new AppPassengerPermitRecordPersistenceService();
    }

    @Test
    void should_skip_without_jdbc_url_and_not_throw() {
        PassengerVersionedEvent event = new PassengerVersionedEvent();
        event.setRecordReference("RR-1");
        event.setFlightNo("BR289");
        event.setFlightDate("20260526");

        assertDoesNotThrow(() -> service.insertAppPassengerPermitRecordIfEligible(event, "W", "1", "SER123"));
    }
}
