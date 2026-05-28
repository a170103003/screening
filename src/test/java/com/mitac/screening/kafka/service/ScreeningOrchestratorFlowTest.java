package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.MultiCitizenCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import com.mitac.screening.kafka.event.ScreeningCompletedEvent;
import com.mitac.screening.precheck.application.port.in.PrecheckCompatUseCase;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScreeningOrchestratorFlowTest {

    @Mock
    private PrecheckCompatUseCase precheckCompatUseCase;

    @Mock
    private ScreeningPersistenceTransactionService screeningPersistenceTransactionService;

    @Mock
    private PermitListStatusService permitListStatusService;

    @InjectMocks
    private ScreeningOrchestrator screeningOrchestrator;

    @BeforeEach
    void setUp() {
        lenient().when(permitListStatusService.resolveListHitStatus(any(), anyBoolean()))
                .thenReturn(PermitListStatusService.ListHitStatus.none());
    }

    @Test
    void should_run_exit_flow_and_publish_two_match_responses() throws Exception {
        PassengerVersionedEvent event = sampleEvent();
        event.setImmigrationType("EXIT");

        EntryCheckCompatResponse exitResponse = new EntryCheckCompatResponse(
                "00", "OK", "TXN-EXIT-1", "A", "王小明", "FR-1",
                "MID-1", "OID-1", "PAX-1", "PER-1", "RID-1");
        AccurateMatchCompatResponse accOut = new AccurateMatchCompatResponse("00", "OK", "TXN-EXIT-1");
        AccurateMatchCompatResponse fzOut = new AccurateMatchCompatResponse("00", "OK", "TXN-EXIT-1");

        when(precheckCompatUseCase.exitCheck(any())).thenReturn(exitResponse);
        when(precheckCompatUseCase.accMatchOut(any())).thenReturn(accOut);
        when(precheckCompatUseCase.fzMatchOut(any())).thenReturn(fzOut);

        ScreeningCompletedEvent result = screeningOrchestrator.orchestrateScreening(event);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        assertEquals("TXN-EXIT-1", result.getTxn());
        assertEquals("TPE", result.getDepartAirport());
        assertEquals("NRT", result.getArriveAirport());
        assertEquals("202605260802", result.getDepartTime());
        assertEquals("202605261135", result.getArriveTime());
        assertEquals("P12345678920260526", result.getAbo());
        assertNotNull(result.getAccMatchOutResponse());
        assertNotNull(result.getFzMatchOutResponse());
        assertNull(result.getAccurateMatchResponse());

        verify(precheckCompatUseCase).exitCheck(any());
        verify(precheckCompatUseCase).accMatchOut(any());
        verify(precheckCompatUseCase).fzMatchOut(any());
        verify(screeningPersistenceTransactionService).persistExitFlow(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void should_run_entry_flow_and_publish_accurate_match_response() throws Exception {
        PassengerVersionedEvent event = sampleEvent();
        event.setImmigrationType("ENTRY");

        EntryCheckCompatResponse entryResponse = new EntryCheckCompatResponse(
                "00", "OK", "TXN-ENTRY-1", "A", null, null,
                null, null, null, null, null);
        AccurateMatchCompatResponse accurate = new AccurateMatchCompatResponse(
                "00",
                "OK",
                "TXN-ENTRY-1",
                null,
                List.of(new MultiCitizenCompatResponse("19800101", "王小明", "WANG/XIAO MING", "M", "TWN", "P123456789", "PID-1", "S-1")));

        when(precheckCompatUseCase.entryCheck(any())).thenReturn(entryResponse);
        when(precheckCompatUseCase.accurateMatch(any())).thenReturn(accurate);

        ScreeningCompletedEvent result = screeningOrchestrator.orchestrateScreening(event);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        assertEquals("TXN-ENTRY-1", result.getTxn());
        assertEquals("TPE", result.getDepartAirport());
        assertEquals("NRT", result.getArriveAirport());
        assertEquals("202605260802", result.getDepartTime());
        assertEquals("202605261135", result.getArriveTime());
        assertEquals("P12345678920260526", result.getAbo());
        assertNotNull(result.getAccurateMatchResponse());
        assertNull(result.getAccMatchOutResponse());
        assertNull(result.getFzMatchOutResponse());

        verify(precheckCompatUseCase).entryCheck(any());
        verify(precheckCompatUseCase).accurateMatch(any());
        verify(screeningPersistenceTransactionService).persistEntryFlow(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void should_return_failed_when_gate_response_has_no_txn() throws Exception {
        PassengerVersionedEvent event = sampleEvent();
        event.setImmigrationType("ENTRY");

        EntryCheckCompatResponse invalid = new EntryCheckCompatResponse(
                "00", "OK", null, "A", null, null,
                null, null, null, null, null);

        when(precheckCompatUseCase.entryCheck(any())).thenReturn(invalid);

        ScreeningCompletedEvent result = screeningOrchestrator.orchestrateScreening(event);

        assertNotNull(result);
        assertEquals("FAILED", result.getStatus());
        assertNotNull(result.getErrorMessage());
        verify(screeningPersistenceTransactionService, never()).persistEntryFlow(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    private PassengerVersionedEvent sampleEvent() {
        PassengerVersionedEvent event = new PassengerVersionedEvent();
        event.setFlightNo("BR289");
        event.setFlightDate("20260526");
        event.setMainDocNo("P123456789");
        event.setMainDocType("P");
        event.setMainDocExpiryDate("20301231");
        event.setNationality("TWN");
        event.setPassengerEnName("WANG/XIAO MING");
        event.setGender("M");
        event.setDateOfBirth("19900101");
        event.setPassengerType("ADT");
        event.setDepartAirport("TPE");
        event.setArriveAirport("NRT");
        event.setDepartTime("0802");
        event.setArriveTime("1135");
        event.setPortNo("1");
        event.setSystemType("KIOSK");
        event.setTerminalId("10");
        event.setTerminalIp("10.1.2.3");
        event.setTerminalTime("20260526153000");
        event.setUserId("tester");
        event.setPnrRecord("ABC123");
        event.setRecordReference("RR-20260526-001");
        event.setPassengerChnName("王小明");
        return event;
    }
}
