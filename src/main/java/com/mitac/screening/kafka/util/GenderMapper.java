package com.mitac.screening.kafka.util;

/**
 * Gender Normalization Utility
 * Converts legacy gender codes to standardized format.
 */
public class GenderMapper {

    public static final String MALE = "M";
    public static final String FEMALE = "F";
    public static final String UNKNOWN = "U";

    /**
     * Normalize gender code from various sources (Struts, EDI, DB, etc.)
     * Supported inputs: M, Male, 男, F, Female, 女, U, Unknown
     */
    public static String normalize(String rawGender) {
        if (rawGender == null || rawGender.trim().isEmpty()) {
            return UNKNOWN;
        }

        String normalized = rawGender.trim().toUpperCase();
        
        if ("M".equals(normalized) || "MALE".equals(normalized) || "男".equals(rawGender.trim())) {
            return MALE;
        } else if ("F".equals(normalized) || "FEMALE".equals(normalized) || "女".equals(rawGender.trim())) {
            return FEMALE;
        } else if ("U".equals(normalized) || "UNKNOWN".equals(normalized)) {
            return UNKNOWN;
        }
        
        return UNKNOWN;
    }

    /**
     * Reverse mapping: convert normalized gender back to legacy format if needed
     */
    public static String toLegacyFormat(String normalizedGender, String targetFormat) {
        if (normalizedGender == null) {
            return targetFormat == null ? UNKNOWN : targetFormat;
        }
        
        String gender = normalizedGender.trim().toUpperCase();
        
        if ("CHINESE".equalsIgnoreCase(targetFormat)) {
            if (MALE.equals(gender)) return "男";
            if (FEMALE.equals(gender)) return "女";
            return "未知";
        }
        
        // Default: English single-letter
        return gender.matches("[MFU]") ? gender : UNKNOWN;
    }
}
