@file:Suppress("UnstableApiUsage")

plugins {
    id("com.android.application")
}

setupApp()

android {
    defaultConfig {
        applicationId = "fr.husi.uof"
        splits.abi {
            reset()
            include(
                "arm64-v8a",
                "armeabi-v7a",
                "x86_64",
                "x86",
            )
        }
        // Keep equal to ANDROID_NDK_VERSION in buildScript/init/version.sh.
        ndkVersion = "30.0.16248370"
    }
    signingConfigs {
        create("uofRelease") {
            val ksPath = System.getenv("UOF_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("UOF_KEYSTORE_PASS")
                keyAlias = System.getenv("UOF_KEY_ALIAS")
                keyPassword = System.getenv("UOF_KEY_PASS")
            }
        }
    }
    buildTypes {
        getByName("release") {
            if (!System.getenv("UOF_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("uofRelease")
            }
        }
    }
    productFlavors.configureEach {
        if (!System.getenv("UOF_KEYSTORE_PATH").isNullOrBlank()) {
            signingConfig = signingConfigs.getByName("uofRelease")
        }
    }
    // The Bouncy Castle provider, TLS and utility JARs carry the same license.
    packaging.resources.pickFirsts += "META-INF/LICENSE.md"
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
    bundle {
        language {
            enableSplit = false
        }
    }
    buildFeatures {
        buildConfig = false
    }
    namespace = "fr.husi"
    compileOptions {
        // kotlinx-datetime runs on java.time, which Android only ships from API 26.
        isCoreLibraryDesugaringEnabled = true
    }
}

dependencies {
    coreLibraryDesugaring(libs.android.desugar.jdk.libs)
    implementation(project(":composeApp"))
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.room.runtime)
}
