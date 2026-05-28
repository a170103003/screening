package com.mitac.screening.kafka.service;

import com.mitac.PreCheck.api.dto.AccurateMatchCompatResponse;
import com.mitac.PreCheck.api.dto.MultiCitizenCompatResponse;
import com.mitac.screening.kafka.event.PassengerVersionedEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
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
 * Inserts AppMultiCitizen for entry flow multi-citizen hits, aligned with OnewayServEDI.
 */
@Service
public class AppMultiCitizenPersistenceService {

    private static final Logger logger = LoggerFactory.getLogger(AppMultiCitizenPersistenceService.class);
    private static final DateTimeFormatter ONEWAY_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final DateTimeFormatter ONEWAY_PK_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private SqlAuditService sqlAuditService;

    @Autowired
    @Qualifier("screeningPersistenceDataSource")
    private DataSource screeningPersistenceDataSource;

    @Value("${screening.persistence.app-multi-citizen.enabled:true}")
    private boolean enabled;

    public void insertAppMultiCitizenIfEligible(PassengerVersionedEvent event,
                                                AccurateMatchCompatResponse accurateMatchResponse) {
        if (!enabled || event == null || accurateMatchResponse == null || accurateMatchResponse.multiCitizens() == null) {
            return;
        }
        if (isBlank(event.getRecordReference())) {
            logger.warn("Skip AppMultiCitizen insert because recordReference is blank");
            return;
        }

        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(screeningPersistenceDataSource);
            LocalDateTime now = LocalDateTime.now();
            String nowText = formatOnewayDateTime(now);
            int deleted = deleteExisting(connection, event.getRecordReference(), now);
            if (deleted > 0) {
                logger.info("AppMultiCitizen soft-deleted {} rows for recordReference={}", deleted, event.getRecordReference());
            }
            List<MultiCitizenCompatResponse> multiCitizens = accurateMatchResponse.multiCitizens();
            if (multiCitizens.isEmpty()) {
                return;
            }
            insertRows(connection, event.getRecordReference(), multiCitizens, nowText);
            logger.info("AppMultiCitizen inserted {} rows for recordReference={}", multiCitizens.size(), event.getRecordReference());
        } catch (Exception e) {
            logger.error("Failed to insert AppMultiCitizen for recordReference={}", event.getRecordReference(), e);
            throw new ScreeningPersistenceException(
                    "Failed to insert AppMultiCitizen for recordReference=" + safe(event.getRecordReference()), e);
        } finally {
            DataSourceUtils.releaseConnection(connection, screeningPersistenceDataSource);
        }
    }

    private int deleteExisting(Connection connection, String recordReference, LocalDateTime now) throws Exception {
        String sql = "update AppMultiCitizen set DeleteYN = 'Y', UpdateDateTime = ? "
                + "where SuspecterType = 'A' and Recordreference = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, formatOnewayDateTime(now));
            ps.setString(2, safe(recordReference));
            return ps.executeUpdate();
        }
    }

    private void insertRows(Connection connection,
                            String recordReference,
                            List<MultiCitizenCompatResponse> multiCitizens,
                            String nowText) throws Exception {
        String sql = "insert AppMultiCitizen ("
                + "MultiCitizenId, Recordreference, ChineseName, EnglishName, Nation, Gender, BirthDate, PassportNo, PersonId, SerialNo, "
                + "DeleteYN, CreateDateTime, UpdateDateTime, SuspecterType"
                + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (MultiCitizenCompatResponse multiCitizen : multiCitizens) {
                if (multiCitizen == null) {
                    continue;
                }
                String multiCitizenId = generateMultiCitizenId();
                int idx = 1;
                ps.setString(idx++, multiCitizenId);
                ps.setString(idx++, safe(recordReference));
                ps.setString(idx++, safe(multiCitizen.chineseName()));
                ps.setString(idx++, safe(multiCitizen.englishName()));
                ps.setString(idx++, safe(multiCitizen.nation()));
                ps.setString(idx++, safe(multiCitizen.gender()));
                ps.setString(idx++, safe(multiCitizen.birthDate()));
                ps.setString(idx++, safe(multiCitizen.passportNo()));
                ps.setString(idx++, safe(multiCitizen.personId()));
                ps.setString(idx++, safe(multiCitizen.serialNo()));
                ps.setString(idx++, "N");
                ps.setString(idx++, nowText);
                ps.setString(idx++, nowText);
                ps.setString(idx, "A");

                sqlAuditService.capture(sql,
                        multiCitizenId, safe(recordReference),
                        safe(multiCitizen.chineseName()), safe(multiCitizen.englishName()),
                        safe(multiCitizen.nation()), safe(multiCitizen.gender()),
                        safe(multiCitizen.birthDate()), safe(multiCitizen.passportNo()),
                        safe(multiCitizen.personId()), safe(multiCitizen.serialNo()),
                        "N", nowText, nowText, "A");

                ps.executeUpdate();
            }
        }
    }

    private String generateMultiCitizenId() {
        return LocalDate.now().format(ONEWAY_PK_DATE_FORMATTER)
                + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private String formatOnewayDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(ONEWAY_DATE_TIME_FORMATTER);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
