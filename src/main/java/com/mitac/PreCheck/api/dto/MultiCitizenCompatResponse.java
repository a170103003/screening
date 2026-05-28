package com.mitac.PreCheck.api.dto;

/**
 * Compatibility projection of tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp.
 */
public record MultiCitizenCompatResponse(
        String birthDate,
        String chineseName,
        String englishName,
        String gender,
        String nation,
        String passportNo,
        String personId,
        String serialNo
) {
}
