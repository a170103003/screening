package com.mitac.screening.kafka.service;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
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
 * Writes AppLogRequest aligned with OnewayServEDI insertAppLogRequest columns.
 */
@Service
public class AppLogRequestPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppLogRequestPersistenceService.class);

    @Value("${screening.persistence.app-log-request.enabled:true}")
    private boolean enabled;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    public void insertAppLogRequest(PassengerVersionedEvent event,
                                    String txn,
                                    String className,
                                    String serviceUrl,
                                    String requestPayload,
                                    String responsePayload,
                                    String mk,
                                    String record) {
        if (!enabled || event == null || isBlank(event.getRecordReference())
                || isBlank(event.getFlightNo()) || isBlank(event.getFlightDate())) {
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            String inOutRecordId = resolveInOutRecordId(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(inOutRecordId)) {
                logger.warn("Skip AppLogRequest insert because InOutRecordId not found for recordReference={}",
                        event.getRecordReference());
                return;
            }

            String sql = "insert into AppLogRequest ("
                    + "LogId, Txn, ClassName, ServiceUrl, RequestPayload, ResponsePayload, CreateDate, MK, InOutRecordId, Record"
                    + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, newLogId());
                ps.setString(2, safe(txn));
                ps.setString(3, safe(className));
                ps.setString(4, safe(serviceUrl));
                ps.setString(5, safe(requestPayload));
                ps.setString(6, safe(responsePayload));
                ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(8, safe(mk));
                ps.setString(9, inOutRecordId);
                ps.setString(10, safe(record));
                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppLogRequest insert affected {} rows for className={}, txn={}", affected, className, txn);
                } else {
                    logger.debug("AppLogRequest inserted: className={}, txn={}", className, txn);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppLogRequest for className={}, txn={}", className, txn, e);
            throw new ScreeningPersistenceException("Failed to insert AppLogRequest for txn=" + safe(txn), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private String resolveInOutRecordId(Connection connection, String recordReference, String flightNo, String flightDate) {
        String sql = "select top 1 InOutRecordId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? and FlightNo = ? and FlightDate = ? order by CreateDate desc";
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
            logger.warn("Failed to resolve InOutRecordId by recordReference+flight for recordReference={}", recordReference, e);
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

    private String newLogId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
