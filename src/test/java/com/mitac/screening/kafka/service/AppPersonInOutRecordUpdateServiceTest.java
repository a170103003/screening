package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppPersonInOutRecordUpdateServiceTest {

    private AppPersonInOutRecordUpdateService service;

    @BeforeEach
    void setUp() {
        service = new AppPersonInOutRecordUpdateService();
    }

    @Test
    void should_skip_without_jdbc_url_and_not_throw() {
        PassengerVersionedEvent event = new PassengerVersionedEvent();
        event.setRecordReference("RR-1");
        event.setFlightNo("BR289");
        event.setFlightDate("20260526");
        event.setMainDocNo("P123456789");

        assertDoesNotThrow(() -> service.updateAppPersonInOutRecordForTxnIfEligible(event, "TXN-1"));
    }
}
