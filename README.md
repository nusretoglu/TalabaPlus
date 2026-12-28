# TalabaPlus

Talabaning shaxsiy o‘quv yordamchisi: fanlar ro‘yxati, baholar va GPA hisoblash, vazifalar (deadline) boshqaruvi, eslatmalar, ma’ruza audio/videolari va kamera orqali doska rasmini saqlash.

Loyiha «Mobil qurilmalarni dasturlash» fani davomida 15 ta laboratoriya ishida bosqichma-bosqich yaratiladi. Har bir laboratoriya ilovaga yangi modul qo‘shadi, natija Git'da `L1`, `L2` ... teglari bilan saqlanadi.

## Joriy holat: L2, ma’lumotlar modeli va GPA

Bajarilgan topshiriq darajasi: **3 (murakkab)**.

| Talab | Amalga oshirilgan joy |
|---|---|
| `Talaba` (nullable `telefon`) va `Fan` data class'lari | `model/Models.kt` |
| Yosh, 3 ta fanning oddiy o‘rtachasi | `util/GpaCalculator.kt`, `MainActivity.kt` |
| 4 ta fan uchun vaznli o‘rtacha: Σ(ball × kredit) / Σkredit | `GpaCalculator.vaznliOrtacha` |
| `toIntOrNull()` va `?:` bilan xavfsiz o‘girish, noto‘g‘ri qiymatlar soni | `GpaCalculator.ballgaOgir`, `MainActivity.bindResults` |
| Stipendiya sharti (`STIP_CHEGARA = 71`, `MIN_OTISH = 60`) | `GpaCalculator.stipendiyaBormi` |
| 4.0 shkala, `coerceIn(0.0, 4.0)` | `GpaCalculator.tortBallik` |
| `padEnd` bilan jadval: ekranda va Logcat'da | `GpaCalculator.jadval` |

Tug‘ilgan yil va ballar namunaviy. `"9O"` qiymati noto‘g‘ri kiritishni ko‘rsatish uchun ataylab qo‘yilgan.

| Talaba kartochkasi | Natijalar | Tungi mavzu |
|---|---|---|
| ![](docs/screenshots/L2/03-release-light.png) | ![](docs/screenshots/L2/03b-release-light-scrolled.png) | ![](docs/screenshots/L2/02b-debug-dark-scrolled.png) |

## L1, loyiha skeleti

Bajarilgan topshiriq darajasi: **3 (murakkab)**. U 1 va 2-daraja talablarini ham o‘z ichiga oladi.

| Talab | Amalga oshirilgan joy |
|---|---|
| Loyiha `TalabaPlus`, paket `uz.buxdtu.talabaplus`, minSdk 24 | `app/build.gradle.kts` |
| `app_name` va `welcome` o‘zbek tilida | `res/values/strings.xml` |
| ViewBinding yoqilgan, matn kod orqali o‘rnatiladi | `MainActivity.kt` |
| Ilova ikonkasi (adaptiv, mipmap) | `res/mipmap-anydpi-v26`, `res/drawable/ic_launcher_foreground.xml` |
| Universitet ranglari: to‘q ko‘k `#1F3A5F`, to‘q sariq `#F39200` | `res/values/colors.xml`, `themes.xml` |
| Logotip, ilova nomi, `BuildConfig.VERSION_NAME` | `activity_main.xml`, `MainActivity.kt` |
| Hayot sikli jurnali (`onStart`, `onResume`, `onPause`, ...) | `MainActivity.kt`, Logcat filtri `tag:TalabaPlus` |
| debug: `applicationIdSuffix = ".debug"`, `versionNameSuffix = "-dev"` | `app/build.gradle.kts` |
| Tungi mavzu ranglari | `res/values-night/` |
| Qurilma ma’lumotlari: `MANUFACTURER`, `MODEL`, `SDK_INT` | `DeviceInfo.kt` |
| Git, `.gitignore`, GitHub, `L1` tegi | shu repozitoriya |

Qo‘shimcha: Android 12+ splash-ekran (`core-splashscreen`), edge-to-edge (tizim panellari ostiga kirmaydi), kirish animatsiyasi (tizimda animatsiya o‘chirilgan bo‘lsa harakatlanmaydi), `DeviceInfo` uchun unit testlar, GitHub Actions'da avtomatik yig‘ish va emulyator skrinshotlari.

## Ekranlar

| Kunduzgi (debug) | Tungi (debug) | Release |
|---|---|---|
| ![](docs/screenshots/01-debug-light.png) | ![](docs/screenshots/02-debug-dark.png) | ![](docs/screenshots/03-release-light.png) |

Debug va release bir qurilmada yonma-yon (`TalabaPlus` va `TalabaPlus Dev`):

<img src="docs/screenshots/05-app-drawer.png" width="270" alt="Ilovalar ro‘yxati">

Skrinshotlar GitHub Actions'dagi Pixel 7 (API 34) emulyatorida avtomatik olingan.

## Ishga tushirish

**Android Studio:** File → Open → `TalabaPlus` papkasi → Gradle sinxronlangach Run (Shift+F10).

**Buyruq qatori** (JDK 17 va Android SDK kerak):

```bash
./gradlew testDebugUnitTest assembleDebug assembleRelease
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/release/app-release.apk
```

Ikkala APK bir qurilmada yonma-yon turadi: `TalabaPlus Dev` (debug) va `TalabaPlus` (release).

**GitHub Actions:** har push'da testlar, lint va yig‘ish bajariladi, so‘ng ilova API 34 emulyatorida ishga tushirilib skrinshotlar olinadi. `L*` tegi qo‘yilganda APK'lar Releases bo‘limiga joylanadi.

## Texnologiyalar

Kotlin 2.0 · Android Gradle Plugin 8.7 · Gradle 8.11 (Kotlin DSL, version catalog) · compileSdk/targetSdk 35 · minSdk 24 · XML Layout + ViewBinding · Material 3 · JDK 17

## 15 bosqichli reja

| # | Laboratoriya | Ilovaga qo‘shiladigan imkoniyat | Holat |
|---|---|---|---|
| L1 | Muhit va loyiha | Loyiha skeleti, mavzu, ikonka, debug/release, CI | bajarildi |
| L2 | O‘zgaruvchilar | Fan va baho modellari, GPA hisoblash formulasi | bajarildi |
| L3 | Shart va sikl | Baholarni harfli shkalaga o‘girish, semestr bo‘yicha jamlash | rejada |
| L4 | UI elementlar | Fan qo‘shish formasi: matn maydonlari, tugmalar, tanlovlar | rejada |
| L5 | Layoutlar | Bosh sahifa va fan kartochkalari maketi, turli ekran o‘lchamlari | rejada |
| L6 | Hodisalar | Bosish, uzun bosish, kiritishni tekshirish, xabarlar | rejada |
| L7 | Navigatsiya | Bir nechta ekran, pastki menyu, ekranlar orasida ma’lumot uzatish | rejada |
| L8 | Ro‘yxatlar | RecyclerView: fanlar va vazifalar ro‘yxati | rejada |
| L9 | Fayl va sozlama | SharedPreferences/DataStore: til, mavzu, foydalanuvchi sozlamalari | rejada |
| L10 | Ma’lumotlar bazasi | Room: fanlar, baholar, vazifalarni saqlash | rejada |
| L11 | Multimedia | Ma’ruza audio/videolarini ijro etish | rejada |
| L12 | Kamera, sensor | Doska rasmini kamera orqali olish va fanga biriktirish | rejada |
| L13 | Test, debugging | Unit va UI testlar, Logcat, Debugger, Profiler | rejada |
| L14 | Optimallashtirish | R8 minify, xotira va tezlik tahlili | rejada |
| L15 | Nashr, taqdimot | Release kaliti, AAB, Play Market sahifasi, taqdimot | rejada |
