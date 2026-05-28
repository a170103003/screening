package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.MultiCitizenCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppMultiCitizenPersistenceServiceTest {

    private AppMultiCitizenPersistenceService service;

    @BeforeEach
    void setUp() {
        service = new AppMultiCitizenPersistenceService();
    }

    @Test
    void should_generate_20_char_multi_citizen_id() throws Exception {
        Method method = AppMultiCitizenPersistenceService.class.getDeclaredMethod("generateMultiCitizenId");
        method.setAccessible(true);

        String id = (String) method.invoke(service);

        assertEquals(20, id.length());
        assertTrue(id.startsWith(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))));
    }

    @Test
    void should_skip_without_jdbc_url_even_when_multi_citizens_exist() {
        PassengerVersionedEvent event = new PassengerVersionedEvent();
        event.setRecordReference("RR-1");
        AccurateMatchCompatResponse response = new AccurateMatchCompatResponse(
                "00",
                "OK",
                "TXN-1",
                null,
                List.of(new MultiCitizenCompatResponse("19800101", "王小明", "WANG/XIAO MING", "M", "TWN", "P123456789", "PID-1", "S-1")));

        assertDoesNotThrow(() -> service.insertAppMultiCitizenIfEligible(event, response));
    }
}
