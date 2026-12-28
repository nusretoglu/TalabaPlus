package uz.buxdtu.talabaplus.model

/** Talaba haqidagi ma'lumotlar. Telefon majburiy emas, shuning uchun turi nullable. */
data class Talaba(
    val ism: String,
    val familiya: String,
    var kurs: Int,
    val guruh: String,
    val tugilganYil: Int,
    val telefon: String? = null,
)

/** Fan: nomi, krediti va 100 ballik tizimdagi bali. */
data class Fan(
    val nomi: String,
    val kredit: Int,
    val ball: Int,
)
