package uz.buxdtu.talabaplus

import android.os.Build
import java.util.Locale

/**
 * Qurilma haqidagi ekranda ko'rsatiladigan ma'lumotlar.
 * Formatlash qoidalari Android'ga bog'liq emas, shuning uchun JVM testida tekshiriladi.
 */
data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val sdkInt: Int,
    val release: String,
) {
    companion object {
        fun fromBuild(): DeviceInfo = DeviceInfo(
            manufacturer = formatManufacturer(Build.MANUFACTURER),
            model = formatModel(Build.MANUFACTURER, Build.MODEL),
            sdkInt = Build.VERSION.SDK_INT,
            release = Build.VERSION.RELEASE.orEmpty(),
        )

        /** "samsung" -> "Samsung"; bo'sh qiymat -> "". */
        fun formatManufacturer(raw: String?): String {
            val value = raw?.trim().orEmpty()
            return value.replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase(Locale.ROOT) else char.toString()
            }
        }

        /** Model nomi ishlab chiqaruvchi bilan boshlansa, takrorlanmasligi uchun olib tashlanadi. */
        fun formatModel(manufacturer: String?, model: String?): String {
            val cleanModel = model?.trim().orEmpty()
            val cleanManufacturer = manufacturer?.trim().orEmpty()
            if (cleanManufacturer.isEmpty()) return cleanModel
            return if (cleanModel.startsWith(cleanManufacturer, ignoreCase = true)) {
                cleanModel.substring(cleanManufacturer.length).trim().ifEmpty { cleanModel }
            } else {
                cleanModel
            }
        }
    }
}
