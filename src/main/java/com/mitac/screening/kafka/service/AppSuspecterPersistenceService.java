package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.RestrainCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.Locale;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;

/**
 * Writes AppSuspecter for blacklist hits and restrain matches, aligned with OnewayServEDI triggers.
 */
@Service
public class AppSuspecterPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppSuspecterPersistenceService.class);

    @Value("${screening.persistence.app-suspecter.enabled:true}")
    private boolean enabled;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Autowired
    private AppPassengerPermitRecordPersistenceService appPassengerPermitRecordPersistenceService;

    @Autowired
    private SqlAuditService sqlAuditService;

    public void insertAppSuspecterIfEligible(PassengerVersionedEvent event,
                                             EntryCheckCompatResponse gateResponse,
                                             AccurateMatchCompatResponse accurateMatchResponse,
                                             AccurateMatchCompatResponse accMatchOutResponse,
                                             AccurateMatchCompatResponse fzMatchOutResponse) {
        if (!enabled || event == null || gateResponse == null || isBlank(gateResponse.txn())) {
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            FlightRef flightRef = resolveFlightRef(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(flightRef.flightId())) {
                logger.warn("Skip AppSuspecter insert because FlightId not found for recordReference={}", event.getRecordReference());
                return;
            }

            String inOutTransit = isExit(event.getImmigrationType()) ? "5" : "1";
            LocalDateTime now = LocalDateTime.now();

            // 1) blacklist hit
            String blackResult = isBlackOrWhite(connection, event, "B");
            String blackSerial = extractPermitSerialNo(blackResult, "B");
            if (!isBlank(blackSerial)) {
                logger.info("Black-list hit for recordReference={}, blackSerialNo={}", event.getRecordReference(), blackSerial);
                appPassengerPermitRecordPersistenceService.insertAppPassengerPermitRecordIfEligible(
                        event,
                        "B",
                        inOutTransit,
                        blackSerial);
                insertBlacklistSuspecter(connection, event, flightRef, inOutTransit, blackSerial, now);
                logger.info("AppSuspecter inserted (blacklist): recordReference={}, serialNo={}", event.getRecordReference(), blackSerial);
            }

            // 2) entry accurate restrain
            if (!isExit(event.getImmigrationType())) {
                insertRestrainSuspecters(connection, event, flightRef, inOutTransit, accurateMatchResponse, false);
            }

            // 3) outbound restrain (AccMatchOut + FzMatchOut)
            if (isExit(event.getImmigrationType())) {
                insertRestrainSuspecters(connection, event, flightRef, inOutTransit, accMatchOutResponse, true);
                insertRestrainSuspecters(connection, event, flightRef, inOutTransit, fzMatchOutResponse, true);
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppSuspecter for recordReference={}", event.getRecordReference(), e);
            throw new ScreeningPersistenceException(
                    "Failed to insert AppSuspecter for recordReference=" + safe(event.getRecordReference()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private void insertBlacklistSuspecter(Connection connection,
                                          PassengerVersionedEvent event,
                                          FlightRef flightRef,
                                          String inOutTransit,
                                          String serialNo,
                                          LocalDateTime now) throws Exception {
        String sql = "insert into AppSuspecter ("
                + "FlightId, FlightNo, FlightDate, DocNumber, DocType, Birthday, InOutTransit, DepartLoc, ArriveLoc, "
                + "RecordReference, DeleteYN, AppPreInspectTime, AppPreInspectResult, TableId, MainTableKey, CreateDate, "
                + "InspectTime, EnglishName, Nationality, Gender"
                + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, flightRef.flightId());
            ps.setString(idx++, safe(event.getFlightNo()));
            ps.setString(idx++, safe(event.getFlightDate()));
            ps.setString(idx++, safe(event.getMainDocNo()));
            ps.setString(idx++, safe(event.getMainDocType()));
            ps.setString(idx++, safe(event.getDateOfBirth()));
            ps.setString(idx++, inOutTransit);
            ps.setString(idx++, safe(event.getDepartAirport()));
            ps.setString(idx++, safe(event.getArriveAirport()));
            ps.setString(idx++, safe(event.getRecordReference()));
            ps.setString(idx++, "N");
            ps.setTimestamp(idx++, Timestamp.valueOf(now));
            ps.setString(idx++, "T");
            ps.setInt(idx++, 51);
            bindLongOrNull(ps, idx++, parseLongOrNull(serialNo));
            ps.setTimestamp(idx++, Timestamp.valueOf(now));
            ps.setTimestamp(idx++, Timestamp.valueOf(now));
            ps.setString(idx++, normalizeBlacklistEnglishName(event.getPassengerEnName()));
            ps.setString(idx++, normalizeNationality(event.getNationality()));
            ps.setString(idx++, normalizeGenderForBlacklist(event.getGender()));

            sqlAuditService.capture(sql,
                    flightRef.flightId(), safe(event.getFlightNo()), safe(event.getFlightDate()),
                    safe(event.getMainDocNo()), safe(event.getMainDocType()), safe(event.getDateOfBirth()),
                    inOutTransit, safe(event.getDepartAirport()), safe(event.getArriveAirport()),
                    safe(event.getRecordReference()), "N", Timestamp.valueOf(now), "T",
                    51, parseLongOrNull(serialNo), Timestamp.valueOf(now), Timestamp.valueOf(now),
                    normalizeBlacklistEnglishName(event.getPassengerEnName()),
                    normalizeNationality(event.getNationality()),
                    normalizeGenderForBlacklist(event.getGender()));

            ps.executeUpdate();
        }
    }

    private void insertRestrainSuspecters(Connection connection,
                                          PassengerVersionedEvent event,
                                          FlightRef flightRef,
                                          String inOutTransit,
                                          AccurateMatchCompatResponse matchResponse,
                                          boolean outboundFlow) throws Exception {
        if (matchResponse == null || matchResponse.restrains() == null || matchResponse.restrains().isEmpty()) {
            return;
        }

        for (RestrainCompatResponse restrain : matchResponse.restrains()) {
            if (restrain == null) {
                continue;
            }
            LocalDateTime now = LocalDateTime.now();
            DealBinding dealBinding = outboundFlow
                    ? resolveExitDealBinding(restrain.deal())
                    : resolveEntryDealBinding(restrain.deal());
            String sql = buildRestrainInsertSql(dealBinding);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int idx = 1;
                String docNumber = resolveDocNumber(restrain);
                String nationality = resolveNationalityForSuspecter(connection, restrain.nation());
                ps.setString(idx++, flightRef.flightId());
                ps.setString(idx++, safe(event.getFlightNo()));
                ps.setString(idx++, safe(event.getFlightDate()));
                ps.setString(idx++, docNumber);
                ps.setString(idx++, safe(event.getMainDocType()));
                ps.setString(idx++, safe(restrain.birthDate()));
                ps.setString(idx++, inOutTransit);
                ps.setString(idx++, safe(event.getDepartAirport()));
                ps.setString(idx++, safe(event.getArriveAirport()));
                ps.setString(idx++, safe(event.getRecordReference()));
                ps.setString(idx++, "N");
                ps.setTimestamp(idx++, Timestamp.valueOf(now));
                ps.setString(idx++, "T");
                bindIntegerOrNull(ps, idx++, parseIntegerOrNull(restrain.tableId()));
                bindLongOrNull(ps, idx++, restrain.serialNo());
                ps.setTimestamp(idx++, Timestamp.valueOf(now));
                ps.setTimestamp(idx++, Timestamp.valueOf(now));
                ps.setString(idx++, safe(restrain.fileType()));
                ps.setString(idx++, safe(restrain.ctrlMark()));
                ps.setString(idx++, safe(restrain.eName()));
                ps.setString(idx++, nationality);
                ps.setString(idx++, safe(restrain.gender()));
                ps.setString(idx++, safe(restrain.cName()));
                ps.setString(idx++, safe(restrain.personId()));
                if (dealBinding.hasFirst()) {
                    ps.setString(idx++, dealBinding.firstValue());
                }
                if (dealBinding.hasSecond()) {
                    ps.setString(idx++, dealBinding.secondValue());
                }

                // Build params list for SQL audit
                java.util.List<Object> auditParams = new java.util.ArrayList<>();
                auditParams.add(flightRef.flightId()); auditParams.add(safe(event.getFlightNo()));
                auditParams.add(safe(event.getFlightDate())); auditParams.add(docNumber);
                auditParams.add(safe(event.getMainDocType())); auditParams.add(safe(restrain.birthDate()));
                auditParams.add(inOutTransit); auditParams.add(safe(event.getDepartAirport()));
                auditParams.add(safe(event.getArriveAirport())); auditParams.add(safe(event.getRecordReference()));
                auditParams.add("N"); auditParams.add(Timestamp.valueOf(now)); auditParams.add("T");
                auditParams.add(parseIntegerOrNull(restrain.tableId())); auditParams.add(restrain.serialNo());
                auditParams.add(Timestamp.valueOf(now)); auditParams.add(Timestamp.valueOf(now));
                auditParams.add(safe(restrain.fileType())); auditParams.add(safe(restrain.ctrlMark()));
                auditParams.add(safe(restrain.eName())); auditParams.add(nationality);
                auditParams.add(safe(restrain.gender())); auditParams.add(safe(restrain.cName()));
                auditParams.add(safe(restrain.personId()));
                if (dealBinding.hasFirst()) auditParams.add(dealBinding.firstValue());
                if (dealBinding.hasSecond()) auditParams.add(dealBinding.secondValue());
                sqlAuditService.capture(sql, auditParams.toArray());

                ps.executeUpdate();
            }
            logger.info("AppSuspecter inserted (restrain): recordReference={}, restrainCount={}, outbound={}",
                    event.getRecordReference(), matchResponse.restrains().size(), outboundFlow);
        }
    }

    private String buildRestrainInsertSql(DealBinding dealBinding) {
        StringBuilder sql = new StringBuilder("insert into AppSuspecter (")
                .append("FlightId, FlightNo, FlightDate, DocNumber, DocType, Birthday, InOutTransit, DepartLoc, ArriveLoc, ")
                .append("RecordReference, DeleteYN, AppPreInspectTime, AppPreInspectResult, TableId, MainTableKey, CreateDate, ")
                .append("InspectTime, FileType, CtrlMark, EnglishName, Nationality, Gender, ChineseName, PersonId");
        if (dealBinding.hasFirst()) {
            sql.append(", ").append(dealBinding.firstColumn());
        }
        if (dealBinding.hasSecond()) {
            sql.append(", ").append(dealBinding.secondColumn());
        }
        sql.append(") values (")
                .append("?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?");
        if (dealBinding.hasFirst()) {
            sql.append(", ?");
        }
        if (dealBinding.hasSecond()) {
            sql.append(", ?");
        }
        sql.append(")");
        return sql.toString();
    }

    private String resolveNationalityForSuspecter(Connection connection, Integer nationCode) {
        if (nationCode == null) {
            return "";
        }
        String sql = "select top 1 Description2 from code with (nolock) where Category = '15' and code = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, nationCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return safe(rs.getString("Description2"));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve nationality from code table, code={}", nationCode, e);
        }
        return String.valueOf(nationCode);
    }

    private String resolveDocNumber(RestrainCompatResponse restrain) {
        if (!isBlank(restrain.passportNo())) {
            return restrain.passportNo().trim();
        }
        return safe(restrain.foreignPassportNo());
    }

    private DealBinding resolveEntryDealBinding(String dealRaw) {
        String deal = safe(dealRaw);
        if (isBlank(deal)) {
            return DealBinding.none();
        }
        if (deal.length() == 3) {
            String[] split = deal.split(";", -1);
            return new DealBinding(
                    "EntryDisposeNo1",
                    split.length > 0 ? split[0] : "",
                    "EntryDisposeNo2",
                    split.length > 1 ? split[1] : "");
        }
        return new DealBinding("EntryDisposeNo1", deal.substring(0, 1), null, null);
    }

    private DealBinding resolveExitDealBinding(String dealRaw) {
        String deal = safe(dealRaw);
        if (isBlank(deal)) {
            return DealBinding.none();
        }
        String[] split = deal.split(";", -1);
        if (split.length == 4) {
            return new DealBinding("ExitDisposeNo1", split[2], "ExitDisposeNo2", split[3]);
        }
        if (split.length == 1) {
            return new DealBinding("ExitDisposeNo1", split[0], null, null);
        }
        if (split.length == 2) {
            return new DealBinding("ExitDisposeNo1", split[1], null, null);
        }
        if (split.length == 3) {
            return new DealBinding("ExitDisposeNo1", split[2], null, null);
        }
        return new DealBinding("ExitDisposeNo1", deal.substring(0, 1), null, null);
    }

    private Integer parseIntegerOrNull(String raw) {
        String value = safe(raw);
        if (isBlank(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            logger.warn("AppSuspecter.TableId is not numeric, value={}", raw);
            return null;
        }
    }

    private Long parseLongOrNull(String raw) {
        String value = safe(raw);
        if (isBlank(value)) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            logger.warn("AppSuspecter.MainTableKey is not numeric, value={}", raw);
            return null;
        }
    }

    private void bindIntegerOrNull(PreparedStatement ps, int index, Integer value) throws Exception {
        if (value == null) {
            ps.setNull(index, Types.NUMERIC);
            return;
        }
        ps.setInt(index, value);
    }

    private void bindLongOrNull(PreparedStatement ps, int index, Long value) throws Exception {
        if (value == null) {
            ps.setNull(index, Types.NUMERIC);
            return;
        }
        ps.setLong(index, value);
    }

    private FlightRef resolveFlightRef(Connection connection, String recordReference, String flightNo, String flightDate) {
        String sql = "select top 1 InOutRecordId, FlightId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? and FlightNo = ? and FlightDate = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(recordReference));
            ps.setString(2, safe(flightNo));
            ps.setString(3, safe(flightDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FlightRef(safe(rs.getString("InOutRecordId")), safe(rs.getString("FlightId")));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve FlightRef by recordReference+flight for recordReference={}", recordReference, e);
        }

        String fallbackSql = "select top 1 InOutRecordId, FlightId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(fallbackSql)) {
            ps.setString(1, safe(recordReference));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FlightRef(safe(rs.getString("InOutRecordId")), safe(rs.getString("FlightId")));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed fallback FlightRef lookup for recordReference={}", recordReference, e);
        }
        return new FlightRef("", "");
    }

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

    private String normalizeBlacklistEnglishName(String passengerEnName) {
        return safe(passengerEnName).replace("/", "").replaceAll("\\s+", "");
    }

    private String normalizeNationality(String nationality) {
        String n = safe(nationality).toUpperCase(Locale.ROOT);
        return "TWN".equals(n) ? "ROC" : n;
    }

    private String normalizeGenderForBlacklist(String gender) {
        String g = safe(gender).toUpperCase(Locale.ROOT);
        return "M".equals(g) ? "0" : "1";
    }

    private boolean isExit(String immigrationType) {
        String value = safe(immigrationType).toUpperCase(Locale.ROOT);
        return "2".equals(value) || value.contains("EXIT") || value.contains("OUT");
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record FlightRef(String inOutRecordId, String flightId) {
    }

    private record DealBinding(String firstColumn, String firstValue, String secondColumn, String secondValue) {

        static DealBinding none() {
            return new DealBinding(null, null, null, null);
        }

        boolean hasFirst() {
            return firstColumn != null && !firstColumn.trim().isEmpty();
        }

        boolean hasSecond() {
            return secondColumn != null && !secondColumn.trim().isEmpty();
        }
    }
}
