package com.mitac.screening.precheck.interfaces.rest;

import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.screening.precheck.application.port.in.PrecheckCompatUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;

class PrecheckCompatControllerTest {

    @Test
    void shouldDelegateEntryCheckToUseCase() throws Exception {
        PrecheckCompatUseCase useCase = mock(PrecheckCompatUseCase.class);
        PrecheckCompatController controller = new PrecheckCompatController(useCase);

        EntryCheckCompatRequest request = new EntryCheckCompatRequest(
                "CI101", "20260526093000", "P1234567", "P", "20301231", "TWN",
                "LIN MING", 0, "19900101", 1, 1,
                "NRT", "TPE", 1, "APP", 101, "10.0.0.1", "20260526093000", "tester", "PNR001");

        EntryCheckCompatResponse response = new EntryCheckCompatResponse(
                "0", "OK", "TXN001", null, null,
                null, null, null, null, null, null);

        when(useCase.entryCheck(request)).thenReturn(response);

        ResponseEntity<EntryCheckCompatResponse> actual = controller.entryCheckCompat(request);

        assertEquals(200, actual.getStatusCode().value());
        assertEquals("0", actual.getBody().rcode());
        assertEquals("TXN001", actual.getBody().txn());
        verify(useCase).entryCheck(request);
    }
}
