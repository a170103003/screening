package com.mitac.screening.kafka.service;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;

/**
 * Inserts AppPassengerPermitRecord on blacklist/whitelist hits, aligned with OnewayServEDI.
 */
@Service
public class AppPassengerPermitRecordPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppPassengerPermitRecordPersistenceService.class);

    @Autowired
    private SqlAuditService sqlAuditService;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Value("${screening.persistence.app-passenger-permit-record.enabled:true}")
    private boolean enabled;

    public void insertAppPassengerPermitRecordIfEligible(PassengerVersionedEvent event,
                                                         String permitType,
                                                         String inOutTransit,
                                                         String serialNo) {
        if (!enabled || event == null || isBlank(event.getRecordReference()) || isBlank(permitType) || isBlank(serialNo)) {
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            FlightRef flightRef = resolveFlightRef(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(flightRef.flightId()) || isBlank(flightRef.inOutRecordId())) {
                logger.warn("Skip AppPassengerPermitRecord insert because FlightId/InOutRecordId not found for recordReference={}",
                        event.getRecordReference());
                return;
            }
            LocalDateTime now = LocalDateTime.now();
            String sql = "insert into AppPassengerPermitRecord(FlightNo, FlightDate, ImmigrateType, PermitType, FlightId, CreateDate, UpdateDate, InOutRecordId, SerialNo) "
                    + "values (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                int idx = 1;
                ps.setString(idx++, safe(event.getFlightNo()));
                ps.setString(idx++, safe(event.getFlightDate()));
                ps.setString(idx++, safe(inOutTransit));
                ps.setString(idx++, safe(permitType));
                ps.setString(idx++, flightRef.flightId());
                ps.setTimestamp(idx++, Timestamp.valueOf(now));
                ps.setTimestamp(idx++, Timestamp.valueOf(now));
                ps.setString(idx++, flightRef.inOutRecordId());
                ps.setString(idx++, safe(serialNo));

                sqlAuditService.capture(sql,
                        safe(event.getFlightNo()), safe(event.getFlightDate()),
                        safe(inOutTransit), safe(permitType), flightRef.flightId(),
                        Timestamp.valueOf(now), Timestamp.valueOf(now),
                        flightRef.inOutRecordId(), safe(serialNo));

                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppPassengerPermitRecord insert affected {} rows for recordReference={}, permitType={}",
                            affected, event.getRecordReference(), permitType);
                } else {
                    logger.info("AppPassengerPermitRecord inserted: recordReference={}, permitType={}, serialNo={}",
                            event.getRecordReference(), permitType, serialNo);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppPassengerPermitRecord for recordReference={}, permitType={}",
                    event.getRecordReference(), permitType, e);
            throw new ScreeningPersistenceException(
                    "Failed to insert AppPassengerPermitRecord for recordReference=" + safe(event.getRecordReference()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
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

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record FlightRef(String inOutRecordId, String flightId) {
    }
}
