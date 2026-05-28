package com.mitac.screening.kafka.util;

/**
 * Passenger Type / Infant/Child Normalization Utility
 * Converts legacy passenger type codes to standardized format.
 * ADT (Adult), CHD (Child), INF (Infant), SRC (Senior Citizen), etc.
 */
public class PassengerTypeMapper {

    public static final String ADULT = "ADT";
    public static final String CHILD = "CHD";
    public static final String INFANT = "INF";
    public static final String SENIOR = "SRC";
    public static final String UNKNOWN = "UNK";

    /**
     * Normalize passenger type from various sources
     * Expected inputs: ADT, CHD, INF, ADULT, CHILD, INFANT, etc.
     */
    public static String normalize(String rawType) {
        if (rawType == null || rawType.trim().isEmpty()) {
            return ADULT; // Default assumption
        }

        String normalized = rawType.trim().toUpperCase();
        
        if (normalized.startsWith("ADT") || "ADULT".equals(normalized)) {
            return ADULT;
        } else if (normalized.startsWith("CHD") || "CHILD".equals(normalized)) {
            return CHILD;
        } else if (normalized.startsWith("INF") || "INFANT".equals(normalized)) {
            return INFANT;
        } else if (normalized.startsWith("SRC") || "SENIOR".equals(normalized)) {
            return SENIOR;
        }
        
        return ADULT;
    }

    /**
     * Determine passenger type based on age
     */
    public static String byAge(int age) {
        if (age < 2) {
            return INFANT;
        } else if (age < 12) {
            return CHILD;
        } else if (age >= 65) {
            return SENIOR;
        }
        return ADULT;
    }

    /**
     * Reverse mapping: convert normalized type back to legacy format if needed
     */
    public static String toLegacyFormat(String normalizedType) {
        if (normalizedType == null) {
            return ADULT;
        }

        String type = normalizedType.trim().toUpperCase();
        
        switch (type) {
            case ADULT:
                return "ADT";
            case CHILD:
                return "CHD";
            case INFANT:
                return "INF";
            case SENIOR:
                return "SRC";
            default:
                return "ADT";
        }
    }
}
