plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "uz.buxdtu.talabaplus"
    compileSdk = 35

    defaultConfig {
        applicationId = "uz.buxdtu.talabaplus"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "0.2-L2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        // debug va release bir qurilmada yonma-yon o'rnatilishi uchun
        // debug paketiga ".debug" qo'shimchasi beriladi.
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-dev"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // O'quv loyihasi: release APK qurilmaga o'rnatilishi uchun debug kaliti bilan
            // imzolanadi. Play Market uchun alohida release kaliti yaratiladi (L15).
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        viewBinding = true   // L1 dan boshlab ViewBinding
        buildConfig = true   // BuildConfig.VERSION_NAME, BuildConfig.DEBUG uchun
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    testImplementation(libs.junit)
}
