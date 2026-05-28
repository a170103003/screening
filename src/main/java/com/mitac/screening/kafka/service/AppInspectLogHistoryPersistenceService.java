package com.mitac.screening.kafka.service;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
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
 * Writes AppInspectLogHistory in a lightweight Oneway-compatible format.
 */
@Service
public class AppInspectLogHistoryPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppInspectLogHistoryPersistenceService.class);

    @Value("${screening.persistence.app-inspect-log-history.enabled:true}")
    private boolean enabled;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    public void insertInspectLog(PassengerVersionedEvent event,
                                 String txn,
                                 String className,
                                 String requestPayload,
                                 String responsePayload,
                                 String rcode,
                                 String returnValue) {
        if (!enabled || event == null || isBlank(event.getRecordReference())
                || isBlank(event.getFlightNo()) || isBlank(event.getFlightDate())) {
            return;
        }
        LocalDateTime createTime = LocalDateTime.now();
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            String inOutRecordId = resolveInOutRecordId(connection, event.getRecordReference(), event.getFlightNo(), event.getFlightDate());
            if (isBlank(inOutRecordId)) {
                logger.warn("Skip AppInspectLogHistory insert because InOutRecordId not found for recordReference={}",
                        event.getRecordReference());
                return;
            }

            String adjustedReturnValue = adjustReturnValueByModifyHistory(connection, inOutRecordId, createTime, returnValue);
            String sql = "insert into AppInspectLogHistory ("
                    + "LogId, Txn, ClassName, RequestPayload, ResponsePayload, ImmigrateType, MK, Rcode, CreateTime, InOutRecordId, ReturnValue"
                    + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, newLogId());
                ps.setString(2, safe(txn));
                ps.setString(3, safe(className));
                ps.setString(4, safe(requestPayload));
                ps.setString(5, safe(responsePayload));
                ps.setString(6, isExit(event.getImmigrationType()) ? "2" : "1");
                ps.setString(7, "N");
                ps.setString(8, safe(rcode));
                ps.setTimestamp(9, Timestamp.valueOf(createTime));
                ps.setString(10, inOutRecordId);
                ps.setString(11, safe(adjustedReturnValue));
                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppInspectLogHistory insert affected {} rows for className={}, txn={}",
                            affected, className, txn);
                } else {
                    logger.debug("AppInspectLogHistory inserted: className={}, txn={}, rcode={}", className, txn, rcode);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppInspectLogHistory for className={}, txn={}", className, txn, e);
            throw new ScreeningPersistenceException("Failed to insert AppInspectLogHistory for txn=" + safe(txn), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private String adjustReturnValueByModifyHistory(Connection connection,
                                                    String inOutRecordId,
                                                    LocalDateTime createTime,
                                                    String returnValue) {
        String sql = "select top 1 ModStatus from AppModifyInspectHistory with (nolock) "
                + "where InOutRecordId = ? and ModTime <= ? order by ModTime desc";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, inOutRecordId);
            ps.setTimestamp(2, Timestamp.valueOf(createTime.plusMinutes(1)));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String modStatus = safe(rs.getString("ModStatus"));
                    if ("00".equals(modStatus)) {
                        return "0C";
                    }
                    if ("99".equals(modStatus)) {
                        return "9C";
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to query AppModifyInspectHistory for InOutRecordId={}", inOutRecordId, e);
        }
        return safe(returnValue);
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
}
