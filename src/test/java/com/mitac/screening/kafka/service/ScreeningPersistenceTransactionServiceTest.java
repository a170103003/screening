package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Rollback test template: once one persistence step fails, downstream writes must not execute.
 */
@ExtendWith(MockitoExtension.class)
class ScreeningPersistenceTransactionServiceTest {

    @Mock
    private AppLogPersistenceService appLogPersistenceService;
    @Mock
    private AppSuspecterPersistenceService appSuspecterPersistenceService;
    @Mock
    private AppLogRequestPersistenceService appLogRequestPersistenceService;
    @Mock
    private AppWsResultPersistenceService appWsResultPersistenceService;
    @Mock
    private AppInspectHistoryPersistenceService appInspectHistoryPersistenceService;
    @Mock
    private AppInspectLogHistoryPersistenceService appInspectLogHistoryPersistenceService;
    @Mock
    private AppMultiCitizenPersistenceService appMultiCitizenPersistenceService;
    @Mock
    private AppPersonInOutRecordUpdateService appPersonInOutRecordUpdateService;

    @InjectMocks
    private ScreeningPersistenceTransactionService service;

    @Test
    void should_stop_write_pipeline_when_one_step_fails_in_entry_flow() {
        PassengerVersionedEvent event = new PassengerVersionedEvent();
        event.setRecordReference("RR-001");
        EntryCheckCompatResponse entryResponse = new EntryCheckCompatResponse(
                "00", "OK", "TXN-1", "A", null, null, null, null, null, null, null);
        AccurateMatchCompatResponse accurate = new AccurateMatchCompatResponse("00", "OK", "TXN-1");

        doThrow(new ScreeningPersistenceException("mock failed"))
                .when(appLogRequestPersistenceService)
                .insertAppLogRequest(any(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());

        assertThrows(ScreeningPersistenceException.class, () -> service.persistEntryFlow(
                event,
                entryResponse,
                accurate,
                null,
                null,
                "/entry",
                "/accurate",
                "http://legacy",
                "gate-req",
                "gate-resp",
                "match-req",
                "match-resp"));

        verify(appLogPersistenceService).insertAppLogAfterGateCheck(any(), any(), anyString());
        verify(appLogRequestPersistenceService).insertAppLogRequest(any(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        verify(appSuspecterPersistenceService, never()).insertAppSuspecterIfEligible(any(), any(), any(), any(), any());
        verify(appWsResultPersistenceService, never()).insertAppWsResultIfEligible(any(), any(), any(), any());
        verify(appInspectHistoryPersistenceService, never()).insertAppInspectHistoryIfEligible(any(), any(), any(), any(), any(), any(), any());
        verify(appMultiCitizenPersistenceService, never()).insertAppMultiCitizenIfEligible(any(), any());
        verify(appPersonInOutRecordUpdateService, never()).updateAppPersonInOutRecordForTxnIfEligible(any(), anyString());
    }
}
