package uz.buxdtu.talabaplus.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.buxdtu.talabaplus.model.Fan
import uz.buxdtu.talabaplus.model.NamunaMalumot
import uz.buxdtu.talabaplus.model.Talaba

class GpaCalculatorTest {

    private val uchFan = listOf(Fan("A", 6, 86), Fan("B", 5, 91), Fan("C", 4, 74))

    @Test
    fun ball_togriMatn_songaOgiriladi() {
        assertEquals(86, GpaCalculator.ballgaOgir("86"))
        assertEquals(0, GpaCalculator.ballgaOgir("0"))
        assertEquals(100, GpaCalculator.ballgaOgir(" 100 "))
    }

    @Test
    fun ball_notogriMatn_nullQaytaradi() {
        listOf("9O", "abc", "", "  ", "87.5", "-1", "101", "99999999999").forEach {
            assertNull("\"$it\"", GpaCalculator.ballgaOgir(it))
        }
    }

    @Test
    fun yosh_vaOddiyOrtacha() {
        assertEquals(21, GpaCalculator.yosh(2005, 2026))
        assertEquals("83.67", GpaCalculator.formatla(GpaCalculator.oddiyOrtacha(86, 91, 74)))
    }

    @Test
    fun vaznliOrtacha_kreditniHisobgaOladi() {
        // (86*6 + 91*5 + 74*4) / 15 = 1267 / 15
        assertEquals(1267 / 15.0, GpaCalculator.vaznliOrtacha(uchFan), 1e-9)
    }

    @Test
    fun vaznliOrtacha_boshRoyxat_nol() {
        assertEquals(0.0, GpaCalculator.vaznliOrtacha(emptyList()), 0.0)
        assertFalse(GpaCalculator.stipendiyaBormi(emptyList()))
    }

    @Test
    fun tortBallik_chegaradanChiqmaydi() {
        assertEquals(0.0, GpaCalculator.tortBallik(0.0), 0.0)
        assertEquals(0.0, GpaCalculator.tortBallik(55.0), 0.0)
        assertEquals(2.0, GpaCalculator.tortBallik(77.5), 1e-9)
        assertEquals(4.0, GpaCalculator.tortBallik(100.0), 1e-9)
        assertEquals(4.0, GpaCalculator.tortBallik(120.0), 0.0)
    }

    @Test
    fun stipendiya_ikkalaShartHamKerak() {
        assertTrue(GpaCalculator.stipendiyaBormi(uchFan))
        assertTrue(GpaCalculator.stipendiyaBormi(listOf(Fan("A", 1, 71))))
        assertFalse(GpaCalculator.stipendiyaBormi(listOf(Fan("A", 1, 70))))
        // O'rtacha yetarli, lekin bitta fandan o'tmagan
        assertFalse(GpaCalculator.stipendiyaBormi(listOf(Fan("A", 5, 95), Fan("B", 1, 59))))
    }

    @Test
    fun telefon_nullBolsaOrnigaMatn() {
        val talaba = Talaba("Ism", "Familiya", 3, "G", 2005)
        assertEquals("yo'q", GpaCalculator.telefonMatni(talaba, "yo'q"))
        assertEquals("yo'q", GpaCalculator.telefonMatni(talaba.copy(telefon = " "), "yo'q"))
        assertEquals("+998", GpaCalculator.telefonMatni(talaba.copy(telefon = "+998"), "yo'q"))
    }

    @Test
    fun jadval_hammaQatorlarBirXilEnli() {
        val fanlar = NamunaMalumot.kiritishlar.map {
            Fan(it.nomi, it.kredit, GpaCalculator.ballgaOgir(it.ballMatni) ?: 0)
        }
        val qatorlar = GpaCalculator.jadval(fanlar).lines()
        assertEquals(fanlar.size + 4, qatorlar.size)
        assertEquals(1, qatorlar.map { it.length }.distinct().size)
        assertTrue(qatorlar.last().contains("70.39"))
    }
}
