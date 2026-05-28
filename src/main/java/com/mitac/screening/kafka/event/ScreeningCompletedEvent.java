package com.mitac.screening.kafka.event;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Kafka outbound payload for topic apnr.screening.complete.iapi.
 */
public class ScreeningCompletedEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("flightNo")
    private String flightNo;

    @JsonProperty("flightDate")
    private String flightDate;

    @JsonProperty("departAirport")
    private String departAirport;

    @JsonProperty("arriveAirport")
    private String arriveAirport;

    @JsonProperty("departTime")
    private String departTime;

    @JsonProperty("arriveTime")
    private String arriveTime;

    @JsonProperty("abo")
    private String abo;

    @JsonProperty("mainDocNo")
    private String mainDocNo;

    @JsonProperty("immigrationType")
    private String immigrationType;

    @JsonProperty("status")
    private String status;

    @JsonProperty("txn")
    private String txn;

    @JsonProperty("entryOrExitResponse")
    private EntryCheckCompatResponse entryOrExitResponse;

    @JsonProperty("accurateMatchResponse")
    private AccurateMatchCompatResponse accurateMatchResponse;

    @JsonProperty("accMatchOutResponse")
    private AccurateMatchCompatResponse accMatchOutResponse;

    @JsonProperty("fzMatchOutResponse")
    private AccurateMatchCompatResponse fzMatchOutResponse;

    @JsonProperty("errorMessage")
    private String errorMessage;

    @JsonProperty("whiteListHit")
    private boolean whiteListHit;

    /** Matched permit serialno from AppPassengerPermit (PermitType='W'). Null when no hit. */
    @JsonProperty("whiteListSerialNo")
    private String whiteListSerialNo;

    @JsonProperty("blackListHit")
    private boolean blackListHit;

    /** Matched permit serialno from AppPassengerPermit (PermitType='B'). Null when no hit. */
    @JsonProperty("blackListSerialNo")
    private String blackListSerialNo;

    @JsonProperty("completedAt")
    private LocalDateTime completedAt;

    /**
     * PAXLST 封包信封參考值，從 PassengerVersionedEvent 傳遞而來，
     * 用於 CUSRES 回寫 UNE（group ref）/ UNZ（interchange ref）。
     * 對齊 OnewayServEDI NonGroup.UNEreply() / UNZreply() 邏輯。
     */
    @JsonProperty("paxlstGroupRef")
    private String paxlstGroupRef;

    @JsonProperty("paxlstInterchangeRef")
    private String paxlstInterchangeRef;

    public ScreeningCompletedEvent() {}

    public ScreeningCompletedEvent(String eventId, String flightNo, String flightDate,
                                   String mainDocNo, String immigrationType, String status,
                                   String txn, EntryCheckCompatResponse entryOrExitResponse,
                                   AccurateMatchCompatResponse accurateMatchResponse,
                                   AccurateMatchCompatResponse accMatchOutResponse,
                                   AccurateMatchCompatResponse fzMatchOutResponse,
                                   String errorMessage,
                                   boolean whiteListHit,
                                   boolean blackListHit,
                                   LocalDateTime completedAt) {
        this.eventId = eventId;
        this.flightNo = flightNo;
        this.flightDate = flightDate;
        this.mainDocNo = mainDocNo;
        this.immigrationType = immigrationType;
        this.status = status;
        this.txn = txn;
        this.entryOrExitResponse = entryOrExitResponse;
        this.accurateMatchResponse = accurateMatchResponse;
        this.accMatchOutResponse = accMatchOutResponse;
        this.fzMatchOutResponse = fzMatchOutResponse;
        this.errorMessage = errorMessage;
        this.whiteListHit = whiteListHit;
        this.blackListHit = blackListHit;
        this.completedAt = completedAt;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getFlightNo() {
        return flightNo;
    }

    public void setFlightNo(String flightNo) {
        this.flightNo = flightNo;
    }

    public String getFlightDate() {
        return flightDate;
    }

    public void setFlightDate(String flightDate) {
        this.flightDate = flightDate;
    }

    public String getMainDocNo() {
        return mainDocNo;
    }

    public void setMainDocNo(String mainDocNo) {
        this.mainDocNo = mainDocNo;
    }

    public String getDepartAirport() {
        return departAirport;
    }

    public void setDepartAirport(String departAirport) {
        this.departAirport = departAirport;
    }

    public String getArriveAirport() {
        return arriveAirport;
    }

    public void setArriveAirport(String arriveAirport) {
        this.arriveAirport = arriveAirport;
    }

    public String getDepartTime() {
        return departTime;
    }

    public void setDepartTime(String departTime) {
        this.departTime = departTime;
    }

    public String getArriveTime() {
        return arriveTime;
    }

    public void setArriveTime(String arriveTime) {
        this.arriveTime = arriveTime;
    }

    public String getAbo() {
        return abo;
    }

    public void setAbo(String abo) {
        this.abo = abo;
    }

    public String getImmigrationType() {
        return immigrationType;
    }

    public void setImmigrationType(String immigrationType) {
        this.immigrationType = immigrationType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTxn() {
        return txn;
    }

    public void setTxn(String txn) {
        this.txn = txn;
    }

    public EntryCheckCompatResponse getEntryOrExitResponse() {
        return entryOrExitResponse;
    }

    public void setEntryOrExitResponse(EntryCheckCompatResponse entryOrExitResponse) {
        this.entryOrExitResponse = entryOrExitResponse;
    }

    public AccurateMatchCompatResponse getAccurateMatchResponse() {
        return accurateMatchResponse;
    }

    public void setAccurateMatchResponse(AccurateMatchCompatResponse accurateMatchResponse) {
        this.accurateMatchResponse = accurateMatchResponse;
    }

    public AccurateMatchCompatResponse getAccMatchOutResponse() {
        return accMatchOutResponse;
    }

    public void setAccMatchOutResponse(AccurateMatchCompatResponse accMatchOutResponse) {
        this.accMatchOutResponse = accMatchOutResponse;
    }

    public AccurateMatchCompatResponse getFzMatchOutResponse() {
        return fzMatchOutResponse;
    }

    public void setFzMatchOutResponse(AccurateMatchCompatResponse fzMatchOutResponse) {
        this.fzMatchOutResponse = fzMatchOutResponse;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isWhiteListHit() {
        return whiteListHit;
    }

    public void setWhiteListHit(boolean whiteListHit) {
        this.whiteListHit = whiteListHit;
    }

    public String getWhiteListSerialNo() {
        return whiteListSerialNo;
    }

    public void setWhiteListSerialNo(String whiteListSerialNo) {
        this.whiteListSerialNo = whiteListSerialNo;
        this.whiteListHit = (whiteListSerialNo != null && !whiteListSerialNo.trim().isEmpty());
    }

    public boolean isBlackListHit() {
        return blackListHit;
    }

    public void setBlackListHit(boolean blackListHit) {
        this.blackListHit = blackListHit;
    }

    public String getBlackListSerialNo() {
        return blackListSerialNo;
    }

    public void setBlackListSerialNo(String blackListSerialNo) {
        this.blackListSerialNo = blackListSerialNo;
        this.blackListHit = (blackListSerialNo != null && !blackListSerialNo.trim().isEmpty());
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getPaxlstGroupRef() {
        return paxlstGroupRef;
    }

    public void setPaxlstGroupRef(String paxlstGroupRef) {
        this.paxlstGroupRef = paxlstGroupRef;
    }

    public String getPaxlstInterchangeRef() {
        return paxlstInterchangeRef;
    }

    public void setPaxlstInterchangeRef(String paxlstInterchangeRef) {
        this.paxlstInterchangeRef = paxlstInterchangeRef;
    }

    @Override
    public String toString() {
        return "ScreeningCompletedEvent{" +
                "eventId='" + eventId + '\'' +
                ", flightNo='" + flightNo + '\'' +
                ", flightDate='" + flightDate + '\'' +
                ", departAirport='" + departAirport + '\'' +
                ", arriveAirport='" + arriveAirport + '\'' +
                ", departTime='" + departTime + '\'' +
                ", arriveTime='" + arriveTime + '\'' +
                ", abo='" + abo + '\'' +
                ", mainDocNo='" + mainDocNo + '\'' +
                ", status='" + status + '\'' +
                ", txn='" + txn + '\'' +
                ", whiteListHit=" + whiteListHit +
                ", whiteListSerialNo='" + whiteListSerialNo + '\'' +
                ", blackListHit=" + blackListHit +
                ", blackListSerialNo='" + blackListSerialNo + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", completedAt=" + completedAt +
                '}';
    }
}
