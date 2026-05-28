package com.mitac.screening.kafka.event;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Kafka inbound payload for topic apnr.passenger.versioned.iapi.
 */
public class PassengerVersionedEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("flightNo")
    private String flightNo;

    @JsonProperty("flightDate")
    private String flightDate;

    @JsonProperty("mainDocNo")
    private String mainDocNo;

    @JsonProperty("mainDocType")
    private String mainDocType;

    @JsonProperty("mainDocExpiryDate")
    private String mainDocExpiryDate;

    @JsonProperty("nationality")
    private String nationality;

    @JsonProperty("passengerEnName")
    private String passengerEnName;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("dateOfBirth")
    private String dateOfBirth;

    @JsonProperty("passengerType")
    private String passengerType;

    @JsonProperty("immigrationType")
    private String immigrationType;

    @JsonProperty("departAirport")
    private String departAirport;

    @JsonProperty("arriveAirport")
    private String arriveAirport;

    @JsonProperty("departTime")
    private String departTime;

    @JsonProperty("arriveTime")
    private String arriveTime;

    @JsonProperty("portNo")
    private String portNo;

    @JsonProperty("systemType")
    private String systemType;

    @JsonProperty("terminalId")
    private String terminalId;

    @JsonProperty("terminalIp")
    private String terminalIp;

    @JsonProperty("terminalTime")
    private String terminalTime;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("pnrRecord")
    private String pnrRecord;

    @JsonProperty("recordReference")
    private String recordReference;

    @JsonProperty("passengerChnName")
    private String passengerChnName;

    /**
     * PAXLST 封包信封參考值，由 iapi-ingestion 產生並傳遞，
     * 用於 CUSRES 回寫 UNE（group ref）/ UNZ（interchange ref）。
     * 對齊 OnewayServEDI NonGroup.UNEreply() / UNZreply() 邏輯。
     */
    @JsonProperty("paxlstGroupRef")
    private String paxlstGroupRef;

    @JsonProperty("paxlstInterchangeRef")
    private String paxlstInterchangeRef;

    public PassengerVersionedEvent() {}

    public PassengerVersionedEvent(String flightNo, String flightDate, String mainDocNo,
                                   String mainDocType, String mainDocExpiryDate, String nationality,
                                   String passengerEnName, String gender, String dateOfBirth,
                                   String passengerType, String immigrationType, String departAirport,
                                   String arriveAirport, String portNo, String systemType,
                                   String terminalId, String terminalIp, String terminalTime,
                                   String userId, String pnrRecord, String recordReference,
                                   String passengerChnName) {
        this.flightNo = flightNo;
        this.flightDate = flightDate;
        this.mainDocNo = mainDocNo;
        this.mainDocType = mainDocType;
        this.mainDocExpiryDate = mainDocExpiryDate;
        this.nationality = nationality;
        this.passengerEnName = passengerEnName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.passengerType = passengerType;
        this.immigrationType = immigrationType;
        this.departAirport = departAirport;
        this.arriveAirport = arriveAirport;
        this.portNo = portNo;
        this.systemType = systemType;
        this.terminalId = terminalId;
        this.terminalIp = terminalIp;
        this.terminalTime = terminalTime;
        this.userId = userId;
        this.pnrRecord = pnrRecord;
        this.recordReference = recordReference;
        this.passengerChnName = passengerChnName;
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

    public String getMainDocType() {
        return mainDocType;
    }

    public void setMainDocType(String mainDocType) {
        this.mainDocType = mainDocType;
    }

    public String getMainDocExpiryDate() {
        return mainDocExpiryDate;
    }

    public void setMainDocExpiryDate(String mainDocExpiryDate) {
        this.mainDocExpiryDate = mainDocExpiryDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getPassengerEnName() {
        return passengerEnName;
    }

    public void setPassengerEnName(String passengerEnName) {
        this.passengerEnName = passengerEnName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPassengerType() {
        return passengerType;
    }

    public void setPassengerType(String passengerType) {
        this.passengerType = passengerType;
    }

    public String getImmigrationType() {
        return immigrationType;
    }

    public void setImmigrationType(String immigrationType) {
        this.immigrationType = immigrationType;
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

    public String getPortNo() {
        return portNo;
    }

    public void setPortNo(String portNo) {
        this.portNo = portNo;
    }

    public String getSystemType() {
        return systemType;
    }

    public void setSystemType(String systemType) {
        this.systemType = systemType;
    }

    public String getTerminalId() {
        return terminalId;
    }

    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    public String getTerminalIp() {
        return terminalIp;
    }

    public void setTerminalIp(String terminalIp) {
        this.terminalIp = terminalIp;
    }

    public String getTerminalTime() {
        return terminalTime;
    }

    public void setTerminalTime(String terminalTime) {
        this.terminalTime = terminalTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPnrRecord() {
        return pnrRecord;
    }

    public void setPnrRecord(String pnrRecord) {
        this.pnrRecord = pnrRecord;
    }

    public String getRecordReference() {
        return recordReference;
    }

    public void setRecordReference(String recordReference) {
        this.recordReference = recordReference;
    }

    public String getPassengerChnName() {
        return passengerChnName;
    }

    public void setPassengerChnName(String passengerChnName) {
        this.passengerChnName = passengerChnName;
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
        return "PassengerVersionedEvent{" +
                "flightNo='" + flightNo + '\'' +
                ", flightDate='" + flightDate + '\'' +
                ", mainDocNo='" + mainDocNo + '\'' +
                ", mainDocType='" + mainDocType + '\'' +
                ", nationality='" + nationality + '\'' +
                ", gender='" + gender + '\'' +
                ", dateOfBirth='" + dateOfBirth + '\'' +
                ", passengerType='" + passengerType + '\'' +
                ", immigrationType='" + immigrationType + '\'' +
                ", recordReference='" + recordReference + '\'' +
                ", pnrRecord='" + pnrRecord + '\'' +
                '}';
    }
}
