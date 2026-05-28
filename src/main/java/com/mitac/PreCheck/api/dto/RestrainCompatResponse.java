package com.mitac.PreCheck.api.dto;

/**
 * Compatibility projection of tw.gov.nia.entryappqueryws.webservice.RestrainResp.
 */
public record RestrainCompatResponse(
        String birthDate,
        String ctrlMark,
        String deal,
        String dealChinese,
        String fileType,
        String foreignPassportNo,
        String gender,
        Integer nation,
        String passportNo,
        String permitNo,
        String personId,
        Long serialNo,
        String tableId,
        String cName,
        String eName
) {
}
