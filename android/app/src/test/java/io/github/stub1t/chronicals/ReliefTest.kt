package io.github.stub1t.chronicals

import io.github.stub1t.chronicals.data.Medication
import io.github.stub1t.chronicals.ui.day.Relief
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** What the painkiller picker stores in a log's relief list. */
class ReliefTest {
    @Test fun labelJoinsNameAndDose() {
        assertEquals("Ibuprofen 400 mg", Relief.label("Ibuprofen", "400 mg"))
        assertEquals("Triptan", Relief.label("Triptan", null))
        assertEquals("Triptan", Relief.label("Triptan", " "))
    }

    @Test fun plainNumbersAreMilligrams() {
        assertEquals("400 mg", Relief.normalizeDose(" 400 "))
        assertEquals("2,5 mg", Relief.normalizeDose("2,5"))
        assertEquals("2 Tabletten", Relief.normalizeDose("2 Tabletten"))
        assertEquals("1 g", Relief.normalizeDose("1 g"))
    }

    @Test fun doseKeysBelongToTheirMedicine() {
        assertEquals("Novalgin", Relief.doseOwner(Relief.doseKey("Novalgin")))
        assertNull(Relief.doseOwner("relief"))
        assertNull(Relief.doseOwner("location"))
    }

    @Test fun medicationDoseFromTheMedicationsPage() {
        fun med(dosage: String?, unit: String?) = Medication("m", "Topiramat", dosage, unit, "2026-01-01", null, null, true, emptyList(), emptyList())
        assertEquals("50 mg", Relief.medicationDose(med("50", "mg")))
        assertEquals("50", Relief.medicationDose(med("50", "")))
        assertNull(Relief.medicationDose(med(null, null)))
    }
}
