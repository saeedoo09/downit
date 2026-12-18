@file:Suppress("UnstableApiUsage")

import com.android.build.api.variant.FilterConfiguration
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.room)
    alias(libs.plugins.ktfmt.gradle)
}

val keystorePropertiesFile: File = rootProject.file("keystore.properties")

val splitApks = !project.hasProperty("noSplits")

val abiFilterList = (properties["ABI_FILTERS"] as? String ?: "arm64-v8a").split(';')

val abiCodes = mapOf("armeabi-v7a" to 1, "arm64-v8a" to 2, "x86" to 3, "x86_64" to 4)


android {
    compileSdk = 35

    // Release signing: CI passes SIGNING_* env vars (from GitHub Secrets); locally a
    // keystore.properties file works too. Without either, the APK is left unsigned.
    // Half-filled settings stop the build with a clear message instead of a broken APK.
    val keystoreProperties = Properties()
    if (keystorePropertiesFile.exists()) {
        FileInputStream(keystorePropertiesFile).use { keystoreProperties.load(it) }
    }
    val signing: Map<String, String>? =
        when {
            System.getenv("SIGNING_STORE_FILE") != null ->
                mapOf(
                    "storeFile" to System.getenv("SIGNING_STORE_FILE"),
                    "storePassword" to System.getenv("SIGNING_STORE_PASSWORD"),
                    "keyAlias" to System.getenv("SIGNING_KEY_ALIAS"),
                    "keyPassword" to System.getenv("SIGNING_KEY_PASSWORD"),
                ).mapValues { it.value.orEmpty() }
            keystorePropertiesFile.exists() ->
                listOf("storeFile", "storePassword", "keyAlias", "keyPassword").associateWith {
                    keystoreProperties.getProperty(it).orEmpty()
                }
            else -> null
        }
    signing?.filterValues { it.isBlank() }?.keys?.takeIf { it.isNotEmpty() }?.let { missing ->
        throw GradleException("Release signing is missing: ${missing.joinToString()}")
    }
    signing?.let { s ->
        if (!file(s.getValue("storeFile")).exists())
            throw GradleException("Release keystore not found: ${s.getValue("storeFile")}")
        signingConfigs {
            create("release") {
                storeFile = file(s.getValue("storeFile"))
                storePassword = s.getValue("storePassword")
                keyAlias = s.getValue("keyAlias")
                keyPassword = s.getValue("keyPassword")
            }
        }
    } ?: logger.warn("No signing config (SIGNING_* env or keystore.properties): release APK will be unsigned")
    val hasSigning = signing != null

    buildFeatures { buildConfig = true }

    // Where anonymous "site X failed" reports go (a Cloudflare Worker, see scripts/report-worker.js).
    // Not a secret; empty disables reporting.
    val reportUrl = (project.findProperty("REPORT_URL") as String?) ?: System.getenv("REPORT_URL") ?: ""

    defaultConfig {
        applicationId = "com.mo3gza.downit"
        minSdk = 24
        targetSdk = 35
        versionCode = AppVersion.CODE
        buildConfigField("String", "REPORT_URL", "\"$reportUrl\"")

        versionName = AppVersion.NAME
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }

        if (splitApks) {
            splits {
                abi {
                    isEnable = true
                    reset()
                    // One build for the owner's phone only (arm64): no other ABIs, no universal APK.
                    include("arm64-v8a")
                    isUniversalApk = false
                }
            }
        } else {
            ndk { abiFilters.addAll(abiFilterList) }
        }
    }

    room { schemaDirectory("$projectDir/schemas") }
    ksp { arg("room.incremental", "true") }

    androidComponents {
        onVariants { variant ->
            variant.outputs.forEach { output ->
                val name =
                    if (splitApks) {
                        output.filters
                            .find { it.filterType == FilterConfiguration.FilterType.ABI }
                            ?.identifier
                    } else {
                        abiFilterList.firstOrNull()
                    }

                val baseAbiCode = abiCodes[name]

                if (baseAbiCode != null) {
                    output.versionCode.set(baseAbiCode + (output.versionCode.get() ?: 0))
                }
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (hasSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    flavorDimensions += "publishChannel"

    productFlavors {
        create("generic") {
            dimension = "publishChannel"
            isDefault = true
        }

        create("githubPreview") {
            dimension = "publishChannel"
            applicationIdSuffix = ".preview"
        }

        create("fdroid") {
            dimension = "publishChannel"
            versionName = "${AppVersion.NAME}-(F-Droid)"
        }
    }

    lint { disable.addAll(listOf("MissingTranslation", "ExtraTranslation", "MissingQuantity")) }

    applicationVariants.all {
        outputs.all {
            (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl).outputFileName =
                "Downit-${defaultConfig.versionName}-${name}.apk"
        }
    }

    kotlinOptions { freeCompilerArgs = freeCompilerArgs + "-opt-in=kotlin.RequiresOptIn" }

    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
        jniLibs.useLegacyPackaging = true
    }
    androidResources { generateLocaleConfig = true }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                // Robolectric fetches its android-all jars itself unless a local cache is given.
                System.getenv("ROBOLECTRIC_DEPS_DIR")?.let { dir ->
                    it.systemProperty("robolectric.offline", "true")
                    it.systemProperty("robolectric.dependency.dir", dir)
                }
                System.getenv("SCREENSHOT_DIR")?.let { dir -> it.systemProperty("downit.screenshots", dir) }
            }
        }
    }

    namespace = "com.mo3gza.downit"
}

ktfmt { kotlinLangStyle() }

kotlin { jvmToolchain(21) }

dependencies {
    implementation(project(":color"))

    implementation(libs.bundles.core)

    implementation(libs.androidx.lifecycle.runtimeCompose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.androidxCompose)
    implementation(libs.bundles.accompanist)

    implementation(libs.coil.kt.compose)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.okhttp)

    implementation(libs.haze)

    implementation(libs.bundles.youtubedlAndroid)

    implementation(libs.mmkv)

    testImplementation(libs.junit4)
    testImplementation("org.robolectric:robolectric:4.15.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation(libs.androidx.test.ext)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
