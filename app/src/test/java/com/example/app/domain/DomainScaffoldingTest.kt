package com.example.app.domain

import com.example.app.domain.format.IndianFormatters
import com.example.app.domain.model.BiologicalConstants
import com.example.app.domain.model.Sex
import com.example.app.domain.model.Species
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DomainScaffoldingTest {

    @Test
    fun cattleGestationIs280Days() {
        val breedingDate = LocalDate.of(2026, 1, 1)
        val expectedCalving = Species.CATTLE.expectedCalvingDate(breedingDate)

        assertEquals(280, BiologicalConstants.CATTLE_GESTATION_DAYS)
        assertEquals(280, Species.CATTLE.gestationDays)
        assertEquals(LocalDate.of(2026, 10, 8), expectedCalving)
    }

    @Test
    fun buffaloGestationIs310Days() {
        val breedingDate = LocalDate.of(2026, 1, 1)
        val expectedCalving = Species.BUFFALO.expectedCalvingDate(breedingDate)

        assertEquals(310, BiologicalConstants.BUFFALO_GESTATION_DAYS)
        assertEquals(310, Species.BUFFALO.gestationDays)
        assertEquals(LocalDate.of(2026, 11, 7), expectedCalving)
    }

    @Test
    fun gestationMinimumViabilityThresholdsFollowSpeciesRules() {
        val breedingDate = LocalDate.of(2026, 1, 1)

        assertTrue(Species.CATTLE.isViableGestation(breedingDate, breedingDate.plusDays(250)))
        assertFalse(Species.CATTLE.isViableGestation(breedingDate, breedingDate.plusDays(249)))

        assertTrue(Species.BUFFALO.isViableGestation(breedingDate, breedingDate.plusDays(270)))
        assertFalse(Species.BUFFALO.isViableGestation(breedingDate, breedingDate.plusDays(269)))
    }

    @Test
    fun indianCurrencyFormattingUsesLakhsAndCroresGrouping() {
        assertEquals("₹1,50,000", IndianFormatters.formatRupees(150_000))
        assertEquals("₹1,00,00,000", IndianFormatters.formatRupees(10_000_000))
        assertEquals("₹1,000", IndianFormatters.formatRupees(1_000))
        assertEquals("₹999", IndianFormatters.formatRupees(999))
        assertEquals("₹0", IndianFormatters.formatRupees(0))
        assertEquals("-₹1,50,000", IndianFormatters.formatRupees(-150_000))
    }

    @Test
    fun indianDateFormattingUsesDayFirstPattern() {
        assertEquals("02/12/2026", IndianFormatters.formatDate(LocalDate.of(2026, 12, 2)))
    }

    @Test
    fun sexEnumContainsFemaleAndMale() {
        assertEquals(listOf(Sex.FEMALE, Sex.MALE), Sex.entries)
    }
}
