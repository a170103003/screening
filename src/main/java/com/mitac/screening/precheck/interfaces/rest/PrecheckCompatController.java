package com.mitac.screening.precheck.interfaces.rest;

import com.mitac.PreCheck.api.dto.AccMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.FuzzyMatchCompatRequest;
import com.mitac.PreCheck.api.dto.FzMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.TxnNiaCheckCompatRequest;
import com.mitac.screening.precheck.application.port.in.PrecheckCompatUseCase;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp;
import tw.gov.nia.entryappqueryws.webservice.PreCheckReq;
import tw.gov.nia.entryappqueryws.webservice.PreCheckResp;

@RestController
@RequestMapping("/api/v1/prechecks")
public class PrecheckCompatController {

    private static final Logger eventLogger = LoggerFactory.getLogger("eventLogger");

    private final PrecheckCompatUseCase useCase;

    public PrecheckCompatController(PrecheckCompatUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/entry-check/compat")
    public ResponseEntity<EntryCheckCompatResponse> entryCheckCompat(
            @Valid @RequestBody EntryCheckCompatRequest request) throws Exception {
        eventLogger.info("precheck.entry-check.compat.req flightNo={},flightDate={},mainDocNo={}",
                safe(request.flightNo()), safe(request.flightDate()), safe(request.mainDocNo()).replaceAll("\\s", ""));
        EntryCheckCompatResponse response = useCase.entryCheck(request);
        eventLogger.info("precheck.entry-check.compat.resp rcode={},result={},txn={}",
                safe(response.rcode()), safe(response.result()), safe(response.txn()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/exit-check/compat")
    public ResponseEntity<EntryCheckCompatResponse> exitCheckCompat(
            @Valid @RequestBody EntryCheckCompatRequest request) throws Exception {
        eventLogger.info("precheck.exit-check.compat.req flightNo={},flightDate={},mainDocNo={}",
                safe(request.flightNo()), safe(request.flightDate()), safe(request.mainDocNo()).replaceAll("\\s", ""));
        EntryCheckCompatResponse response = useCase.exitCheck(request);
        eventLogger.info("precheck.exit-check.compat.resp rcode={},result={},txn={}",
                safe(response.rcode()), safe(response.result()), safe(response.txn()));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/accurate-match/compat")
    public ResponseEntity<AccurateMatchCompatResponse> accurateMatchCompat(
            @Valid @RequestBody AccurateMatchCompatRequest request) throws Exception {
        AccurateMatchCompatResponse response = useCase.accurateMatch(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/acc-match-out/compat")
    public ResponseEntity<AccurateMatchCompatResponse> accMatchOutCompat(
            @Valid @RequestBody AccMatchOutCompatRequest request) throws Exception {
        AccurateMatchCompatResponse response = useCase.accMatchOut(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fz-match-out/compat")
    public ResponseEntity<AccurateMatchCompatResponse> fzMatchOutCompat(
            @Valid @RequestBody FzMatchOutCompatRequest request) throws Exception {
        AccurateMatchCompatResponse response = useCase.fzMatchOut(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fuzzy-match/compat")
    public ResponseEntity<AccurateMatchCompatResponse> fuzzyMatchCompat(
            @Valid @RequestBody FuzzyMatchCompatRequest request) throws Exception {
        AccurateMatchCompatResponse response = useCase.fuzzyMatch(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/txn-nia-check/compat")
    public ResponseEntity<AccurateMatchCompatResponse> txnNiaCheckCompat(
            @Valid @RequestBody TxnNiaCheckCompatRequest request) throws Exception {
        AccurateMatchCompatResponse response = useCase.txnNiaCheck(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pre-check/compat")
    public ResponseEntity<PreCheckResp> preCheckCompat(@RequestBody PreCheckReq request) throws Exception {
        PreCheckResp response = useCase.preCheck(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pre-fuzzy-match/compat")
    public ResponseEntity<FuzzyMatchResp> preFuzzyMatchCompat(@RequestBody FuzzyMatchReq request) throws Exception {
        FuzzyMatchResp response = useCase.preFuzzyMatch(request);
        return ResponseEntity.ok(response);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
