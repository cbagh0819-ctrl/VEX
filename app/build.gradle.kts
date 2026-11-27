import java.util.Properties

System.setProperty("org.sqlite.tmpdir", "C:/Users/HP/AppData/Local/Temp")
System.setProperty("java.io.tmpdir", "C:/Users/HP/AppData/Local/Temp")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.vex.security"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vex.security"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "BACKEND_URL", "\"http://10.0.2.2:8000/\"")
    }

    signingConfigs {
        create("release") {
            val keystorePath = keystoreProps.getProperty("storeFile")
                ?: System.getenv("VEX_KEYSTORE_PATH")
            if (!keystorePath.isNullOrBlank()) {
                val resolvedFile = if (file(keystorePath).exists()) file(keystorePath) else rootProject.file(keystorePath)
                if (resolvedFile.exists()) {
                    storeFile = resolvedFile
                    storePassword = keystoreProps.getProperty("storePassword")
                        ?: System.getenv("VEX_STORE_PASSWORD")
                    keyAlias = keystoreProps.getProperty("keyAlias")
                        ?: System.getenv("VEX_KEY_ALIAS")
                    keyPassword = keystoreProps.getProperty("keyPassword")
                        ?: System.getenv("VEX_KEY_PASSWORD")
                }
            }
        }
    }

    buildTypes {
        release {
            val releaseSigning = signingConfigs.findByName("release")
            if (releaseSigning?.storeFile != null) {
                signingConfig = releaseSigning
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    jvmToolchain(17)
}

tasks.withType<org.jetbrains.kotlin.gradle.internal.KaptWithoutKotlincTask>().configureEach {
    kaptProcessJvmArgs.add("-Djava.io.tmpdir=C:/Users/HP/AppData/Local/Temp")
    kaptProcessJvmArgs.add("-Dorg.sqlite.tmpdir=C:/Users/HP/AppData/Local/Temp")
}

dependencies {
    implementation("androidx.work:work-runtime-ktx:2.10.1")
    // Room Database
    val roomVersion = "2.7.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ViewModel + Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    // TFLite for AI photo/video detection
    implementation("org.tensorflow:tensorflow-lite:2.16.1")
    implementation("org.tensorflow:tensorflow-lite-support:0.4.4") {
        exclude(group = "org.tensorflow", module = "tensorflow-lite-support-api")
    }

    // ML Kit Face Detection (offline)
    implementation("com.google.mlkit:face-detection:16.1.5")

    // Metadata extractor (EXIF / IPTC / XMP)
    implementation("com.drewnoakes:metadata-extractor:2.19.0")

    // APK parser (deeper APK manifest analysis)
    implementation("net.dongliu:apk-parser:2.6.10")

    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("androidx.camera:camera-core:1.4.1")
    implementation("androidx.camera:camera-camera2:1.4.1")
    implementation("androidx.camera:camera-lifecycle:1.4.1")
    implementation("androidx.camera:camera-view:1.4.1")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}