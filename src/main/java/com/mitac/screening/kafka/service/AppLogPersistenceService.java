package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
 * Writes AppLog on gate-check success, aligned to OnewayServEDI saveRecord fields.
 */
@Service
public class AppLogPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppLogPersistenceService.class);
    private static final DateTimeFormatter TS14 = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Autowired
    private SqlAuditService sqlAuditService;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Value("${screening.persistence.app-log.enabled:true}")
    private boolean enabled;

    public void insertAppLogAfterGateCheck(PassengerVersionedEvent event,
                                           EntryCheckCompatResponse gateResponse,
                                           String ediType) {
        if (!enabled || event == null || gateResponse == null || isBlank(gateResponse.txn())) {
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            InOutRecordRef ref = resolveInOutRecordRef(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(ref.inOutRecordId())) {
                logger.warn("Skip AppLog insert because InOutRecordId not found for recordReference={}",
                        event.getRecordReference());
                return;
            }

            FlightScheduleInfo schedule = resolveFlightSchedule(connection, event.getFlightNo(), event.getFlightDate());
            ParsedName parsedName = parsePassengerEnName(event.getPassengerEnName());
            LocalDateTime now = LocalDateTime.now();

            String sql = "insert AppLog ("
                    + "LogId, CreateDate, FlightId, FlightNo, FlightDate, AirlineName, DepartLoc, DepartTime, ArriveLoc, ArriveTime, "
                    + "RecordReference, LastName, FirstName, MiddleName, Birthday, Gender, Nationality, MainDocIssuePlace, "
                    + "DocNumber, DocType, ExpireDate, InspectMsgId, EDIType, NotInDB, NotSend, EdiHashValue"
                    + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int idx = 1;
                ps.setString(idx++, newLogId());
                ps.setTimestamp(idx++, Timestamp.valueOf(now));
                ps.setString(idx++, safe(ref.flightId()));
                ps.setString(idx++, safe(event.getFlightNo()));
                ps.setString(idx++, safe(event.getFlightDate()));
                ps.setString(idx++, ""); // AirlineName: not present in screening payload
                ps.setString(idx++, safe(event.getDepartAirport()));
                ps.setString(idx++, formatTs14(schedule.departTime()));
                ps.setString(idx++, safe(event.getArriveAirport()));
                ps.setString(idx++, formatTs14(schedule.arriveTime()));
                ps.setString(idx++, safe(event.getRecordReference()));
                ps.setString(idx++, safe(parsedName.lastName()));
                ps.setString(idx++, safe(parsedName.firstName()));
                ps.setString(idx++, safe(parsedName.middleName()));
                ps.setString(idx++, safe(event.getDateOfBirth()));
                ps.setString(idx++, safe(event.getGender()));
                ps.setString(idx++, safe(event.getNationality()));
                ps.setString(idx++, ""); // MainDocIssuePlace: not present in screening payload
                ps.setString(idx++, safe(event.getMainDocNo()));
                ps.setString(idx++, safe(event.getMainDocType()));
                ps.setString(idx++, safe(event.getMainDocExpiryDate()));
                ps.setString(idx++, firstNonBlank(gateResponse.result(), gateResponse.rcode(), "00"));
                ps.setString(idx++, safe(ediType));
                ps.setString(idx++, "");
                ps.setString(idx++, "");
                ps.setInt(idx++, logHash(event, gateResponse, ediType));

                sqlAuditService.capture(sql,
                        newLogId(), Timestamp.valueOf(now), safe(ref.flightId()),
                        safe(event.getFlightNo()), safe(event.getFlightDate()), "",
                        safe(event.getDepartAirport()), formatTs14(schedule.departTime()),
                        safe(event.getArriveAirport()), formatTs14(schedule.arriveTime()),
                        safe(event.getRecordReference()), safe(parsedName.lastName()),
                        safe(parsedName.firstName()), safe(parsedName.middleName()),
                        safe(event.getDateOfBirth()), safe(event.getGender()),
                        safe(event.getNationality()), "",
                        safe(event.getMainDocNo()), safe(event.getMainDocType()),
                        safe(event.getMainDocExpiryDate()),
                        firstNonBlank(gateResponse.result(), gateResponse.rcode(), "00"),
                        safe(ediType), "", "", logHash(event, gateResponse, ediType));

                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppLog insert affected {} rows for txn={}", affected, gateResponse.txn());
                } else {
                    logger.info("AppLog inserted: recordReference={}, txn={}, flightNo={}, mainDocNo={}",
                            event.getRecordReference(), gateResponse.txn(), event.getFlightNo(), event.getMainDocNo());
                }
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppLog for txn={}", gateResponse.txn(), e);
            throw new ScreeningPersistenceException("Failed to insert AppLog for txn=" + gateResponse.txn(), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private InOutRecordRef resolveInOutRecordRef(Connection connection, String recordReference, String flightNo, String flightDate) {
        String sql = "select top 1 InOutRecordId, FlightId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? and FlightNo = ? and FlightDate = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(recordReference));
            ps.setString(2, safe(flightNo));
            ps.setString(3, safe(flightDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new InOutRecordRef(safe(rs.getString("InOutRecordId")), safe(rs.getString("FlightId")));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve InOutRecordId/FlightId for recordReference={}", recordReference, e);
        }

        String fallbackSql = "select top 1 InOutRecordId, FlightId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(fallbackSql)) {
            ps.setString(1, safe(recordReference));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new InOutRecordRef(safe(rs.getString("InOutRecordId")), safe(rs.getString("FlightId")));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed fallback InOutRecordId/FlightId lookup for recordReference={}", recordReference, e);
        }
        return new InOutRecordRef("", "");
    }

    private FlightScheduleInfo resolveFlightSchedule(Connection connection, String flightNo, String flightDate) {
        if (isBlank(flightNo) || isBlank(flightDate)) {
            return new FlightScheduleInfo(null, null);
        }
        LocalDate date;
        try {
            date = LocalDate.parse(safe(flightDate), DateTimeFormatter.BASIC_ISO_DATE);
        } catch (Exception e) {
            return new FlightScheduleInfo(null, null);
        }

        String sql = "select top 1 ScheduleDepartTime, ScheduleArriveTime from ApsFlightScheduleMaintain with (nolock) "
                + "where FlightNo = ? and FlightDate >= ? and FlightDate < ? order by FlightDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(flightNo));
            ps.setTimestamp(2, Timestamp.valueOf(date.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp depart = rs.getTimestamp("ScheduleDepartTime");
                    Timestamp arrive = rs.getTimestamp("ScheduleArriveTime");
                    return new FlightScheduleInfo(
                            depart == null ? null : depart.toLocalDateTime(),
                            arrive == null ? null : arrive.toLocalDateTime());
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve schedule times for flightNo={}, flightDate={}", flightNo, flightDate, e);
        }
        return new FlightScheduleInfo(null, null);
    }

    private ParsedName parsePassengerEnName(String passengerEnName) {
        String raw = safe(passengerEnName);
        if (isBlank(raw)) {
            return new ParsedName("", "", "");
        }
        int slash = raw.indexOf('/');
        if (slash < 0) {
            return new ParsedName("", raw, "");
        }
        String last = raw.substring(0, slash).trim();
        String given = raw.substring(slash + 1).trim();
        if (isBlank(given)) {
            return new ParsedName(last, "", "");
        }
        String[] parts = given.split("\\s+");
        String first = parts[0];
        if (parts.length == 1) {
            return new ParsedName(last, first, "");
        }
        StringBuilder middle = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].isEmpty()) {
                continue;
            }
            if (middle.length() > 0) {
                middle.append(' ');
            }
            middle.append(parts[i]);
        }
        return new ParsedName(last, first, middle.toString());
    }

    private String formatTs14(LocalDateTime dt) {
        return dt == null ? "" : TS14.format(dt);
    }

    private int logHash(PassengerVersionedEvent event, EntryCheckCompatResponse gateResponse, String ediType) {
        String source = safe(event.getRecordReference()) + "|"
                + safe(event.getFlightNo()) + "|"
                + safe(event.getMainDocNo()) + "|"
                + safe(gateResponse.txn()) + "|"
                + safe(ediType);
        return source.hashCode();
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

    private String newLogId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record InOutRecordRef(String inOutRecordId, String flightId) {
    }

    private record FlightScheduleInfo(LocalDateTime departTime, LocalDateTime arriveTime) {
    }

    private record ParsedName(String lastName, String firstName, String middleName) {
    }
}
