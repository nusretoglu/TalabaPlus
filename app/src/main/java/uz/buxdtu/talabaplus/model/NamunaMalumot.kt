package uz.buxdtu.talabaplus.model

/** Hali tekshirilmagan kiritish: ball EditText'dan kelgandek matn ko'rinishida (kiritish formasi L4 da). */
data class FanKiritish(val nomi: String, val kredit: Int, val ballMatni: String)

/** L2 uchun namunaviy ma'lumotlar. Tug'ilgan yil va ballar haqiqiy emas. */
object NamunaMalumot {
    val talaba = Talaba(
        ism = "Lola",
        familiya = "Istamova",
        kurs = 3,
        guruh = "D734-24-ATT",
        tugilganYil = 2005,
    )

    val kiritishlar = listOf(
        FanKiritish("Mobil dasturlash", 6, "86"),
        FanKiritish("Ma'lumotlar bazasi", 5, "91"),
        FanKiritish("Kompyuter tarmoqlari", 4, "74"),
        FanKiritish("Veb tizimlari", 3, "9O"), // "O" harfi: ataylab noto'g'ri qiymat
    )
}
