package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.EntryCheckCompatResponse;
import com.mitac.PreCheck.api.dto.RestrainCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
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
 * Writes AppWsResult with Oneway-compatible trigger and mapping logic.
 */
@Service
public class AppWsResultPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppWsResultPersistenceService.class);

    @Autowired
    private SqlAuditService sqlAuditService;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Value("${screening.persistence.app-ws-result.enabled:true}")
    private boolean enabled;

    /**
     * Trigger rule: gate response exists and txn is not blank.
     */
    public void insertAppWsResultIfEligible(PassengerVersionedEvent event,
                                            EntryCheckCompatResponse gateResponse,
                                            AccurateMatchCompatResponse accMatchOutResponse,
                                            AccurateMatchCompatResponse fzMatchOutResponse) {
        if (!enabled || gateResponse == null || isBlank(gateResponse.txn())) {
            return;
        }
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            int nationCode = resolveNationCode(connection, event.getNationality());
            int genderCode = mapGenderToInt(event.getGender());
            String fPassportNo = hasProtectedTable(accMatchOutResponse) || hasProtectedTable(fzMatchOutResponse)
                    ? safe(event.getMainDocNo()) : "";

            String insertSql = "insert into AppWsResult ("
                    + "txn, applicantType, nation, gender, chineseName, englishName, birthdate, personId, passportNo, "
                    + "overseaIdNo, mainlandIdNo, residentIdNo, passengerId, firstreceiveNo, RecordReference, f_passportNo, CreateDate"
                    + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                ps.setString(1, safe(gateResponse.txn()));
                ps.setString(2, normalizeApplicantType(gateResponse.applicantType()));
                ps.setInt(3, nationCode);
                ps.setInt(4, genderCode);
                ps.setString(5, firstNonBlank(gateResponse.chineseName(), event.getPassengerChnName()));
                ps.setString(6, safe(event.getPassengerEnName()));
                ps.setString(7, safe(event.getDateOfBirth()));
                ps.setString(8, safe(gateResponse.personId()));
                ps.setString(9, safe(event.getMainDocNo()));
                ps.setString(10, safe(gateResponse.overseaIdNo()));
                ps.setString(11, safe(gateResponse.mainlandIdNo()));
                ps.setString(12, safe(gateResponse.residentIdNo()));
                ps.setString(13, safe(gateResponse.passengerId()));
                ps.setString(14, safe(gateResponse.firstReceiveNo()));
                ps.setString(15, safe(event.getRecordReference()));
                ps.setString(16, fPassportNo);
                ps.setTimestamp(17, Timestamp.valueOf(LocalDateTime.now()));

                sqlAuditService.capture(insertSql,
                        safe(gateResponse.txn()), normalizeApplicantType(gateResponse.applicantType()),
                        nationCode, genderCode,
                        firstNonBlank(gateResponse.chineseName(), event == null ? "" : event.getPassengerChnName()),
                        event == null ? "" : safe(event.getPassengerEnName()),
                        event == null ? "" : safe(event.getDateOfBirth()),
                        safe(gateResponse.personId()),
                        event == null ? "" : safe(event.getMainDocNo()),
                        safe(gateResponse.overseaIdNo()), safe(gateResponse.mainlandIdNo()),
                        safe(gateResponse.residentIdNo()), safe(gateResponse.passengerId()),
                        safe(gateResponse.firstReceiveNo()),
                        event == null ? "" : safe(event.getRecordReference()),
                        fPassportNo, Timestamp.valueOf(LocalDateTime.now()));

                int affected = ps.executeUpdate();
                if (affected != 1) {
                    logger.warn("AppWsResult insert affected {} rows for txn={}", affected, gateResponse.txn());
                } else {
                    logger.info("AppWsResult inserted: txn={}, recordReference={}",
                            gateResponse.txn(), event == null ? "" : event.getRecordReference());
                }
            }
        } catch (Exception e) {
            logger.error("Failed to insert AppWsResult for txn={}", gateResponse.txn(), e);
            throw new ScreeningPersistenceException("Failed to insert AppWsResult for txn=" + safe(gateResponse.txn()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private int resolveNationCode(Connection connection, String nationality) {
        String normalizedNation = normalizeNationForCodeTable(nationality);
        if (isBlank(normalizedNation)) {
            return 0;
        }
        String sql = "select code from code where Category = '15' and Description2 = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, normalizedNation);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("code");
                }
            }
        } catch (Exception e) {
            logger.warn("Nation code lookup failed for nationality={}", nationality, e);
        }
        return 0;
    }

    private String normalizeNationForCodeTable(String nationality) {
        String n = safe(nationality).toUpperCase(Locale.ROOT);
        if ("TWN".equals(n)) {
            return "ROC";
        }
        if ("DEU".equals(n)) {
            return "D";
        }
        if ("GBN".equals(n)) {
            return "GBR";
        }
        return n;
    }

    private String normalizeApplicantType(String applicantType) {
        String value = safe(applicantType);
        if (value.length() < 2) {
            return value;
        }
        return "";
    }

    private int mapGenderToInt(String gender) {
        String value = safe(gender).toUpperCase(Locale.ROOT);
        if ("M".equals(value)) {
            return 0;
        }
        if ("F".equals(value)) {
            return 1;
        }
        if ("X".equals(value)) {
            return 2;
        }
        return 9;
    }

    private boolean hasProtectedTable(AccurateMatchCompatResponse response) {
        if (response == null) {
            return false;
        }
        List<RestrainCompatResponse> restrains = response.restrains();
        if (restrains == null) {
            return false;
        }
        for (RestrainCompatResponse restrain : restrains) {
            String tableId = restrain == null ? "" : safe(restrain.tableId());
            if ("17".equals(tableId) || "18".equals(tableId) || "19".equals(tableId)) {
                return true;
            }
        }
        return false;
    }

    private String firstNonBlank(String primary, String secondary) {
        if (!isBlank(primary)) {
            return primary.trim();
        }
        return safe(secondary);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
