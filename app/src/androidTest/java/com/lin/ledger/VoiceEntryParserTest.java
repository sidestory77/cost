package com.lin.ledger;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.LocalDateTime;

public class VoiceEntryParserTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 21, 19, 30);

    @Test
    public void parsesSpokenExpenseWithChineseAmountMerchantAndCategory() {
        VoiceEntryParser.Draft draft = VoiceEntryParser.parse("昨天在美团买午餐花了二十八块五", NOW);

        assertEquals("28.50", draft.amount);
        assertEquals("支出", draft.kind);
        assertEquals("2026-12-20T19:30:00", draft.date);
        assertEquals("美团", draft.merchant);
        assertEquals("餐饮", draft.category);
    }

    @Test
    public void parsesChineseMonthDayAndEveningTime() {
        VoiceEntryParser.Draft draft = VoiceEntryParser.parse(
                "五月二十号晚上八点买电影票四十九块九", NOW);

        assertEquals("49.90", draft.amount);
        assertEquals("2026-05-20T20:00:00", draft.date);
        assertEquals("娱乐", draft.category);
    }

    @Test
    public void recognizesReimbursementWithoutTreatingItAsOrdinaryIncome() {
        VoiceEntryParser.Draft draft = VoiceEntryParser.parse("公司报销了六十块五", NOW);

        assertEquals("60.50", draft.amount);
        assertEquals("报销", draft.kind);
    }
}
