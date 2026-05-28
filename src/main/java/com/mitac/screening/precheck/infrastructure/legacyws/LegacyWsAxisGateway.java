package com.mitac.screening.precheck.infrastructure.legacyws;

import com.mitac.PreCheck.api.dto.AccMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.FuzzyMatchCompatRequest;
import com.mitac.PreCheck.api.dto.FzMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.TxnNiaCheckCompatRequest;
import com.mitac.PreCheck.core.EntryCheckCompatService;
import com.mitac.PreCheck.core.WebApisCompatService;
import com.mitac.screening.precheck.application.port.out.LegacyWsPort;
import org.springframework.stereotype.Component;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp;
import tw.gov.nia.entryappqueryws.webservice.PreCheckReq;
import tw.gov.nia.entryappqueryws.webservice.PreCheckResp;

@Component
public class LegacyWsAxisGateway implements LegacyWsPort {

    private final EntryCheckCompatService entryCheckCompatService;
    private final WebApisCompatService webApisCompatService;

    public LegacyWsAxisGateway(EntryCheckCompatService entryCheckCompatService,
                               WebApisCompatService webApisCompatService) {
        this.entryCheckCompatService = entryCheckCompatService;
        this.webApisCompatService = webApisCompatService;
    }

    @Override
    public EntryCheckCompatResponse entryCheck(EntryCheckCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluate(request);
    }

    @Override
    public EntryCheckCompatResponse exitCheck(EntryCheckCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluateExit(request);
    }

    @Override
    public AccurateMatchCompatResponse accurateMatch(AccurateMatchCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluateAccurate(request);
    }

    @Override
    public AccurateMatchCompatResponse accMatchOut(AccMatchOutCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluateAccMatchOut(request);
    }

    @Override
    public AccurateMatchCompatResponse fzMatchOut(FzMatchOutCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluateFzMatchOut(request);
    }

    @Override
    public AccurateMatchCompatResponse fuzzyMatch(FuzzyMatchCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluateFuzzyMatch(request);
    }

    @Override
    public AccurateMatchCompatResponse txnNiaCheck(TxnNiaCheckCompatRequest request) throws Exception {
        return entryCheckCompatService.evaluateTxnNiaCheck(request);
    }

    @Override
    public PreCheckResp preCheck(PreCheckReq request) throws Exception {
        return webApisCompatService.evaluatePreCheck(request);
    }

    @Override
    public FuzzyMatchResp preFuzzyMatch(FuzzyMatchReq request) throws Exception {
        return webApisCompatService.evaluatePreFuzzyMatch(request);
    }
}
