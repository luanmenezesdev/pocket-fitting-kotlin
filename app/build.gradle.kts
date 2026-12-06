plugins {
    id("com.android.application") version "9.1.1"
}

android {
    namespace = "br.com.pocketfitting"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.com.pocketfitting"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }
}
