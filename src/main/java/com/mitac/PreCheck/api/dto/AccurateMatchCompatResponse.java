package com.mitac.PreCheck.api.dto;

import java.util.List;

/** Raw response for AccurateMatch/AccMatchOut/FzMatchOut compatibility endpoints. */
public record AccurateMatchCompatResponse(
        String rcode,
        String result,
        String txn,
        List<RestrainCompatResponse> restrains,
        List<MultiCitizenCompatResponse> multiCitizens
) {
    public AccurateMatchCompatResponse(String rcode, String result, String txn) {
        this(rcode, result, txn, null, null);
    }
}
