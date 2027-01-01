plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.vghost.dairysathiapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.vghost.dairysathiapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            manifestPlaceholders["firebase_crashlytics_collection_enabled"] = "false"
            manifestPlaceholders["firebase_analytics_collection_deactivated"] = "true"
        }
        create("staging") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".staging"
            matchingFallbacks += listOf("debug")
            manifestPlaceholders["firebase_crashlytics_collection_enabled"] = "false"
            manifestPlaceholders["firebase_analytics_collection_deactivated"] = "true"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // Signed with the debug key so the release APK installs too; use your own key to publish
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    sourceSets {
        getByName("androidTest").assets.srcDir("$projectDir/schemas")
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
            }
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
    arg("room.expandProjection", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.tink.android)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.register("verifyApkSizeBudget") {
    group = "verification"
    description = "Checks release APK size against 14 MB warn / 15 MB fail / 20 MB escalation budget."
    doLast {
        val apkDir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
        val apk = apkDir.listFiles { f -> f.isFile && f.extension == "apk" }?.maxByOrNull { it.length() }
            ?: throw GradleException("No release APK found in $apkDir. Run assembleRelease first.")
        val bytes = apk.length()
        val mb = bytes / (1024.0 * 1024.0)
        val warnBytes = 14L * 1024L * 1024L
        val failBytes = 15L * 1024L * 1024L
        val escBytes = 20L * 1024L * 1024L
        logger.lifecycle(String.format("Release APK %s: %.2f MB (%d bytes)", apk.name, mb, bytes))
        when {
            bytes > escBytes -> throw GradleException(
                String.format("ESCALATION: Release APK %.2f MB exceeds 20 MB escalation limit.", mb)
            )
            bytes > failBytes -> throw GradleException(
                String.format("Release APK %.2f MB exceeds 15 MB budget.", mb)
            )
            bytes > warnBytes -> logger.warn(
                String.format("WARNING: Release APK %.2f MB exceeds 14 MB warning threshold.", mb)
            )
        }
    }
}
