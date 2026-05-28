package com.mitac.PreCheck.api.dto;

/**
 * Raw pre-check result from NIA WS (EntryCheck, ExitCheck, AccurateMatch, etc.).
 * This is NOT the final decision – no ERC, no msgCode.
 * 
 * APPServer's SingleApe will use rcode + other fields to compute ERC locally.
 * 
 * Exit-path extra fields (chineseName, firstReceiveNo, etc.) are null for entry calls.
 */
public record PreCheckResult(
        String trackingId,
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
        String residentIdNo,
        String upstreamService,
        String reason
) {
    /** Convenience constructor for entry-path results (exit fields null). */
    public PreCheckResult(String trackingId, String rcode, String result, String txn, 
                         String upstreamService, String reason) {
        this(trackingId, rcode, result, txn, null, null, null, null, null, null, null, null, 
             upstreamService, reason);
    }
}
