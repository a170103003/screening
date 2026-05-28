package com.mitac.screening.precheck.application.port.in;

import com.mitac.PreCheck.api.dto.AccMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.FuzzyMatchCompatRequest;
import com.mitac.PreCheck.api.dto.FzMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.TxnNiaCheckCompatRequest;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp;
import tw.gov.nia.entryappqueryws.webservice.PreCheckReq;
import tw.gov.nia.entryappqueryws.webservice.PreCheckResp;

public interface PrecheckCompatUseCase {

    EntryCheckCompatResponse entryCheck(EntryCheckCompatRequest request) throws Exception;

    EntryCheckCompatResponse exitCheck(EntryCheckCompatRequest request) throws Exception;

    AccurateMatchCompatResponse accurateMatch(AccurateMatchCompatRequest request) throws Exception;

    AccurateMatchCompatResponse accMatchOut(AccMatchOutCompatRequest request) throws Exception;

    AccurateMatchCompatResponse fzMatchOut(FzMatchOutCompatRequest request) throws Exception;

    AccurateMatchCompatResponse fuzzyMatch(FuzzyMatchCompatRequest request) throws Exception;

    AccurateMatchCompatResponse txnNiaCheck(TxnNiaCheckCompatRequest request) throws Exception;

    PreCheckResp preCheck(PreCheckReq request) throws Exception;

    FuzzyMatchResp preFuzzyMatch(FuzzyMatchReq request) throws Exception;
}
