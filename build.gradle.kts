// Loyiha darajasidagi Gradle fayli: pluginlar shu yerda e'lon qilinadi,
// modullarda esa faqat qo'llaniladi.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}
