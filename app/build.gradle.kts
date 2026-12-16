plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.vplusstudio.kanjilink"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.vplusstudio.kanjilink"
        minSdk = 26
        targetSdk = 36
        // CI passes VERSION_CODE (run number + offset); local builds use 1.
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = "0.3.1"
    }

    signingConfigs {
        create("release") {
            val ks = System.getenv("KEYSTORE_PATH")
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Native debug symbols in the AAB, so Play can symbolicate crashes and ANRs.
            ndk { debugSymbolLevel = "FULL" }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (System.getenv("KEYSTORE_PATH") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    // Lists the app's languages for Android 13+ (Settings > Apps > Kanjilink > Language).
    androidResources { generateLocaleConfig = true }
    // Every language ships in the base APK: Play installs only the phone's languages otherwise,
    // and a language picked for the app alone (Android 13+ or in-app) would show English text.
    bundle { language { enableSplit = false } }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("androidx.work:work-runtime-ktx:2.10.2")
    implementation("com.android.billingclient:billing-ktx:8.3.0")
    // Google Play in-app review sheet (RatingPrompt).
    implementation("com.google.android.play:review:2.0.2")
    // Billing pulls in an old androidx.fragment; ActivityResult APIs need 1.3.0+ (lint blocks release otherwise).
    implementation("androidx.fragment:fragment-ktx:1.8.8")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.15.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// Robolectric's own downloader does not use the build's proxy settings, so Gradle fetches
// the Android runtime jar and the tests run Robolectric in offline mode.
val robolectricRuntime: Configuration by configurations.creating
dependencies {
    robolectricRuntime("org.robolectric:android-all-instrumented:15-robolectric-12650502-i7")
}
val robolectricJars = layout.buildDirectory.dir("robolectric-jars")
val copyRobolectricJars by tasks.registering(Copy::class) {
    from(robolectricRuntime)
    into(robolectricJars)
}
tasks.withType<Test>().configureEach {
    dependsOn(copyRobolectricJars)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricJars.get().asFile.absolutePath)
}
