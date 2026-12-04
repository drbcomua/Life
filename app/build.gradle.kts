plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ua.com.b.Life"
    compileSdk = 37

    defaultConfig {
        applicationId = "ua.com.b.Life"
        minSdk = 21
        targetSdk = 37
        versionCode = 2
        versionName = "2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation(libs.junit)
}
