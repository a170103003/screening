package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.AccMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.FzMatchOutCompatRequest;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import com.mitac.screening.kafka.event.ScreeningCompletedEvent;
import com.mitac.screening.precheck.application.port.in.PrecheckCompatUseCase;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

/**
 * Orchestrates the iAPI screening flow used by Kafka consumer route.
 */
@Service
public class ScreeningOrchestrator {

    private static final Logger logger = LoggerFactory.getLogger(ScreeningOrchestrator.class);
    private static final Pattern ABO_FILTER_PATTERN = Pattern.compile("[`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？-]");
    private final PrecheckCompatUseCase precheckCompatUseCase;
    private final ScreeningPersistenceTransactionService screeningPersistenceTransactionService;
    private final PermitListStatusService permitListStatusService;

    @Value("${legacy.ws.base-url:}")
    private String legacyBaseUrl;

    @Value("${legacy.ws.entry-check-path:}")
    private String entryCheckPath;

    @Value("${legacy.ws.exit-check-path:}")
    private String exitCheckPath;

    @Value("${legacy.ws.accurate-match-path:}")
    private String accurateMatchPath;

    @Value("${legacy.ws.acc-match-out-path:}")
    private String accMatchOutPath;

    @Value("${legacy.ws.fz-match-out-path:}")
    private String fzMatchOutPath;

    public ScreeningOrchestrator(PrecheckCompatUseCase precheckCompatUseCase,
                                 ScreeningPersistenceTransactionService screeningPersistenceTransactionService,
                                   PermitListStatusService permitListStatusService) {
        this.precheckCompatUseCase = precheckCompatUseCase;
        this.screeningPersistenceTransactionService = screeningPersistenceTransactionService;
        this.permitListStatusService = permitListStatusService;
    }

    public ScreeningCompletedEvent orchestrateScreening(PassengerVersionedEvent event) {
        try {
            EntryCheckCompatRequest gateRequest = toGateRequest(event);
            if (isExit(event.getImmigrationType())) {
                return orchestrateExit(event, gateRequest);
            }
            return orchestrateEntry(event, gateRequest);
        } catch (Exception e) {
            logger.error("Kafka screening orchestration failed for flightNo={}, mainDocNo={}",
                    safe(event.getFlightNo()), safe(event.getMainDocNo()), e);
            return createErrorResult(event, e);
        }
    }

    private ScreeningCompletedEvent orchestrateExit(PassengerVersionedEvent event,
                                                    EntryCheckCompatRequest gateRequest) throws Exception {
        logger.info("EXIT flow start: recordReference={}, flightNo={}, flightDate={}, mainDocNo={}",
                safe(event.getRecordReference()), safe(event.getFlightNo()), safe(event.getFlightDate()), safe(event.getMainDocNo()));
        EntryCheckCompatResponse exitResponse = precheckCompatUseCase.exitCheck(gateRequest);
        String txn = requiredTxn(exitResponse);
        logger.info("exitCheck done: txn={}, rcode={}, result={}", txn, safe(exitResponse.rcode()), safe(exitResponse.result()));
        if (!"0000".equals(exitResponse.rcode())) {
            logger.warn("exitCheck returned non-0000 rcode={} for recordReference={}", exitResponse.rcode(), safe(event.getRecordReference()));
        }
        logger.debug("Calling accMatchOut: recordReference={}, txn={}", safe(event.getRecordReference()), txn);
        AccurateMatchCompatResponse accMatchOutResponse = precheckCompatUseCase.accMatchOut(
                toAccMatchOutRequest(event, exitResponse, txn));
        if (accMatchOutResponse != null) {
            logger.info("accMatchOut done: txn={}, rcode={}, result={}, restrains={}",
                    txn, safe(accMatchOutResponse.rcode()), safe(accMatchOutResponse.result()),
                    accMatchOutResponse.restrains() == null ? 0 : accMatchOutResponse.restrains().size());
            if (!"0000".equals(accMatchOutResponse.rcode())) {
                logger.warn("accMatchOut returned non-0000 rcode={} for recordReference={}", accMatchOutResponse.rcode(), safe(event.getRecordReference()));
            }
        }
        logger.debug("Calling fzMatchOut: recordReference={}, txn={}", safe(event.getRecordReference()), txn);
        AccurateMatchCompatResponse fzMatchOutResponse = precheckCompatUseCase.fzMatchOut(
                toFzMatchOutRequest(event, exitResponse, txn));
        if (fzMatchOutResponse != null) {
            logger.info("fzMatchOut done: txn={}, rcode={}, result={}, restrains={}",
                    txn, safe(fzMatchOutResponse.rcode()), safe(fzMatchOutResponse.result()),
                    fzMatchOutResponse.restrains() == null ? 0 : fzMatchOutResponse.restrains().size());
            if (!"0000".equals(fzMatchOutResponse.rcode())) {
                logger.warn("fzMatchOut returned non-0000 rcode={} for recordReference={}", fzMatchOutResponse.rcode(), safe(event.getRecordReference()));
            }
        }
        screeningPersistenceTransactionService.persistExitFlow(
                event,
                exitResponse,
                accMatchOutResponse,
                fzMatchOutResponse,
                exitCheckPath,
                accMatchOutPath,
                fzMatchOutPath,
                legacyBaseUrl,
                gateRequestPayload(gateRequest),
                gateResponsePayload(exitResponse),
                matchRequestPayload(event, txn),
                matchResponsePayload(accMatchOutResponse),
                matchResponsePayload(fzMatchOutResponse));

        logger.info("EXIT flow complete: recordReference={}, txn={}", safe(event.getRecordReference()), txn);
        return completed(event, txn, exitResponse, null, accMatchOutResponse, fzMatchOutResponse, false);
    }

    private ScreeningCompletedEvent orchestrateEntry(PassengerVersionedEvent event,
                                                     EntryCheckCompatRequest gateRequest) throws Exception {
        logger.info("ENTRY flow start: recordReference={}, flightNo={}, flightDate={}, mainDocNo={}",
                safe(event.getRecordReference()), safe(event.getFlightNo()), safe(event.getFlightDate()), safe(event.getMainDocNo()));
        // Capture start time immediately before calling entryCheck – mirrors Oneway InInspectStartDateTime1 behavior
        LocalDateTime entryCheckStart = LocalDateTime.now();
        EntryCheckCompatResponse entryResponse = precheckCompatUseCase.entryCheck(gateRequest);
        // Capture end time immediately after entryCheck completes – mirrors Oneway InInspectEndDateTime1 behavior
        LocalDateTime entryCheckEnd = LocalDateTime.now();
        String txn = requiredTxn(entryResponse);
        logger.info("entryCheck done: txn={}, rcode={}, result={}", txn, safe(entryResponse.rcode()), safe(entryResponse.result()));
        if (!"0000".equals(entryResponse.rcode())) {
            logger.warn("entryCheck returned non-0000 rcode={} for recordReference={}", entryResponse.rcode(), safe(event.getRecordReference()));
        }
        logger.debug("Calling accurateMatch: recordReference={}, txn={}", safe(event.getRecordReference()), txn);
        AccurateMatchCompatResponse accurateMatchResponse = precheckCompatUseCase.accurateMatch(
                toAccurateMatchRequest(event, txn));
        if (accurateMatchResponse != null) {
            logger.info("accurateMatch done: txn={}, rcode={}, result={}, restrains={}, multiCitizens={}",
                    txn, safe(accurateMatchResponse.rcode()), safe(accurateMatchResponse.result()),
                    accurateMatchResponse.restrains() == null ? 0 : accurateMatchResponse.restrains().size(),
                    accurateMatchResponse.multiCitizens() == null ? 0 : accurateMatchResponse.multiCitizens().size());
            if (!"0000".equals(accurateMatchResponse.rcode())) {
                logger.warn("accurateMatch returned non-0000 rcode={} for recordReference={}", accurateMatchResponse.rcode(), safe(event.getRecordReference()));
            }
        }
        screeningPersistenceTransactionService.persistEntryFlow(
                event,
                entryResponse,
                accurateMatchResponse,
                entryCheckStart,
                entryCheckEnd,
                entryCheckPath,
                accurateMatchPath,
                legacyBaseUrl,
                gateRequestPayload(gateRequest),
                gateResponsePayload(entryResponse),
                matchRequestPayload(event, txn),
                matchResponsePayload(accurateMatchResponse));

        logger.info("ENTRY flow complete: recordReference={}, txn={}", safe(event.getRecordReference()), txn);
        return completed(event, txn, entryResponse, accurateMatchResponse, null, null, true);
    }

    private ScreeningCompletedEvent completed(PassengerVersionedEvent event,
                                              String txn,
                                              EntryCheckCompatResponse gateResponse,
                                              AccurateMatchCompatResponse accurateMatchResponse,
                                              AccurateMatchCompatResponse accMatchOutResponse,
                                              AccurateMatchCompatResponse fzMatchOutResponse,
                                              boolean entryFlow) {
        ScreeningCompletedEvent result = new ScreeningCompletedEvent();
        result.setEventId(UUID.randomUUID().toString());
        result.setFlightNo(event.getFlightNo());
        result.setFlightDate(event.getFlightDate());
        result.setMainDocNo(event.getMainDocNo());
        result.setDepartAirport(event.getDepartAirport());
        result.setArriveAirport(event.getArriveAirport());
        result.setDepartTime(normalizeFlightDateTime(event.getFlightDate(), event.getDepartTime()));
        result.setArriveTime(normalizeFlightDateTime(event.getFlightDate(), event.getArriveTime()));
        result.setAbo(buildAbo(event));
        result.setImmigrationType(event.getImmigrationType());
        result.setStatus("COMPLETED");
        result.setTxn(txn);
        result.setEntryOrExitResponse(gateResponse);
        result.setAccurateMatchResponse(accurateMatchResponse);
        result.setAccMatchOutResponse(accMatchOutResponse);
        result.setFzMatchOutResponse(fzMatchOutResponse);
        result.setCompletedAt(LocalDateTime.now());

        // Resolve white/black list permit status independently
        PermitListStatusService.ListHitStatus listHitStatus =
                permitListStatusService.resolveListHitStatus(event, entryFlow);
        result.setWhiteListSerialNo(listHitStatus.whiteListSerialNo());
        result.setBlackListSerialNo(listHitStatus.blackListSerialNo());
        // boolean flags are derived automatically via the setters above

        // 傳遞 PAXLST 信封參考值，用於 rule-engine 回寫 UNE / UNZ（對齊 OnewayServEDI 邏輯）
        result.setPaxlstGroupRef(event.getPaxlstGroupRef());
        result.setPaxlstInterchangeRef(event.getPaxlstInterchangeRef());

        return result;
    }

    private ScreeningCompletedEvent createErrorResult(PassengerVersionedEvent event, Exception e) {
        ScreeningCompletedEvent result = new ScreeningCompletedEvent();
        result.setEventId(UUID.randomUUID().toString());
        result.setFlightNo(event == null ? null : event.getFlightNo());
        result.setFlightDate(event == null ? null : event.getFlightDate());
        result.setMainDocNo(event == null ? null : event.getMainDocNo());
        result.setImmigrationType(event == null ? null : event.getImmigrationType());
        result.setStatus("FAILED");
        result.setErrorMessage(e.getMessage());
        result.setCompletedAt(LocalDateTime.now());
        return result;
    }

    private EntryCheckCompatRequest toGateRequest(PassengerVersionedEvent event) {
        return new EntryCheckCompatRequest(
                safe(event.getFlightNo()),
                safe(event.getFlightDate()),
                safe(event.getMainDocNo()),
                safe(event.getMainDocType()),
                blankToNull(event.getMainDocExpiryDate()),
                safe(event.getNationality()),
                safe(event.getPassengerEnName()),
                mapGenderForEntry(event.getGender()),
                safe(event.getDateOfBirth()),
                mapPassengerType(event.getPassengerType()),
                mapImmigrationType(event.getImmigrationType()),
                blankToNull(event.getDepartAirport()),
                blankToNull(event.getArriveAirport()),
                parseIntOrDefault(event.getPortNo(), 0),
                blankToNull(event.getSystemType()),
                parseIntOrDefault(event.getTerminalId(), 0),
                blankToNull(event.getTerminalIp()),
                blankToNull(event.getTerminalTime()),
                blankToNull(event.getUserId()),
                blankToNull(event.getPnrRecord())
        );
    }

    private AccurateMatchCompatRequest toAccurateMatchRequest(PassengerVersionedEvent event, String txn) {
        return new AccurateMatchCompatRequest(
                safe(event.getDateOfBirth()),
                safe(event.getPassengerEnName()),
                mapGenderForMatch(event.getGender()),
                safe(event.getNationality()),
                safe(event.getMainDocNo()),
                blankToNull(event.getSystemType()),
                txn
        );
    }

    private AccMatchOutCompatRequest toAccMatchOutRequest(PassengerVersionedEvent event,
                                                          EntryCheckCompatResponse exitResponse,
                                                          String txn) {
        return new AccMatchOutCompatRequest(
                safe(event.getDateOfBirth()),
                safe(event.getPassengerEnName()),
                mapGenderForMatch(event.getGender()),
                safe(event.getNationality()),
                safe(event.getMainDocNo()),
                blankToNull(event.getSystemType()),
                txn,
                blankToNull(exitResponse.chineseName()),
                blankToNull(exitResponse.firstReceiveNo()),
                String.valueOf(mapImmigrationType(event.getImmigrationType())),
                blankToNull(exitResponse.mainlandIdNo()),
                blankToNull(exitResponse.overseaIdNo()),
                blankToNull(exitResponse.passengerId()),
                blankToNull(exitResponse.personId()),
                blankToNull(exitResponse.residentIdNo())
        );
    }

    private FzMatchOutCompatRequest toFzMatchOutRequest(PassengerVersionedEvent event,
                                                        EntryCheckCompatResponse exitResponse,
                                                        String txn) {
        return new FzMatchOutCompatRequest(
                safe(event.getDateOfBirth()),
                safe(event.getPassengerEnName()),
                mapGenderForMatch(event.getGender()),
                safe(event.getNationality()),
                safe(event.getMainDocNo()),
                blankToNull(event.getSystemType()),
                txn,
                blankToNull(exitResponse.chineseName()),
                blankToNull(exitResponse.firstReceiveNo()),
                String.valueOf(mapImmigrationType(event.getImmigrationType())),
                blankToNull(exitResponse.mainlandIdNo()),
                blankToNull(exitResponse.overseaIdNo()),
                blankToNull(exitResponse.passengerId()),
                blankToNull(exitResponse.personId()),
                blankToNull(exitResponse.residentIdNo())
        );
    }

    private String requiredTxn(EntryCheckCompatResponse response) {
        if (response == null || isBlank(response.txn())) {
            throw new IllegalStateException("entry/exit-check did not return txn");
        }
        return response.txn();
    }

    private boolean isExit(String immigrationType) {
        String value = safe(immigrationType).toUpperCase(Locale.ROOT);
        return "2".equals(value) || value.contains("EXIT") || value.contains("OUT");
    }

    private int mapGenderForEntry(String gender) {
        String value = safe(gender).toUpperCase(Locale.ROOT);
        if ("F".equals(value)) {
            return 1;
        }
        if ("X".equals(value) || "U".equals(value)) {
            return 2;
        }
        return 0;
    }

    private String mapGenderForMatch(String gender) {
        String value = safe(gender).toUpperCase(Locale.ROOT);
        if ("F".equals(value) || "X".equals(value)) {
            return value;
        }
        return "M";
    }

    private int mapPassengerType(String passengerType) {
        String value = safe(passengerType).toUpperCase(Locale.ROOT);
        if ("CHD".equals(value)) {
            return 1;
        }
        if ("INF".equals(value)) {
            return 2;
        }
        if (isNumeric(value)) {
            return Integer.parseInt(value);
        }
        return 0;
    }

    private int mapImmigrationType(String immigrationType) {
        String value = safe(immigrationType).toUpperCase(Locale.ROOT);
        if (isNumeric(value)) {
            return Integer.parseInt(value);
        }
        if (value.contains("EXIT") || value.contains("OUT")) {
            return 2;
        }
        return 1;
    }

    private int parseIntOrDefault(String raw, int fallback) {
        if (isNumeric(raw)) {
            return Integer.parseInt(raw.trim());
        }
        return fallback;
    }

    private boolean isNumeric(String raw) {
        if (isBlank(raw)) {
            return false;
        }
        for (char c : raw.trim().toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String blankToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    // Normalize to legacy-compatible yyyyMMddHHmm.
    private String normalizeFlightDateTime(String flightDate, String timeValue) {
        String date = safe(flightDate);
        String time = safe(timeValue);
        if (date.length() == 8 && time.length() == 4 && isNumeric(date) && isNumeric(time)) {
            return date + time;
        }
        if (time.length() == 12 && isNumeric(time)) {
            return time;
        }
        return time;
    }

    private String buildAbo(PassengerVersionedEvent event) {
        String raw = safe(event == null ? null : event.getMainDocNo())
                + safe(event == null ? null : event.getFlightDate());
        return stringFilter(raw).toUpperCase(Locale.ROOT);
    }

    // Keep the same sanitizing behavior as legacy eappapi Util.StringFilter(...).
    private String stringFilter(String value) {
        return ABO_FILTER_PATTERN.matcher(safe(value)).replaceAll("").trim();
    }

    private String serviceUrl(String path) {
        return safe(legacyBaseUrl) + safe(path);
    }

    private String gateRequestPayload(EntryCheckCompatRequest request) {
        if (request == null) {
            return "";
        }
        return "flightNo=" + safe(request.flightNo())
                + ",flightDate=" + safe(request.flightDate())
                + ",mainDocNo=" + safe(request.mainDocNo())
                + ",nationality=" + safe(request.nationality());
    }

    private String gateResponsePayload(EntryCheckCompatResponse response) {
        if (response == null) {
            return "";
        }
        return "rcode=" + safe(response.rcode())
                + ",result=" + safe(response.result())
                + ",txn=" + safe(response.txn())
                + ",personId=" + safe(response.personId());
    }

    private String matchRequestPayload(PassengerVersionedEvent event, String txn) {
        if (event == null) {
            return "txn=" + safe(txn);
        }
        return "flightNo=" + safe(event.getFlightNo())
                + ",mainDocNo=" + safe(event.getMainDocNo())
                + ",dateOfBirth=" + safe(event.getDateOfBirth())
                + ",txn=" + safe(txn);
    }

    private String matchResponsePayload(AccurateMatchCompatResponse response) {
        if (response == null) {
            return "";
        }
        int restrainCount = response.restrains() == null ? 0 : response.restrains().size();
        return "rcode=" + safe(response.rcode())
                + ",result=" + safe(response.result())
                + ",txn=" + safe(response.txn())
                + ",restrains=" + restrainCount;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (!isBlank(value)) {
                return value.trim();
            }
        }
        return "";
    }
}
