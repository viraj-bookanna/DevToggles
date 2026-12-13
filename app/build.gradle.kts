plugins {
    id("com.android.application") version "9.4.0"
}

android {
    namespace = "lk.live.devtoggle"
    compileSdk = 37

    defaultConfig {
        applicationId = "lk.live.devtoggle"
        // 26: adaptive launcher icons (mipmap-anydpi-v26) are the newest thing used,
        // and going legacy-PNG-free keeps the APK tiny. Quick-settings tiles only need 24.
        targetSdk = 28
        minSdk = 26
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("key") {
            storeFile = file("key.jks")
            storePassword = "devtoggle"
            keyAlias = "devtoggle"
            keyPassword = "devtoggle"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("key")
        }
    }

    // AGP 9 removed the old applicationVariants API; this is the replacement.
    androidComponents {
        onVariants { variant ->
            variant.outputs.forEach { output ->
                output.outputFileName.set("devtoggle.apk")
            }
        }
    }

    lint {
        checkReleaseBuilds = false
    }
}
