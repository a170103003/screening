package com.mitac.PreCheck.api.dto;

/**
 * Raw EntryCheck response surface aligned with fields consumed by APPServer SingleApe.
 */
public record EntryCheckCompatResponse(
        String rcode,
        String result,
        String txn,
        String applicantType,
        String chineseName,
        String firstReceiveNo,
        String mainlandIdNo,
        String overseaIdNo,
        String passengerId,
        String personId,
        String residentIdNo
) {
}
