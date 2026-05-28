package com.mitac.screening.kafka.service;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
 * Updates AppPersonInOutRecord with txn/doc number after gate check succeeds, aligned with OnewayServEDI.
 */
@Service
public class AppPersonInOutRecordUpdateService {

    private static final Logger logger = LoggerFactory.getLogger(AppPersonInOutRecordUpdateService.class);
    private static final DateTimeFormatter UPDATE_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    @Autowired
    private SqlAuditService sqlAuditService;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Value("${screening.persistence.app-person-in-out-record-update.enabled:true}")
    private boolean enabled;

    public void updateAppPersonInOutRecordForTxnIfEligible(PassengerVersionedEvent event, String txn) {
        if (!enabled || event == null || isBlank(txn) || isBlank(event.getRecordReference())) {
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            String flightId = resolveFlightId(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(flightId)) {
                logger.warn("Skip AppPersonInOutRecord update because FlightId not found for recordReference={}", event.getRecordReference());
                return;
            }

            String sql = "update AppPersonInOutRecord with(rowlock) set txn = ?, DocNumber = ?, UpdateDate = ? "
                    + "where RecordReference = ? and FlightId = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                String updateDate = UPDATE_DATE.format(LocalDateTime.now());
                ps.setString(1, safe(txn));
                ps.setString(2, safe(event.getMainDocNo()));
                ps.setString(3, updateDate);
                ps.setString(4, safe(event.getRecordReference()));
                ps.setString(5, flightId);

                sqlAuditService.capture(sql,
                        safe(txn), safe(event.getMainDocNo()), updateDate,
                        safe(event.getRecordReference()), flightId);

                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppPersonInOutRecord update affected {} rows for recordReference={}, flightId={}",
                            affected, event.getRecordReference(), flightId);
                } else {
                    logger.info("AppPersonInOutRecord updated: recordReference={}, txn={}, flightId={}",
                            event.getRecordReference(), txn, flightId);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to update AppPersonInOutRecord for recordReference={}", event.getRecordReference(), e);
            throw new ScreeningPersistenceException(
                    "Failed to update AppPersonInOutRecord for recordReference=" + safe(event.getRecordReference()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private String resolveFlightId(Connection connection, String recordReference, String flightNo, String flightDate) {
        String sql = "select top 1 FlightId from AppPersonInOutRecord with (nolock) "
                + "where RecordReference = ? and FlightNo = ? and FlightDate = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(recordReference));
            ps.setString(2, safe(flightNo));
            ps.setString(3, safe(flightDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return safe(rs.getString("FlightId"));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve FlightId by recordReference+flight for recordReference={}", recordReference, e);
        }

        String fallbackSql = "select top 1 FlightId from AppPersonInOutRecord with (nolock) where RecordReference = ? order by CreateDate desc";
        try (PreparedStatement ps = connection.prepareStatement(fallbackSql)) {
            ps.setString(1, safe(recordReference));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return safe(rs.getString("FlightId"));
                }
            }
        } catch (Exception e) {
            logger.warn("Failed fallback FlightId lookup for recordReference={}", recordReference, e);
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
