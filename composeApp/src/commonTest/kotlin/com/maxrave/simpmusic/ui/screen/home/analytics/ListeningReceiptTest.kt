package com.maxrave.simpmusic.ui.screen.home.analytics

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ListeningReceiptTest {
    @Test
    fun receiptTimeFormattingUsesHoursAndMinutes() {
        assertEquals("3:07", receiptClock(187))
        assertEquals("--:--", receiptClock(0))
        assertEquals("2:03:04", receiptTotal(7_384L))
    }

    @Test
    fun itemNamesDropFeaturingAndKeepArtistCredit() {
        assertEquals("Judul lagu - Nama artis", receiptDisplayName("Judul lagu (feat. Tamu)", listOf("Nama artis")))
    }

    @Test
    fun receiptPeriodPresetsUseExpectedInclusiveDates() {
        val today = LocalDate(2026, 12, 27)
        assertEquals(LocalDate(2026, 12, 21) to today, receiptPeriodRange("7d", today))
        assertEquals(LocalDate(2026, 11, 30) to today, receiptPeriodRange("4w", today))
        assertEquals(LocalDate(2026, 6, 27) to today, receiptPeriodRange("6m", today))
        assertEquals(LocalDate(2026, 1, 1) to today, receiptPeriodRange("ytd", today))
        assertEquals(LocalDate(2000, 1, 1) to today, receiptPeriodRange("all", today))
    }

    @Test
    fun totalsUseListeningSecondsForTracksAndPlayCountsForOtherKinds() {
        val rows = listOf(
            ReceiptLine("1", 8, "Track A", "1:00:00", 3_600L),
            ReceiptLine("2", 4, "Track B", "0:30:00", 1_800L),
        )
        assertEquals(5_400L, receiptTotalListeningSeconds(rows))
        assertEquals(12, receiptTotalPlays(rows))
        assertEquals(2, RECEIPT_ITEM_MAX_LINES)
    }
}
