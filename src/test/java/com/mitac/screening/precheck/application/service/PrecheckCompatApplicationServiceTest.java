package com.mitac.screening.precheck.application.service;

import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.screening.precheck.application.port.out.LegacyWsPort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrecheckCompatApplicationServiceTest {

    @Test
    void shouldDelegateEntryCheckToLegacyPort() throws Exception {
        LegacyWsPort legacyWsPort = Mockito.mock(LegacyWsPort.class);
        PrecheckCompatApplicationService service = new PrecheckCompatApplicationService(legacyWsPort);

        EntryCheckCompatRequest request = new EntryCheckCompatRequest(
                "CI101", "20260526093000", "P1234567", "P", "20301231", "TWN",
                "LIN MING", 0, "19900101", 1, 1,
                "NRT", "TPE", 1, "APP", 101, "10.0.0.1", "20260526093000", "tester", "PNR001");

        EntryCheckCompatResponse expected = new EntryCheckCompatResponse(
                "0", "OK", "TXN001", null, null,
                null, null, null, null, null, null);

        Mockito.when(legacyWsPort.entryCheck(request)).thenReturn(expected);

        EntryCheckCompatResponse actual = service.entryCheck(request);

        assertEquals("0", actual.rcode());
        assertEquals("TXN001", actual.txn());
        Mockito.verify(legacyWsPort).entryCheck(request);
    }
}
