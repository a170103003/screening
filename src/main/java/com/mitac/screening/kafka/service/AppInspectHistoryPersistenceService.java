package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.RestrainCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;

/**
 * Writes AppInspectHistory using a txn-gated flow after Entry/Exit check succeeds.
 */
@Service
public class AppInspectHistoryPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppInspectHistoryPersistenceService.class);
    private static final DateTimeFormatter INSPECT_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.ROOT);

    @Value("${screening.persistence.app-inspect-history.enabled:true}")
    private boolean enabled;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Autowired
    private AppPassengerPermitRecordPersistenceService appPassengerPermitRecordPersistenceService;

    @Autowired
    private SqlAuditService sqlAuditService;

    /**
     * @param inspectStart1 Timestamp captured just before calling entryCheck (Oneway: inspectStart1 = new Date() before EntryCheckWebService call).
     * @param inspectEnd1 Timestamp captured just after entryCheck completes (Oneway: inspectEnd1 = new Date() after EntryCheckWebService call).
     *                    Both only used for entry flow; pass null for exit flow.
     */
    public void insertAppInspectHistoryIfEligible(PassengerVersionedEvent event,
                                                  EntryCheckCompatResponse gateResponse,
                                                  AccurateMatchCompatResponse accurateMatchResponse,
                                                  AccurateMatchCompatResponse accMatchOutResponse,
                                                  AccurateMatchCompatResponse fzMatchOutResponse,
                                                  LocalDateTime inspectStart1,
                                                  LocalDateTime inspectEnd1) {
        if (!enabled || gateResponse == null || isBlank(gateResponse.txn())) {
            return;
        }
        if (event == null || isBlank(event.getRecordReference()) || isBlank(event.getFlightNo()) || isBlank(event.getFlightDate())) {
            logger.warn("Skip AppInspectHistory insert because required key fields are missing");
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            if (alreadyExists(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate())) {
                logger.info("Skip AppInspectHistory duplicate for recordReference={}, flightNo={}, flightDate={}",
                        event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
                return;
            }

            String inOutRecordId = resolveInOutRecordId(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(inOutRecordId)) {
                logger.warn("Skip AppInspectHistory insert because InOutRecordId not found for recordReference={}",
                        event.getRecordReference());
                return;
            }

            String itineraryId = resolveItineraryId(connection, inOutRecordId);
            int isSuspect = deriveIsSuspect(event, accurateMatchResponse, accMatchOutResponse, fzMatchOutResponse);
            String inspectMsgId = deriveInspectMsgId(event, accurateMatchResponse, accMatchOutResponse, fzMatchOutResponse);
            String inspectResult = firstNonBlank(gateResponse.result(), inspectMsgId, "00");
            LocalDateTime flightDateTime = resolveFlightDateTime(connection, event);

            // InInspectResult1/StartDateTime1/EndDateTime1: same rule as Oneway –
            // entryCheckRespRcode is populated only from EntryCheckResp (entry flow).
            // For exit, Oneway never writes these columns because entryCheckRespRcode stays blank.
            boolean isEntryFlow = !isExit(event == null ? null : event.getImmigrationType());
            boolean hasGateRcode = isEntryFlow && !isBlank(gateResponse.rcode());
            String whiteResult = isEntryFlow ? isBlackOrWhite(connection, event, "W") : "false$$$N";
            String whiteSerialNo = extractPermitSerialNo(whiteResult, "W");
            boolean hasWhiteResult = !isBlank(whiteSerialNo);

            String cols = "HistoryId, InOutRecordId, IsSuspect, InspectMsgId, InspectTime, FlightNo, "
                    + "PersonId, ItineraryId, FlightDate, IsTimeOut, IsException, SpentTime, RecordReference, InspectResult";
            String placeholders = "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?";
            if (flightDateTime != null) {
                cols += ", FlightDateTime";
                placeholders += ", ?";
            }
            if (hasGateRcode) {
                cols += ", InInspectResult1, InInspectStartDateTime1, InInspectEndDateTime1";
                placeholders += ", ?, ?, ?";
            }
            if (hasWhiteResult) {
                cols += ", InWhiteResult";
                placeholders += ", ?";
            }

            String insertSql = "insert into AppInspectHistory (" + cols + ") values (" + placeholders + ")";

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                int idx = 1;
                ps.setString(idx++, newHistoryId());
                ps.setString(idx++, inOutRecordId);
                ps.setInt(idx++, isSuspect);
                ps.setString(idx++, inspectMsgId);
                ps.setString(idx++, INSPECT_TIME.format(LocalDateTime.now()));
                ps.setString(idx++, safe(event.getFlightNo()));
                ps.setString(idx++, safe(gateResponse.personId()));
                ps.setString(idx++, safe(itineraryId));
                ps.setString(idx++, safe(event.getFlightDate()));
                ps.setInt(idx++, 0);  // IsTimeOut  – not tracked in Kafka flow
                ps.setInt(idx++, 0);  // IsException – not tracked in Kafka flow
                ps.setInt(idx++, 0);  // SpentTime (int, DB int) – not tracked; fixed from setLong
                ps.setString(idx++, safe(event.getRecordReference()));
                ps.setString(idx++, inspectResult);
                if (flightDateTime != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(flightDateTime));
                }
                if (hasGateRcode) {
                    // InInspectResult1 = gateResponse.result (Oneway: entryCheckResp.getResult())
                    String gateResult = safe(gateResponse.result());
                    ps.setString(idx++, gateResult.isEmpty() ? null : gateResult);
                    // InInspectStartDateTime1: system time just before entryCheck call (Oneway behavior)
                    if (inspectStart1 != null) {
                        ps.setTimestamp(idx++, Timestamp.valueOf(inspectStart1));
                    } else {
                        ps.setNull(idx++, java.sql.Types.TIMESTAMP);
                    }
                    // InInspectEndDateTime1: system time just after entryCheck call completes (Oneway behavior)
                    if (inspectEnd1 != null) {
                        ps.setTimestamp(idx++, Timestamp.valueOf(inspectEnd1));
                    } else {
                        ps.setNull(idx++, java.sql.Types.TIMESTAMP);
                    }
                }
                if (hasWhiteResult) {
                    ps.setString(idx++, whiteSerialNo);
                }
                sqlAuditService.capture(insertSql,
                        newHistoryId(), inOutRecordId, isSuspect, inspectMsgId,
                        INSPECT_TIME.format(LocalDateTime.now()), safe(event.getFlightNo()),
                        safe(gateResponse.personId()), safe(itineraryId),
                        safe(event.getFlightDate()), 0, 0, 0,
                        safe(event.getRecordReference()), inspectResult);
                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppInspectHistory insert affected {} rows for txn={}", affected, gateResponse.txn());
                } else {
                    logger.info("AppInspectHistory inserted: recordReference={}, txn={}, isSuspect={}, inOutRecordId={}",
                            event.getRecordReference(), gateResponse.txn(), isSuspect, inOutRecordId);
                }
            }

            if (hasWhiteResult) {
                appPassengerPermitRecordPersistenceService.insertAppPassengerPermitRecordIfEligible(
                        event,
                        "W",
                        isEntryFlow ? "1" : "5",
                        whiteSerialNo);
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppInspectHistory for txn={}", gateResponse.txn(), e);
            throw new ScreeningPersistenceException("Failed to insert AppInspectHistory for txn=" + safe(gateResponse.txn()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private boolean alreadyExists(Connection connection, String recordReference, String flightNo, String flightDate) throws Exception {
        String sql = "select top 1 RecordReference from AppInspectHistory with (nolock) "
                + "where RecordReference = ? and FlightNo = ? and FlightDate = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(recordReference));
            ps.setString(2, safe(flightNo));
            ps.setString(3, safe(flightDate));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String resolveInOutRecordId(Connection connection, String recordReference, String flightNo, String flightDate) {
        String sql = "select top 1 InOutRecordId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? and FlightNo = ? and FlightDate = ? "
                + "order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(recordReference));
            ps.setString(2, safe(flightNo));
            ps.setString(3, safe(flightDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return safe(rs.getString("InOutRecordId"));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve InOutRecordId for recordReference={}", recordReference, e);
        }

        String fallbackSql = "select top 1 InOutRecordId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(fallbackSql)) {
            ps.setString(1, safe(recordReference));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return safe(rs.getString("InOutRecordId"));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed fallback InOutRecordId lookup for recordReference={}", recordReference, e);
        }
        return "";
    }

    private String resolveItineraryId(Connection connection, String inOutRecordId) {
        if (isBlank(inOutRecordId)) {
            return "";
        }
        String sql = "select top 1 ItineraryId from AppItinerary with (nolock) "
                + "where InOutRecordId = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(inOutRecordId));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return safe(rs.getString("ItineraryId"));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve ItineraryId for InOutRecordId={}", inOutRecordId, e);
        }
        return "";
    }

    /**
     * Align with eappapi EDI DTM usage:
     * - DTM+189 uses depart time
     * - DTM+232 uses arrive time
     * For AppInspectHistory.FlightDateTime we choose depart for exit and arrive for entry.
     */
    private LocalDateTime resolveFlightDateTime(Connection connection, PassengerVersionedEvent event) {
        if (event == null || isBlank(event.getFlightNo()) || isBlank(event.getFlightDate())) {
            return null;
        }
        LocalDate flightDay;
        try {
            flightDay = LocalDate.parse(safe(event.getFlightDate()), DateTimeFormatter.BASIC_ISO_DATE);
        } catch (Exception e) {
            logger.warn("Invalid flightDate format for FlightDateTime lookup: {}", event.getFlightDate());
            return null;
        }

        String sql = "select top 1 ScheduleDepartTime, ScheduleArriveTime from ApsFlightScheduleMaintain with (nolock) "
                + "where FlightNo = ? and FlightDate >= ? and FlightDate < ? order by FlightDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(event.getFlightNo()));
            ps.setTimestamp(2, Timestamp.valueOf(flightDay.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(flightDay.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean exit = isExit(event.getImmigrationType());
                    Timestamp primary = exit ? rs.getTimestamp("ScheduleDepartTime") : rs.getTimestamp("ScheduleArriveTime");
                    Timestamp fallback = exit ? rs.getTimestamp("ScheduleArriveTime") : rs.getTimestamp("ScheduleDepartTime");
                    Timestamp chosen = primary != null ? primary : fallback;
                    return chosen == null ? null : chosen.toLocalDateTime();
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve FlightDateTime for flightNo={}, flightDate={}",
                    event.getFlightNo(), event.getFlightDate(), e);
        }
        return null;
    }

    /**
     * Ported from APPServer original SingleApe.isBlackOrWhite().
     * Return format stays compatible with legacy code: true$$$W|serialNo / false$$$N.
     */
    private String isBlackOrWhite(Connection connection, PassengerVersionedEvent event, String listType) {
        try {
            if (connection == null || event == null || isBlank(listType)) {
                return "false$$$N";
            }
            String flightDate = safe(event.getFlightDate());
            String passportNo = safe(event.getMainDocNo());
            String passengerName = safe(event.getPassengerEnName());
            String birthDate = safe(event.getDateOfBirth());
            String gender = safe(event.getGender());
            String nationality = safe(event.getNationality());
            if (isBlank(flightDate) || isBlank(passportNo) || isBlank(passengerName)
                    || isBlank(birthDate) || isBlank(gender) || isBlank(nationality)) {
                return "false$$$N";
            }

            String sql = "select top 1 serialno from AppPassengerPermit with (nolock) "
                    + "where ExpireDateStart <= ? and ExpireDateEnd > ? and PermitType = ? "
                    + "and (PassportNo = ? or OthPassportNo = ? or OthForeignPassportNo = ?) "
                    + "and (dbo.GET_ENNAME_DELCHAR_SORT(Name) = dbo.GET_ENNAME_DELCHAR_SORT(?) "
                    + "or dbo.GET_ENNAME_DELCHAR_SORT(OthNameA) = dbo.GET_ENNAME_DELCHAR_SORT(?) "
                    + "or dbo.GET_ENNAME_DELCHAR_SORT(OthNameB) = dbo.GET_ENNAME_DELCHAR_SORT(?)) "
                    + "and (DateOfBirth = ? or OthBirthDateA = ? or OthBirthDateB = ?) "
                    + "and Gender = ? and (Nationality = ? or OtherNationality = ?) and DeleteYN = 'N'";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, flightDate);
                ps.setString(2, flightDate);
                ps.setString(3, listType);
                ps.setString(4, passportNo);
                ps.setString(5, passportNo);
                ps.setString(6, passportNo);
                ps.setString(7, passengerName);
                ps.setString(8, passengerName);
                ps.setString(9, passengerName);
                ps.setString(10, birthDate);
                ps.setString(11, birthDate);
                ps.setString(12, birthDate);
                ps.setString(13, gender);
                ps.setString(14, nationality);
                ps.setString(15, nationality);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String serialNo = safe(rs.getString("serialno"));
                        if (!isBlank(serialNo)) {
                            return "true$$$" + listType + "|" + serialNo;
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("isBlackOrWhite lookup failed for recordReference={}, listType={}",
                    event == null ? "" : event.getRecordReference(), listType, e);
        }
        return "false$$$N";
    }

    private String extractPermitSerialNo(String result, String expectedType) {
        String value = safe(result);
        String prefix = "true$$$" + safe(expectedType) + "|";
        if (!value.startsWith(prefix)) {
            return "";
        }
        return value.substring(prefix.length()).trim();
    }

    private int deriveIsSuspect(PassengerVersionedEvent event,
                                AccurateMatchCompatResponse accurateMatchResponse,
                                AccurateMatchCompatResponse accMatchOutResponse,
                                AccurateMatchCompatResponse fzMatchOutResponse) {
        if (isExit(event == null ? null : event.getImmigrationType())) {
            if (hasRestrains(accMatchOutResponse) || hasRestrains(fzMatchOutResponse)) {
                return 1;
            }
        } else if (hasRestrains(accurateMatchResponse)) {
            return 1;
        }
        return "00".equals(deriveInspectMsgId(event, accurateMatchResponse, accMatchOutResponse, fzMatchOutResponse)) ? 0 : 1;
    }

    private String deriveInspectMsgId(PassengerVersionedEvent event,
                                      AccurateMatchCompatResponse accurateMatchResponse,
                                      AccurateMatchCompatResponse accMatchOutResponse,
                                      AccurateMatchCompatResponse fzMatchOutResponse) {
        if (isExit(event == null ? null : event.getImmigrationType())) {
            String restrainMsgId = deriveInspectMsgIdFromRestrains(accMatchOutResponse, fzMatchOutResponse);
            if (!isBlank(restrainMsgId)) {
                return restrainMsgId;
            }
            return firstNonBlank(respCode(accMatchOutResponse), respCode(fzMatchOutResponse), "00");
        }
        String restrainMsgId = deriveInspectMsgIdFromRestrains(accurateMatchResponse);
        if (!isBlank(restrainMsgId)) {
            return restrainMsgId;
        }
        return firstNonBlank(respCode(accurateMatchResponse), "00");
    }

    private String deriveInspectMsgIdFromRestrains(AccurateMatchCompatResponse... responses) {
        boolean hasAnyRestrain = false;
        for (AccurateMatchCompatResponse response : responses) {
            if (response == null || response.restrains() == null) {
                continue;
            }
            for (RestrainCompatResponse restrain : response.restrains()) {
                if (restrain == null) {
                    continue;
                }
                hasAnyRestrain = true;
                if (!isLegacyInspectMsg22Rule(restrain)) {
                    return "99";
                }
            }
        }
        if (!hasAnyRestrain) {
            return "";
        }
        return "22";
    }

    // Keep legacy Oneway behavior: tableId 6(E/N or 6/E), 47, 56 should map to InspectMsgId=22.
    private boolean isLegacyInspectMsg22Rule(RestrainCompatResponse restrain) {
        String tableId = safe(restrain.tableId());
        if ("47".equals(tableId) || "56".equals(tableId)) {
            return true;
        }
        if (!"6".equals(tableId)) {
            return false;
        }
        String fileType = safe(restrain.fileType()).toUpperCase(Locale.ROOT);
        String ctrlMark = safe(restrain.ctrlMark()).toUpperCase(Locale.ROOT);
        return ("E".equals(fileType) && "N".equals(ctrlMark))
                || ("6".equals(fileType) && "E".equals(ctrlMark));
    }

    private String respCode(AccurateMatchCompatResponse response) {
        return response == null ? "" : safe(response.rcode());
    }

    private boolean hasRestrains(AccurateMatchCompatResponse response) {
        if (response == null) {
            return false;
        }
        List<RestrainCompatResponse> restrains = response.restrains();
        return restrains != null && !restrains.isEmpty();
    }

    private boolean isExit(String immigrationType) {
        String value = safe(immigrationType).toUpperCase(Locale.ROOT);
        return "2".equals(value) || value.contains("EXIT") || value.contains("OUT");
    }

    private String newHistoryId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String firstNonBlank(String... candidates) {
        if (candidates == null) {
            return "";
        }
        for (String candidate : candidates) {
            if (!isBlank(candidate)) {
                return candidate.trim();
            }
        }
        return "";
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}