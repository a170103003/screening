package com.mitac.screening.kafka.service;

import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Resolves white/black list hit flags for outbound ScreeningCompletedEvent.
 */
@Service
public class PermitListStatusService {

    private static final Logger logger = LoggerFactory.getLogger(PermitListStatusService.class);

    @Value("${screening.persistence.permit-list-status.enabled:true}")
    private boolean enabled;

    @Value("${screening.persistence.jdbc.url:}")
    private String jdbcUrl;

    @Value("${screening.persistence.jdbc.username:}")
    private String jdbcUsername;

    @Value("${screening.persistence.jdbc.password:}")
    private String jdbcPassword;

    @Value("${screening.persistence.jdbc.driver-class-name:}")
    private String jdbcDriverClassName;

    public ListHitStatus resolveListHitStatus(PassengerVersionedEvent event, boolean entryFlow) {
        if (!enabled || !entryFlow || event == null) {
            return ListHitStatus.none();
        }
        if (isBlank(jdbcUrl)) {
            return ListHitStatus.none();
        }
        if (isBlank(event.getFlightDate()) || isBlank(event.getMainDocNo()) || isBlank(event.getPassengerEnName())
                || isBlank(event.getDateOfBirth()) || isBlank(event.getGender()) || isBlank(event.getNationality())) {
            return ListHitStatus.none();
        }

        try {
            if (!isBlank(jdbcDriverClassName)) {
                Class.forName(jdbcDriverClassName);
            }
            try (Connection connection = DriverManager.getConnection(jdbcUrl, jdbcUsername, jdbcPassword)) {
                String whiteSerialNo = hasPermit(connection, event, "W");
                String blackSerialNo = hasPermit(connection, event, "B");
                if (whiteSerialNo != null) {
                    logger.info("White-list permit matched for recordReference={}, serialNo={}", event.getRecordReference(), whiteSerialNo);
                }
                if (blackSerialNo != null) {
                    logger.info("Black-list permit matched for recordReference={}, serialNo={}", event.getRecordReference(), blackSerialNo);
                }
                if (whiteSerialNo == null && blackSerialNo == null) {
                    logger.debug("No permit-list match for recordReference={}", event.getRecordReference());
                }
                return new ListHitStatus(whiteSerialNo, blackSerialNo);
            }
        } catch (Exception e) {
            logger.warn("Failed to resolve permit-list flags for recordReference={}", event.getRecordReference(), e);
            return ListHitStatus.none();
        }
    }

    /**
     * Returns the matching serialno from AppPassengerPermit, or null if no match found.
     */
    private String hasPermit(Connection connection, PassengerVersionedEvent event, String permitType) {
        String sql = "select top 1 serialno from AppPassengerPermit with (nolock) "
                + "where ExpireDateStart <= ? and ExpireDateEnd > ? and PermitType = ? "
                + "and (PassportNo = ? or OthPassportNo = ? or OthForeignPassportNo = ?) "
                + "and (dbo.GET_ENNAME_DELCHAR_SORT(Name) = dbo.GET_ENNAME_DELCHAR_SORT(?) "
                + "or dbo.GET_ENNAME_DELCHAR_SORT(OthNameA) = dbo.GET_ENNAME_DELCHAR_SORT(?) "
                + "or dbo.GET_ENNAME_DELCHAR_SORT(OthNameB) = dbo.GET_ENNAME_DELCHAR_SORT(?)) "
                + "and (DateOfBirth = ? or OthBirthDateA = ? or OthBirthDateB = ?) "
                + "and Gender = ? and (Nationality = ? or OtherNationality = ?) and DeleteYN = 'N'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, safe(event.getFlightDate()));
            ps.setString(2, safe(event.getFlightDate()));
            ps.setString(3, permitType);
            ps.setString(4, safe(event.getMainDocNo()));
            ps.setString(5, safe(event.getMainDocNo()));
            ps.setString(6, safe(event.getMainDocNo()));
            ps.setString(7, safe(event.getPassengerEnName()));
            ps.setString(8, safe(event.getPassengerEnName()));
            ps.setString(9, safe(event.getPassengerEnName()));
            ps.setString(10, safe(event.getDateOfBirth()));
            ps.setString(11, safe(event.getDateOfBirth()));
            ps.setString(12, safe(event.getDateOfBirth()));
            ps.setString(13, safe(event.getGender()));
            ps.setString(14, safe(event.getNationality()));
            ps.setString(15, safe(event.getNationality()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String serialno = rs.getString("serialno");
                    return isBlank(serialno) ? null : serialno.trim();
                }
                return null;
            }
        } catch (Exception e) {
            logger.warn("Permit-list lookup failed for recordReference={}, permitType={}",
                    event.getRecordReference(), permitType, e);
            return null;
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Carries white/black list hit status with the matched permit serial numbers.
     * {@code whiteListSerialNo} / {@code blackListSerialNo} are null when there is no match.
     */
    public record ListHitStatus(String whiteListSerialNo, String blackListSerialNo) {
        /** Convenience: true when a white-list record was found. */
        public boolean isWhiteHit() { return whiteListSerialNo != null; }
        /** Convenience: true when a black-list record was found. */
        public boolean isBlackHit() { return blackListSerialNo != null; }

        public static ListHitStatus none() {
            return new ListHitStatus(null, null);
        }
    }
}
