package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists screening write-side data in one transaction boundary.
 */
@Service
public class ScreeningPersistenceTransactionService {

    private static final Logger logger = LoggerFactory.getLogger(ScreeningPersistenceTransactionService.class);

    private final AppLogPersistenceService appLogPersistenceService;
    private final AppSuspecterPersistenceService appSuspecterPersistenceService;
    private final AppLogRequestPersistenceService appLogRequestPersistenceService;
    private final AppWsResultPersistenceService appWsResultPersistenceService;
    private final AppInspectHistoryPersistenceService appInspectHistoryPersistenceService;
    private final AppInspectLogHistoryPersistenceService appInspectLogHistoryPersistenceService;
    private final AppMultiCitizenPersistenceService appMultiCitizenPersistenceService;
    private final AppPersonInOutRecordUpdateService appPersonInOutRecordUpdateService;

    public ScreeningPersistenceTransactionService(
            AppLogPersistenceService appLogPersistenceService,
            AppSuspecterPersistenceService appSuspecterPersistenceService,
            AppLogRequestPersistenceService appLogRequestPersistenceService,
            AppWsResultPersistenceService appWsResultPersistenceService,
            AppInspectHistoryPersistenceService appInspectHistoryPersistenceService,
            AppInspectLogHistoryPersistenceService appInspectLogHistoryPersistenceService,
            AppMultiCitizenPersistenceService appMultiCitizenPersistenceService,
            AppPersonInOutRecordUpdateService appPersonInOutRecordUpdateService) {
        this.appLogPersistenceService = appLogPersistenceService;
        this.appSuspecterPersistenceService = appSuspecterPersistenceService;
        this.appLogRequestPersistenceService = appLogRequestPersistenceService;
        this.appWsResultPersistenceService = appWsResultPersistenceService;
        this.appInspectHistoryPersistenceService = appInspectHistoryPersistenceService;
        this.appInspectLogHistoryPersistenceService = appInspectLogHistoryPersistenceService;
        this.appMultiCitizenPersistenceService = appMultiCitizenPersistenceService;
        this.appPersonInOutRecordUpdateService = appPersonInOutRecordUpdateService;
    }

    @Transactional(transactionManager = "screeningPersistenceTxManager", rollbackFor = Exception.class)
    public void persistEntryFlow(PassengerVersionedEvent event,
                                 EntryCheckCompatResponse entryResponse,
                                 AccurateMatchCompatResponse accurateMatchResponse,
                                 LocalDateTime inspectStart1,
                                 LocalDateTime inspectEnd1,
                                 String entryCheckPath,
                                 String accurateMatchPath,
                                 String legacyBaseUrl,
                                 String gateRequestPayload,
                                 String gateResponsePayload,
                                 String matchRequestPayload,
                                 String matchResponsePayload) {
        String txn = entryResponse == null ? "" : safe(entryResponse.txn());
        logger.info("[TX-PERSIST] ENTRY begin: recordReference={}, txn={}", safe(event == null ? null : event.getRecordReference()), txn);

        appLogPersistenceService.insertAppLogAfterGateCheck(event, entryResponse, "745");
        appLogRequestPersistenceService.insertAppLogRequest(
                event,
                txn,
                "app.ape.task.SingleApe.EntryCheckWebService",
                safe(legacyBaseUrl) + safe(entryCheckPath),
                gateRequestPayload,
                gateResponsePayload,
                "N",
                firstNonBlank(entryResponse == null ? null : entryResponse.rcode(), "0000"));
        appInspectLogHistoryPersistenceService.insertInspectLog(
                event,
                txn,
                "EntryCheck",
                gateRequestPayload,
                gateResponsePayload,
                entryResponse == null ? null : entryResponse.rcode(),
                firstNonBlank(entryResponse == null ? null : entryResponse.result(), "00"));

        appLogRequestPersistenceService.insertAppLogRequest(
                event,
                txn,
                "app.ape.task.SingleApe.AccurateMatchWebService",
                safe(legacyBaseUrl) + safe(accurateMatchPath),
                matchRequestPayload,
                matchResponsePayload,
                "N",
                accurateMatchResponse == null ? "" : safe(accurateMatchResponse.rcode()));
        appInspectLogHistoryPersistenceService.insertInspectLog(
                event,
                txn,
                "Accurate",
                matchRequestPayload,
                matchResponsePayload,
                accurateMatchResponse == null ? null : accurateMatchResponse.rcode(),
                accurateMatchResponse == null ? "" : accurateMatchResponse.result());

        appSuspecterPersistenceService.insertAppSuspecterIfEligible(event, entryResponse, accurateMatchResponse, null, null);
        appPersonInOutRecordUpdateService.updateAppPersonInOutRecordForTxnIfEligible(event, txn);
        appWsResultPersistenceService.insertAppWsResultIfEligible(event, entryResponse, null, null);
        appInspectHistoryPersistenceService.insertAppInspectHistoryIfEligible(
                event,
                entryResponse,
                accurateMatchResponse,
                null,
                null,
                inspectStart1,
                inspectEnd1);
        appMultiCitizenPersistenceService.insertAppMultiCitizenIfEligible(event, accurateMatchResponse);

        logger.info("[TX-PERSIST] ENTRY commit-ready: recordReference={}, txn={}", safe(event == null ? null : event.getRecordReference()), txn);
    }

    @Transactional(transactionManager = "screeningPersistenceTxManager", rollbackFor = Exception.class)
    public void persistExitFlow(PassengerVersionedEvent event,
                                EntryCheckCompatResponse exitResponse,
                                AccurateMatchCompatResponse accMatchOutResponse,
                                AccurateMatchCompatResponse fzMatchOutResponse,
                                String exitCheckPath,
                                String accMatchOutPath,
                                String fzMatchOutPath,
                                String legacyBaseUrl,
                                String gateRequestPayload,
                                String gateResponsePayload,
                                String matchRequestPayload,
                                String accMatchOutResponsePayload,
                                String fzMatchOutResponsePayload) {
        String txn = exitResponse == null ? "" : safe(exitResponse.txn());
        logger.info("[TX-PERSIST] EXIT begin: recordReference={}, txn={}", safe(event == null ? null : event.getRecordReference()), txn);

        appLogPersistenceService.insertAppLogAfterGateCheck(event, exitResponse, "745");
        appLogRequestPersistenceService.insertAppLogRequest(
                event,
                txn,
                "app.ape.task.SingleApe.ExitCheckWebService",
                safe(legacyBaseUrl) + safe(exitCheckPath),
                gateRequestPayload,
                gateResponsePayload,
                "N",
                firstNonBlank(exitResponse == null ? null : exitResponse.rcode(), "0000"));
        appInspectLogHistoryPersistenceService.insertInspectLog(
                event,
                txn,
                "DepartureCheck",
                gateRequestPayload,
                gateResponsePayload,
                exitResponse == null ? null : exitResponse.rcode(),
                firstNonBlank(exitResponse == null ? null : exitResponse.result(), "00"));

        appLogRequestPersistenceService.insertAppLogRequest(
                event,
                txn,
                "app.ape.task.SingleApe.accMatchOutWebService",
                safe(legacyBaseUrl) + safe(accMatchOutPath),
                matchRequestPayload,
                accMatchOutResponsePayload,
                "N",
                accMatchOutResponse == null ? "" : safe(accMatchOutResponse.rcode()));
        appInspectLogHistoryPersistenceService.insertInspectLog(
                event,
                txn,
                "AccurateOut",
                matchRequestPayload,
                accMatchOutResponsePayload,
                accMatchOutResponse == null ? null : accMatchOutResponse.rcode(),
                accMatchOutResponse == null ? "" : accMatchOutResponse.result());

        appLogRequestPersistenceService.insertAppLogRequest(
                event,
                txn,
                "app.ape.task.SingleApe.fzMatchOutWebService",
                safe(legacyBaseUrl) + safe(fzMatchOutPath),
                matchRequestPayload,
                fzMatchOutResponsePayload,
                "N",
                fzMatchOutResponse == null ? "" : safe(fzMatchOutResponse.rcode()));
        appInspectLogHistoryPersistenceService.insertInspectLog(
                event,
                txn,
                "AccurateOutFz",
                matchRequestPayload,
                fzMatchOutResponsePayload,
                fzMatchOutResponse == null ? null : fzMatchOutResponse.rcode(),
                fzMatchOutResponse == null ? "" : fzMatchOutResponse.result());

        appSuspecterPersistenceService.insertAppSuspecterIfEligible(event, exitResponse, null, accMatchOutResponse, fzMatchOutResponse);
        appPersonInOutRecordUpdateService.updateAppPersonInOutRecordForTxnIfEligible(event, txn);
        appWsResultPersistenceService.insertAppWsResultIfEligible(event, exitResponse, accMatchOutResponse, fzMatchOutResponse);
        appInspectHistoryPersistenceService.insertAppInspectHistoryIfEligible(
                event,
                exitResponse,
                null,
                accMatchOutResponse,
                fzMatchOutResponse,
                null,
                null);

        logger.info("[TX-PERSIST] EXIT commit-ready: recordReference={}, txn={}", safe(event == null ? null : event.getRecordReference()), txn);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }
}
