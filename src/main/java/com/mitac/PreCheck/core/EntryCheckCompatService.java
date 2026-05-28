package com.mitac.PreCheck.core;

import java.rmi.Remote;
import java.util.ArrayList;
import java.util.List;

import org.apache.axis.client.Stub;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.mitac.PreCheck.api.dto.AccMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatRequest;
import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatRequest;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.FuzzyMatchCompatRequest;
import com.mitac.PreCheck.api.dto.FzMatchOutCompatRequest;
import com.mitac.PreCheck.api.dto.MultiCitizenCompatResponse;
import com.mitac.PreCheck.api.dto.RestrainCompatResponse;
import com.mitac.PreCheck.api.dto.TxnNiaCheckCompatRequest;
import com.mitac.PreCheck.config.BaseUrlContextHolder;
import com.mitac.PreCheck.config.LegacyWsProperties;

import tw.gov.nia.entryappqueryws.webservice.AccMatchOutReq;
import tw.gov.nia.entryappqueryws.webservice.AccMatchOutResp;
import tw.gov.nia.entryappqueryws.webservice.AccMatchOutWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.AccMatchOutWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.AccurateMatchReq;
import tw.gov.nia.entryappqueryws.webservice.AccurateMatchResp;
import tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.EntryCheckReq;
import tw.gov.nia.entryappqueryws.webservice.EntryCheckResp;
import tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.ExitCheckReq;
import tw.gov.nia.entryappqueryws.webservice.ExitCheckResp;
import tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.FzMatchOutReq;
import tw.gov.nia.entryappqueryws.webservice.FzMatchOutResp;
import tw.gov.nia.entryappqueryws.webservice.FzMatchOutWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.FzMatchOutWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp;
import tw.gov.nia.entryappqueryws.webservice.RestrainResp;
import tw.gov.nia.entryappqueryws.webservice.TxnNiaCheckReq;
import tw.gov.nia.entryappqueryws.webservice.TxnNiaCheckWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.TxnNiaCheckWebService_ServiceLocator;

@Service
public class EntryCheckCompatService {

    private static final String DEFAULT_DOC_EXPIRY_DATE = "20991231";
    private static final Logger eventLogger = LoggerFactory.getLogger("eventLogger");

    private final LegacyWsProperties properties;

    public EntryCheckCompatService(LegacyWsProperties properties) {
        this.properties = properties;
    }

    public EntryCheckCompatResponse evaluate(EntryCheckCompatRequest request) throws Exception {
        EntryCheckReq req = buildReq(request);
        EntryCheckWebService_ServiceLocator locator = new EntryCheckWebService_ServiceLocator();
        locator.setEntryCheckWebServicePortEndpointAddress(resolveUrl(properties.getEntryCheckPath()));
        EntryCheckWebService_PortType port = locator.getEntryCheckWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            EntryCheckResp resp = port.entryCheckPerson(req);
            return new EntryCheckCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    resp.getApplicantType(),
                    resp.getChineseName(),
                    resp.getFirstReceiveNo(),
                    resp.getMainlandIdNo(),
                    resp.getOverseaIdNo(),
                    resp.getPassengerId(),
                    resp.getPersonId(),
                    resp.getResidentIdNo());
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    public EntryCheckCompatResponse evaluateExit(EntryCheckCompatRequest request) throws Exception {
        ExitCheckReq req = buildExitReq(request);
        ExitCheckWebService_ServiceLocator locator = new ExitCheckWebService_ServiceLocator();
        String endpointUrl = resolveUrl(properties.getExitCheckPath());
        eventLogger.info("precheck.exit-check.compat.remote.url endpoint={}", endpointUrl);
        locator.setExitCheckWebServicePortEndpointAddress(endpointUrl);
        ExitCheckWebService_PortType port = locator.getExitCheckWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            ExitCheckResp resp = port.exitCheckPerson(req);
            return new EntryCheckCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    resp.getApplicantType(),
                    resp.getChineseName(),
                    resp.getFirstReceiveNo(),
                    resp.getMainlandIdNo(),
                    resp.getOverseaIdNo(),
                    resp.getPassengerId(),
                    resp.getPersonId(),
                    resp.getResidentIdNo());
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    public AccurateMatchCompatResponse evaluateAccurate(AccurateMatchCompatRequest request) throws Exception {
        AccurateMatchReq req = new AccurateMatchReq();
        req.setBirthDate(normalizeDigits(request.birthDate()));
        req.setEnglishName(filterSpecialChars(request.englishName()));
        req.setGender(safe(request.gender()));
        req.setNation(safe(request.nation()));
        req.setPassportNo(removeWhitespace(request.passportNo()));
        req.setSystemType(blankToDefault(request.systemType(), "APP"));
        req.setTxn(safe(request.txn()));

        AccurateMatchWebService_ServiceLocator locator = new AccurateMatchWebService_ServiceLocator();
        locator.setAccurateMatchWebServicePortEndpointAddress(resolveUrl(properties.getAccurateMatchPath()));
        AccurateMatchWebService_PortType port = locator.getAccurateMatchWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            AccurateMatchResp resp = port.accurateMatch(req);
            return new AccurateMatchCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    mapRestrains(resp.getRestrains()),
                    mapMultiCitizens(resp.getMultiCitizens()));
        } catch (Exception ex) {
            if (isAccurateMatchRestrainTypeError(ex)) {
                throw new IllegalStateException(
                        "accurate-match 下游 restrains 型別錯誤: 請檢查下游 WS 回傳 restrains 是否為物件陣列 (" + rootMessage(ex) + ")",
                        ex);
            }
            throw ex;
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    public AccurateMatchCompatResponse evaluateAccMatchOut(AccMatchOutCompatRequest request) throws Exception {
        AccMatchOutReq req = new AccMatchOutReq();
        req.setBirthDate(normalizeDigits(request.birthDate()));
        req.setEnglishName(filterSpecialChars(request.englishName()));
        req.setGender(safe(request.gender()));
        req.setNation(safe(request.nation()));
        req.setPassportNo(removeWhitespace(request.passportNo()));
        req.setSystemType(blankToDefault(request.systemType(), "APP"));
        req.setTxn(safe(request.txn()));
        req.setChineseName(safe(request.chineseName()));
        req.setFirstReceiveNo(safe(request.firstReceiveNo()));
        req.setImmigrationType(blankToDefault(request.immigrationType(), "5"));
        req.setMainlandIdNo(safe(request.mainlandIdNo()));
        req.setOverseaIdNo(safe(request.overseaIdNo()));
        req.setPassengerId(safe(request.passengerId()));
        req.setPersonId(safe(request.personId()));
        req.setResidentIdNo(safe(request.residentIdNo()));

        AccMatchOutWebService_ServiceLocator locator = new AccMatchOutWebService_ServiceLocator();
        locator.setAccMatchOutWebServicePortEndpointAddress(resolveUrl(properties.getAccMatchOutPath()));
        AccMatchOutWebService_PortType port = locator.getAccMatchOutWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            AccMatchOutResp resp = port.accurateMatch(req);
            return new AccurateMatchCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    mapRestrains(resp.getRestrains()),
                    mapMultiCitizens(resp.getMultiCitizens()));
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    public AccurateMatchCompatResponse evaluateFzMatchOut(FzMatchOutCompatRequest request) throws Exception {
        FzMatchOutReq req = new FzMatchOutReq();
        req.setBirthDate(normalizeDigits(request.birthDate()));
        req.setEnglishName(filterSpecialChars(request.englishName()));
        req.setGender(safe(request.gender()));
        req.setNation(safe(request.nation()));
        req.setPassportNo(removeWhitespace(request.passportNo()));
        req.setSystemType(blankToDefault(request.systemType(), "APP"));
        req.setTxn(safe(request.txn()));
        req.setChineseName(safe(request.chineseName()));
        req.setFirstReceiveNo(safe(request.firstReceiveNo()));
        req.setImmigrationType(blankToDefault(request.immigrationType(), "5"));
        req.setMainlandIdNo(safe(request.mainlandIdNo()));
        req.setOverseaIdNo(safe(request.overseaIdNo()));
        req.setPassengerId(safe(request.passengerId()));
        req.setPersonId(safe(request.personId()));
        req.setResidentIdNo(safe(request.residentIdNo()));

        FzMatchOutWebService_ServiceLocator locator = new FzMatchOutWebService_ServiceLocator();
        locator.setFzMatchOutWebServicePortEndpointAddress(resolveUrl(properties.getFzMatchOutPath()));
        FzMatchOutWebService_PortType port = locator.getFzMatchOutWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            FzMatchOutResp resp = port.fuzzyMatch(req);
            return new AccurateMatchCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    mapRestrains(resp.getRestrains()),
                    mapMultiCitizens(resp.getMultiCitizens()));
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    public AccurateMatchCompatResponse evaluateFuzzyMatch(FuzzyMatchCompatRequest request) throws Exception {
        FuzzyMatchReq req = new FuzzyMatchReq();
        // Keep payload parity: APPApe already built the final FuzzyMatchReq fields.
        req.setBirthDate(safe(request.birthDate()));
        req.setEnglishName(safe(request.englishName()));
        req.setGender(safe(request.gender()));
        req.setNation(safe(request.nation()));
        req.setPassportNo(safe(request.passportNo()));
        req.setImmigrationType(safe(request.immigrationType()));
        req.setSystemType(safe(request.systemType()));
        req.setTxn(safe(request.txn()));

        FuzzyMatchWebService_ServiceLocator locator = new FuzzyMatchWebService_ServiceLocator();
        locator.setFuzzyMatchWebServicePortEndpointAddress(resolveUrl(properties.getFuzzyMatchPath()));
        FuzzyMatchWebService_PortType port = locator.getFuzzyMatchWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            FuzzyMatchResp resp = port.fuzzyMatch(req);
            return new AccurateMatchCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    mapRestrains(resp.getRestrains()),
                    null);
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    public AccurateMatchCompatResponse evaluateTxnNiaCheck(TxnNiaCheckCompatRequest request) throws Exception {
        TxnNiaCheckReq req = new TxnNiaCheckReq();
        // Keep payload parity: APPApe already built the final TxnNiaCheckReq fields.
        req.setDateOfBirth(safe(request.dateOfBirth()));
        req.setFlightDate(safe(request.flightDate()));
        req.setFlightNo(safe(request.flightNo()));
        req.setGender(parseIntegerStrict(request.gender(), "gender"));
        req.setImmigrateType(parseIntegerStrict(request.immigrateType(), "immigrateType"));
        req.setNationality(safe(request.nationality()));
        req.setPassengerChnName(safe(request.passengerChnName()));
        req.setPassengerEnName(safe(request.passengerEnName()));
        req.setPassportNo(safe(request.passportNo()));
        req.setPermitNo(safe(request.permitNo()));
        req.setPersonId(safe(request.personId()));
        req.setPortNo(safe(request.portNo()));
        req.setTxn(safe(request.txn()));

        TxnNiaCheckWebService_ServiceLocator locator = new TxnNiaCheckWebService_ServiceLocator();
        locator.setTxnNiaCheckWebServicePortEndpointAddress(resolveUrl(properties.getTxnNiaCheckPath()));
        TxnNiaCheckWebService_PortType port = locator.getTxnNiaCheckWebServicePort();
        configureTimeout(port);

        ClassLoader orig = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            FuzzyMatchResp resp = port.niaCheck(req);
            return new AccurateMatchCompatResponse(
                    resp.getRcode(),
                    resp.getResult(),
                    resp.getTxn(),
                    mapRestrains(resp.getRestrains()),
                    null);
        } finally {
            Thread.currentThread().setContextClassLoader(orig);
        }
    }

    private static List<RestrainCompatResponse> mapRestrains(RestrainResp[] restrains) {
        if (restrains == null) {
            return null;
        }
        List<RestrainCompatResponse> mapped = new ArrayList<>(restrains.length);
        for (RestrainResp item : restrains) {
            if (item == null) {
                continue;
            }
            mapped.add(new RestrainCompatResponse(
                    item.getBirthDate(),
                    item.getCtrlMark(),
                    item.getDeal(),
                    item.getDealChinese(),
                    item.getFileType(),
                    item.getForeignPassportNo(),
                    item.getGender(),
                    item.getNation(),
                    item.getPassportNo(),
                    item.getPermitNo(),
                    item.getPersonId(),
                    item.getSerialNo(),
                    item.getTableId(),
                    item.getCName(),
                    item.getEName()));
        }
        return mapped;
    }

    private static List<MultiCitizenCompatResponse> mapMultiCitizens(MultiCitizenResp[] multiCitizens) {
        if (multiCitizens == null) {
            return null;
        }
        List<MultiCitizenCompatResponse> mapped = new ArrayList<>(multiCitizens.length);
        for (MultiCitizenResp item : multiCitizens) {
            if (item == null) {
                continue;
            }
            mapped.add(new MultiCitizenCompatResponse(
                    item.getBirthDate(),
                    item.getChineseName(),
                    item.getEnglishName(),
                    item.getGender(),
                    item.getNation(),
                    item.getPassportNo(),
                    item.getPersonId(),
                    item.getSerialNo()));
        }
        return mapped;
    }

    private EntryCheckReq buildReq(EntryCheckCompatRequest request) {
        EntryCheckReq req = new EntryCheckReq();
        req.setFlightNo(safe(request.flightNo()));
        req.setFlightDate(normalizeDigits(request.flightDate()));
        req.setMainDocNo(removeWhitespace(request.mainDocNo()));
        req.setMainDocType(normalizeMainDocType(request.mainDocType()));
        req.setMainDocExpiryDate(normalizeMainDocExpiryDate(request.mainDocExpiryDate()));
        req.setNationality(normalizeNationality(request.nationality()));
        req.setPassengerEnName(filterSpecialChars(request.passengerEnName()));
        req.setGender(request.gender()); // Integer 直接帶入：0=M, 1=F, 2=X（與原版 SOAP EntryCheckReq.gender 型別相同）
        req.setDateOfBirth(normalizeDigits(request.dateOfBirth()));
        req.setPassengerType(request.passengerType()); // Integer 直接帶入：1=FL, 2=FM, 3=DDU, 4=DDT（與原版 SOAP EntryCheckReq.passengerType 型別相同）
        req.setImmigrationType(request.immigrationType());
        req.setDepartAirport(safe(request.departAirport()));
        req.setArriveAirport(safe(request.arriveAirport()));
        req.setPortNo(request.portNo() == null ? 1 : request.portNo());
        req.setSystemType(blankToDefault(request.systemType(), "APP"));
        req.setTerminalId(request.terminalId() == null ? "" : String.valueOf(request.terminalId()));
        req.setTerminalIp(safe(request.terminalIp()));
        req.setTerminalTime(normalizeDigits(request.terminalTime()));
        req.setUserId(safe(request.userId()));
        req.setPassengerChnName("");
        req.setPnrRecord(safe(request.pnrRecord()));
        return req;
    }

    private ExitCheckReq buildExitReq(EntryCheckCompatRequest request) {
        ExitCheckReq req = new ExitCheckReq();
        req.setFlightNo(safe(request.flightNo()));
        req.setFlightDate(normalizeDigits(request.flightDate()));
        req.setMainDocNo(removeWhitespace(request.mainDocNo()));
        req.setMainDocType(normalizeMainDocType(request.mainDocType()));
        req.setMainDocExpiryDate(normalizeMainDocExpiryDate(request.mainDocExpiryDate()));
        req.setNationality(normalizeNationality(request.nationality()));
        // Keep ExitCheck parity with legacy flow: APPServer already filtered this before calling PreCheck.
        req.setPassengerEnName(safe(request.passengerEnName()));
        req.setGender(request.gender()); // Integer 直接帶入：0=M, 1=F, 2=X（與原版 SOAP ExitCheckReq.gender 型別相同）
        req.setDateOfBirth(normalizeDigits(request.dateOfBirth()));
        req.setPassengerType(request.passengerType()); // Integer 直接帶入：1=FL, 2=FM, 3=DDU, 4=DDT（與原版 SOAP ExitCheckReq.passengerType 型別相同）
        req.setImmigrationType(request.immigrationType());
        req.setDepartAirport(request.departAirport());
        req.setArriveAirport(request.arriveAirport());
        if (request.portNo() != null) {
            req.setPortNo(request.portNo());
        }
        req.setSystemType(request.systemType());
        req.setTerminalId(request.terminalId() == null ? "" : String.valueOf(request.terminalId()));
        req.setTerminalIp(request.terminalIp());
        req.setTerminalTime(normalizeDigits(request.terminalTime()));
        req.setUserId(request.userId());
        req.setPassengerChnName("");
        req.setPnrRecord(request.pnrRecord());
        return req;
    }

    private void configureTimeout(Remote port) {
        if (port instanceof Stub stub && properties.getTimeoutMs() > 0) {
            stub.setTimeout(properties.getTimeoutMs());
        }
    }

    private String resolveUrl(String path) {
        // BaseUrlContextHolder is set by BaseUrlOverrideFilter when X-Base-Url-Key=2 header is present.
        // Background service calls (APPServer) never send this header → always use base-url (production).
        String baseUrl = BaseUrlContextHolder.get();
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = properties.getBaseUrl();
        }
        if (baseUrl == null || baseUrl.isBlank()
                || path == null || path.isBlank()) {
            throw new IllegalStateException("legacy.ws base/path is not configured");
        }
        return baseUrl + path;
    }

    static int genderToInt(String gender) {
        if ("F".equalsIgnoreCase(gender)) return 1;
        if ("M".equalsIgnoreCase(gender)) return 0;
        return 2;
    }

    static String filterSpecialChars(String value) {
        if (value == null) return "";
        return value.replaceAll("[`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】'；：\"。，、？\\-]", "").trim();
    }

    private static String normalizeMainDocType(String mainDocType) {
        return "T".equalsIgnoreCase(mainDocType) ? "P" : safe(mainDocType);
    }

    private static String normalizeMainDocExpiryDate(String mainDocExpiryDate) {
        String normalized = normalizeDigits(mainDocExpiryDate);
        return normalized.isBlank() ? DEFAULT_DOC_EXPIRY_DATE : normalized;
    }

    private static String normalizeNationality(String nationality) {
        return "TWN".equalsIgnoreCase(nationality) ? "ROC" : safe(nationality);
    }

    private static String blankToDefault(String value, String defaultValue) {
        String normalized = safe(value);
        return normalized.isBlank() ? defaultValue : normalized;
    }

    private static String normalizeDigits(String value) {
        return safe(value).replaceAll("\\D", "");
    }

    private static String removeWhitespace(String value) {
        return safe(value).replaceAll("\\s", "");
    }

    private static Integer parseIntegerStrict(String value, String fieldName) {
        String normalized = safe(value);
        if (normalized.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(normalized);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer for " + fieldName + ": " + normalized, ex);
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static boolean isAccurateMatchRestrainTypeError(Throwable ex) {
        for (Throwable current = ex; current != null; current = current.getCause()) {
            String message = current.getMessage();
            if (message == null) {
                continue;
            }
            if (message.contains("cannot be cast to class tw.gov.nia.entryappqueryws.model.Restrain")
                    || message.contains("cannot be cast to class tw.gov.nia.entryappqueryws.webservice.RestrainResp")) {
                return true;
            }
        }
        return false;
    }

    private static String rootMessage(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return root.getMessage() == null ? ex.toString() : root.getMessage();
    }
}