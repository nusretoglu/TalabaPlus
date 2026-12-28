package uz.buxdtu.talabaplus.util

import uz.buxdtu.talabaplus.model.Fan
import uz.buxdtu.talabaplus.model.Talaba
import java.util.Locale

/**
 * Baholar bo'yicha hisob-kitoblar. Android'ga bog'liq emas, shuning uchun
 * keyingi laboratoriyalarda (L6, L8, L10) o'zgarishsiz ishlatiladi.
 */
object GpaCalculator {

    const val MAX_BALL = 100
    const val MIN_OTISH = 60
    const val STIP_CHEGARA = 71

    private const val NOM_ENI = 22
    private const val USTUN_ENI = 6

    /** "86" -> 86; "9O", "abc", "" yoki 0..100 dan tashqaridagi son -> null. */
    fun ballgaOgir(matn: String): Int? =
        matn.trim().toIntOrNull()?.takeIf { it in 0..MAX_BALL }

    fun yosh(tugilganYil: Int, joriyYil: Int): Int = joriyYil - tugilganYil

    fun oddiyOrtacha(b1: Int, b2: Int, b3: Int): Double = (b1 + b2 + b3) / 3.0

    /** Vaznli o'rtacha: sum(ball * kredit) / sum(kredit). Kredit bo'lmasa 0.0 (nolga bo'linmaydi). */
    fun vaznliOrtacha(fanlar: List<Fan>): Double {
        val jamiKredit = fanlar.sumOf { it.kredit }
        if (jamiKredit == 0) return 0.0
        return fanlar.sumOf { it.ball * it.kredit }.toDouble() / jamiKredit
    }

    fun beshBallik(ball: Double): Double = ball / 20

    /** 100 ballik tizimdan 4.0 shkalaga; natija 0.0..4.0 oralig'ida cheklanadi. */
    fun tortBallik(ball: Double): Double = ((ball - 55) / 11.25).coerceIn(0.0, 4.0)

    fun stipendiyaBormi(fanlar: List<Fan>): Boolean =
        fanlar.isNotEmpty() &&
            vaznliOrtacha(fanlar) >= STIP_CHEGARA &&
            fanlar.all { it.ball >= MIN_OTISH }

    /** Telefon null bo'lsa yoki faqat bo'shliqdan iborat bo'lsa, o'rniga [yoq] qaytadi. */
    fun telefonMatni(talaba: Talaba, yoq: String): String =
        talaba.telefon?.trim()?.takeIf { it.isNotEmpty() } ?: yoq

    fun formatla(qiymat: Double, xona: Int = 2): String =
        String.format(Locale.ROOT, "%.${xona}f", qiymat)

    /** Logcat va ekran uchun bir xil enli (monospace) jadval. */
    fun jadval(fanlar: List<Fan>): String {
        val sarlavha = qator("Fan", "Kr", "Ball", "5", "4.0")
        val chiziq = "-".repeat(sarlavha.length)
        val qatorlar = fanlar.map { fan ->
            val ball = fan.ball.toDouble()
            qator(
                fan.nomi,
                fan.kredit.toString(),
                fan.ball.toString(),
                formatla(beshBallik(ball), 1),
                formatla(tortBallik(ball)),
            )
        }
        val ortacha = vaznliOrtacha(fanlar)
        val yakun = qator(
            "O'rtacha",
            fanlar.sumOf { it.kredit }.toString(),
            formatla(ortacha),
            formatla(beshBallik(ortacha), 1),
            formatla(tortBallik(ortacha)),
        )
        return (listOf(sarlavha, chiziq) + qatorlar + chiziq + yakun).joinToString("\n")
    }

    private fun qator(nom: String, kredit: String, ball: String, besh: String, tort: String): String =
        nom.padEnd(NOM_ENI) + kredit.padEnd(4) + ball.padEnd(USTUN_ENI) + besh.padEnd(5) + tort.padEnd(4)
}
