package com.mitac.screening.precheck.application.service;

import com.mitac.PreCheck.api.dto.AccMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.FuzzyMatchCompatRequest;
import com.mitac.PreCheck.api.dto.FzMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.TxnNiaCheckCompatRequest;
import com.mitac.screening.precheck.application.port.in.PrecheckCompatUseCase;
import com.mitac.screening.precheck.application.port.out.LegacyWsPort;
import org.springframework.stereotype.Service;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp;
import tw.gov.nia.entryappqueryws.webservice.PreCheckReq;
import tw.gov.nia.entryappqueryws.webservice.PreCheckResp;

@Service
public class PrecheckCompatApplicationService implements PrecheckCompatUseCase {

    private final LegacyWsPort legacyWsPort;

    public PrecheckCompatApplicationService(LegacyWsPort legacyWsPort) {
        this.legacyWsPort = legacyWsPort;
    }

    @Override
    public EntryCheckCompatResponse entryCheck(EntryCheckCompatRequest request) throws Exception {
        return legacyWsPort.entryCheck(request);
    }

    @Override
    public EntryCheckCompatResponse exitCheck(EntryCheckCompatRequest request) throws Exception {
        return legacyWsPort.exitCheck(request);
    }

    @Override
    public AccurateMatchCompatResponse accurateMatch(AccurateMatchCompatRequest request) throws Exception {
        return legacyWsPort.accurateMatch(request);
    }

    @Override
    public AccurateMatchCompatResponse accMatchOut(AccMatchOutCompatRequest request) throws Exception {
        return legacyWsPort.accMatchOut(request);
    }

    @Override
    public AccurateMatchCompatResponse fzMatchOut(FzMatchOutCompatRequest request) throws Exception {
        return legacyWsPort.fzMatchOut(request);
    }

    @Override
    public AccurateMatchCompatResponse fuzzyMatch(FuzzyMatchCompatRequest request) throws Exception {
        return legacyWsPort.fuzzyMatch(request);
    }

    @Override
    public AccurateMatchCompatResponse txnNiaCheck(TxnNiaCheckCompatRequest request) throws Exception {
        return legacyWsPort.txnNiaCheck(request);
    }

    @Override
    public PreCheckResp preCheck(PreCheckReq request) throws Exception {
        return legacyWsPort.preCheck(request);
    }

    @Override
    public FuzzyMatchResp preFuzzyMatch(FuzzyMatchReq request) throws Exception {
        return legacyWsPort.preFuzzyMatch(request);
    }
}
