// Android app: composition root, the Glance widget and its daily worker.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

// Version of a release, given by release.yml (`-Ptimeflies.version=1.2.3`); none for a local build.
val releaseVersion: String? = providers.gradleProperty("timeflies.version").orNull

/** "1.2.3" → 10203 (minor and patch below 100). */
fun versionCodeOf(version: String): Int {
    val (major, minor, patch) = version.split('.').map(String::toInt)
    require(minor < 100 && patch < 100) { "Version $version: minor and patch must stay below 100" }
    return major * 10_000 + minor * 100 + patch
}

android {
    namespace = "io.github.fugeekies.timeflies.android"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.github.fugeekies.timeflies"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // 1.2.3 → 10203: always growing from one release to the next, so Android installs it over the old one.
        versionCode = releaseVersion?.let(::versionCodeOf) ?: 1
        versionName = releaseVersion ?: "0.0.0-dev"
        // Shown in Settings › À propos; null in a local build ("version de développement").
        buildConfigField("String", "RELEASE_VERSION", releaseVersion?.let { "\"$it\"" } ?: "null")
    }

    // The stable release key, from the repository secrets in release.yml (never in the code). Without it,
    // a local build is signed with the debug key.
    val keystore = providers.environmentVariable("ANDROID_KEYSTORE_FILE").orNull
    signingConfigs {
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            // R8 removes the unused code of the libraries: an APK of 11 MB in v0.1.0, mostly code (decision of
            // 16/11/2026, docs/architecture.md "Distribution"). The libraries bring their own keep rules.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Without the release key (a local build), the debug key: the reduced APK can be installed and tried
            // on an emulator. release.yml stops before building when the key is missing.
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    // Two ways to install TimeFlies on Android (docs/adr/0004-two-android-flavors.md): the APK of the GitHub releases,
    // which looks for its new versions there, and the bundle of the Play Store, which must not and has no Internet
    // permission. Same applicationId and same key: one installs over the other.
    flavorDimensions += "store"
    productFlavors {
        create("github") {
            dimension = "store"
            isDefault = true
        }
        create("play") { dimension = "store" }
    }

    // The language is chosen inside the app: the Play Store must deliver the five of them, not the phone's only.
    bundle {
        language { enableSplit = false }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Required by the Compose Preview support of editors (VS Code Kotlin extension, Android Studio).
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

// Compose Preview also needs unit tests enabled on every variant, release included.
androidComponents {
    beforeVariants { variant ->
        variant.hostTests[com.android.build.api.variant.HostTestBuilder.UNIT_TEST_TYPE]?.enable = true
    }
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
}

dependencies {
    implementation(projects.domain)
    implementation(projects.data)
    implementation(projects.ui)
    implementation(libs.androidx.activity.compose)
    // Home screen widget and its daily update (docs/design/screens/android-widget.md).
    implementation(libs.glance.appwidget)
    implementation(libs.androidx.work.runtime)
}
