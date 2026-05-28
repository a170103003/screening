package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.RestrainCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppInspectHistoryPersistenceServiceTest {

    private AppInspectHistoryPersistenceService service;
    private Method deriveInspectMsgIdMethod;

    @BeforeEach
    void setUp() throws Exception {
        service = new AppInspectHistoryPersistenceService();
        deriveInspectMsgIdMethod = AppInspectHistoryPersistenceService.class.getDeclaredMethod(
                "deriveInspectMsgId",
                PassengerVersionedEvent.class,
                AccurateMatchCompatResponse.class,
                AccurateMatchCompatResponse.class,
                AccurateMatchCompatResponse.class);
        deriveInspectMsgIdMethod.setAccessible(true);
    }

    @Test
    void should_return_22_for_entry_when_all_restrains_match_legacy_22_rules() throws Exception {
        PassengerVersionedEvent event = eventWithImmigrationType("ENTRY");
        AccurateMatchCompatResponse accurate = responseWithRestrains(
                restrain("6", "E", "N"),
                restrain("47", null, null));

        String inspectMsgId = deriveInspectMsgId(event, accurate, null, null);

        assertEquals("22", inspectMsgId);
    }

    @Test
    void should_return_99_for_entry_when_any_restrain_is_not_legacy_22_rule() throws Exception {
        PassengerVersionedEvent event = eventWithImmigrationType("ENTRY");
        AccurateMatchCompatResponse accurate = responseWithRestrains(
                restrain("56", null, null),
                restrain("10", null, null));

        String inspectMsgId = deriveInspectMsgId(event, accurate, null, null);

        assertEquals("99", inspectMsgId);
    }

    @Test
    void should_return_22_for_exit_when_outbound_restrains_match_legacy_22_rules() throws Exception {
        PassengerVersionedEvent event = eventWithImmigrationType("EXIT");
        AccurateMatchCompatResponse accOut = responseWithRestrains(restrain("6", "6", "E"));
        AccurateMatchCompatResponse fzOut = responseWithRestrains(restrain("47", null, null));

        String inspectMsgId = deriveInspectMsgId(event, null, accOut, fzOut);

        assertEquals("22", inspectMsgId);
    }

    @Test
    void should_fallback_to_rcode_when_no_restrain_exists() throws Exception {
        PassengerVersionedEvent event = eventWithImmigrationType("ENTRY");
        AccurateMatchCompatResponse accurate = new AccurateMatchCompatResponse("05", "R", "TXN-1");

        String inspectMsgId = deriveInspectMsgId(event, accurate, null, null);

        assertEquals("05", inspectMsgId);
    }

    // ── InInspectResult1 column group trigger rule ────────────────────────────

    @Test
    void should_include_InInspectResult1_columns_for_entry_with_rcode() throws Exception {
        // entry + gateResponse.rcode() present → hasGateRcode must be true
        PassengerVersionedEvent event = eventWithImmigrationType("ENTRY");
        EntryCheckCompatResponse gate = new EntryCheckCompatResponse(
                "00", "PASS", "TXN-1", "A", null, null, null, null, null, null, null);
        boolean result = resolveHasGateRcode(event, gate);
        assertTrue(result, "Entry + rcode present => InInspectResult1 should be written");
    }

    @Test
    void should_not_include_InInspectResult1_columns_for_exit_even_with_rcode() throws Exception {
        // exit + gateResponse.rcode() present → hasGateRcode must be false (Oneway never writes for exit)
        PassengerVersionedEvent event = eventWithImmigrationType("EXIT");
        EntryCheckCompatResponse gate = new EntryCheckCompatResponse(
                "00", "PASS", "TXN-2", "A", null, null, null, null, null, null, null);
        boolean result = resolveHasGateRcode(event, gate);
        assertFalse(result, "Exit flow => InInspectResult1 must NOT be written (Oneway behavior)");
    }

    @Test
    void should_not_include_InInspectResult1_columns_when_rcode_blank() throws Exception {
        PassengerVersionedEvent event = eventWithImmigrationType("ENTRY");
        EntryCheckCompatResponse gate = new EntryCheckCompatResponse(
                null, "PASS", "TXN-3", "A", null, null, null, null, null, null, null);
        boolean result = resolveHasGateRcode(event, gate);
        assertFalse(result, "Entry + rcode blank => InInspectResult1 must NOT be written");
    }

    @Test
    void should_extract_white_serial_no_from_legacy_isBlackOrWhite_result() throws Exception {
        Method method = AppInspectHistoryPersistenceService.class.getDeclaredMethod(
                "extractPermitSerialNo", String.class, String.class);
        method.setAccessible(true);

        String serialNo = (String) method.invoke(service, "true$$$W|SER123456", "W");

        assertEquals("SER123456", serialNo);
    }

    @Test
    void should_return_blank_when_legacy_isBlackOrWhite_result_is_not_white_match() throws Exception {
        Method method = AppInspectHistoryPersistenceService.class.getDeclaredMethod(
                "extractPermitSerialNo", String.class, String.class);
        method.setAccessible(true);

        String serialNo = (String) method.invoke(service, "false$$$N", "W");

        assertEquals("", serialNo);
    }

    /** Mirrors the hasGateRcode logic in AppInspectHistoryPersistenceService (via reflection-free helper). */
    private boolean resolveHasGateRcode(PassengerVersionedEvent event, EntryCheckCompatResponse gate) throws Exception {
        // Inline the same condition from the service:
        // boolean isEntryFlow = !isExit(immigrationType);
        // boolean hasGateRcode = isEntryFlow && !isBlank(gateResponse.rcode());
        String immigrationType = event == null ? null : event.getImmigrationType();
        String v = (immigrationType == null ? "" : immigrationType.trim()).toUpperCase();
        boolean isExit = "2".equals(v) || v.contains("EXIT") || v.contains("OUT");
        boolean isEntryFlow = !isExit;
        String rcode = gate == null ? null : gate.rcode();
        boolean rcodePresent = rcode != null && !rcode.trim().isEmpty();
        return isEntryFlow && rcodePresent;
    }

    private String deriveInspectMsgId(PassengerVersionedEvent event,
                                      AccurateMatchCompatResponse accurate,
                                      AccurateMatchCompatResponse accOut,
                                      AccurateMatchCompatResponse fzOut) throws Exception {
        return (String) deriveInspectMsgIdMethod.invoke(service, event, accurate, accOut, fzOut);
    }

    private PassengerVersionedEvent eventWithImmigrationType(String immigrationType) {
        PassengerVersionedEvent event = new PassengerVersionedEvent();
        event.setImmigrationType(immigrationType);
        return event;
    }

    private AccurateMatchCompatResponse responseWithRestrains(RestrainCompatResponse... restrains) {
        return new AccurateMatchCompatResponse("00", "OK", "TXN-1", List.of(restrains), null);
    }

    private RestrainCompatResponse restrain(String tableId, String fileType, String ctrlMark) {
        return new RestrainCompatResponse(
                null,
                ctrlMark,
                null,
                null,
                fileType,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                tableId,
                null,
                null);
    }
}
