plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.ticketassist"
    compileSdk = 36 // [仮]

    defaultConfig {
        applicationId = "com.example.ticketassist"
        minSdk = 31 // [仮] Autofill のインライン候補は API 30 以降
        targetSdk = 36 // [仮]
        versionCode = 1
        versionName = "0.1.0-poc"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

// 実行時依存なし(AppCompat 等も使わない)。INTERNET 権限は付けない。
dependencies {
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
