package com.mitac.screening.kafka.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mitac.PreCheck.api.dto.RestrainCompatResponse;
import java.lang.reflect.Method;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppSuspecterPersistenceServiceTest {

    private AppSuspecterPersistenceService service;

    @BeforeEach
    void setUp() {
        service = new AppSuspecterPersistenceService();
    }

    @Test
    void should_build_entry_dispose_columns_when_deal_length_is_three() throws Exception {
        Object binding = invoke("resolveEntryDealBinding", "A;B");

        assertEquals("EntryDisposeNo1", invokeRecord(binding, "firstColumn"));
        assertEquals("A", invokeRecord(binding, "firstValue"));
        assertEquals("EntryDisposeNo2", invokeRecord(binding, "secondColumn"));
        assertEquals("B", invokeRecord(binding, "secondValue"));
    }

    @Test
    void should_build_exit_dispose_columns_with_index_2_and_3_when_four_segments() throws Exception {
        Object binding = invoke("resolveExitDealBinding", "X;Y;C;D");

        assertEquals("ExitDisposeNo1", invokeRecord(binding, "firstColumn"));
        assertEquals("C", invokeRecord(binding, "firstValue"));
        assertEquals("ExitDisposeNo2", invokeRecord(binding, "secondColumn"));
        assertEquals("D", invokeRecord(binding, "secondValue"));
    }

    @Test
    void should_build_single_exit_dispose_value_for_two_segments() throws Exception {
        Object binding = invoke("resolveExitDealBinding", "X;Y");

        assertEquals("ExitDisposeNo1", invokeRecord(binding, "firstColumn"));
        assertEquals("Y", invokeRecord(binding, "firstValue"));
        assertNull(invokeRecord(binding, "secondColumn"));
    }

    @Test
    void should_parse_numeric_types_for_table_id_and_main_table_key() throws Exception {
        assertEquals(47, invoke("parseIntegerOrNull", "47"));
        assertEquals(1234567890L, invoke("parseLongOrNull", "1234567890"));
        assertNull(invoke("parseIntegerOrNull", "A47"));
    }

    @Test
    void should_resolve_doc_number_preferring_passport_no_over_foreign_passport_no() throws Exception {
        RestrainCompatResponse restrain = restrain("P123", "F456");
        assertEquals("P123", invoke("resolveDocNumber", restrain));

        RestrainCompatResponse fallback = restrain("", "F456");
        assertEquals("F456", invoke("resolveDocNumber", fallback));
    }

    @Test
    void should_map_blacklist_gender_same_as_oneway() throws Exception {
        assertEquals("0", invoke("normalizeGenderForBlacklist", "M"));
        assertEquals("1", invoke("normalizeGenderForBlacklist", "F"));
        assertEquals("1", invoke("normalizeGenderForBlacklist", "X"));
    }

    @Test
    void should_remove_spaces_and_slash_for_blacklist_english_name() throws Exception {
        String value = (String) invoke("normalizeBlacklistEnglishName", "WANG/ HSIAO MING");
        assertEquals("WANGHSIAOMING", value);
        assertTrue(!value.contains(" "));
    }

    private Object invoke(String methodName, Object arg) throws Exception {
        Method method = AppSuspecterPersistenceService.class.getDeclaredMethod(methodName, arg == null ? String.class : arg.getClass());
        method.setAccessible(true);
        return method.invoke(service, arg);
    }

    private Object invokeRecord(Object target, String methodName) throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private RestrainCompatResponse restrain(String passportNo, String foreignPassportNo) {
        return new RestrainCompatResponse(
                null,
                null,
                null,
                null,
                null,
                foreignPassportNo,
                null,
                null,
                passportNo,
                null,
                null,
                1L,
                "6",
                null,
                null);
    }
}
