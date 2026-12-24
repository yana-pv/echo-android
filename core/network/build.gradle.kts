plugins {
    alias(libs.plugins.android.library)
}

dependencies {
    api(libs.retrofit.core)
    implementation(libs.okhttp)
    implementation(libs.retrofit.serialization)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}

android {
    namespace = "com.yana.echo.core.network"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
