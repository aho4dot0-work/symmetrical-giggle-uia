import java.util.Properties
import org.gradle.api.GradleException

plugins {
    alias(libs.plugins.android.application)
}

// Apply Firebase resource generation only when the private project configuration is present.
// CI and contributors without Firebase credentials can still compile and run local unit tests.
if (file("google-services.json").isFile) {
    apply(plugin = "com.google.gms.google-services")
}

val configuredApiBaseUrlProvider = providers.environmentVariable("CHATAPP_API_BASE_URL")
    .orElse(providers.gradleProperty("chatappApiBaseUrl"))
    .orElse(providers.gradleProperty("chatAppApiBaseUrl"))

val apiBaseUrlProvider = configuredApiBaseUrlProvider
    .orElse("http://10.0.2.2:8081/")

val validateReleaseApiBaseUrl = tasks.register("validateReleaseApiBaseUrl") {
    group = "verification"
    description = "Requires an HTTPS API endpoint for Android Release builds."

    doLast {
        val configuredApiBaseUrl = configuredApiBaseUrlProvider.orNull?.trim()
            ?: throw GradleException(
                "CHATAPP_API_BASE_URL must be set to an HTTPS endpoint for Release builds."
            )

        if (!configuredApiBaseUrl.startsWith("https://", ignoreCase = true)) {
            throw GradleException(
                "Release builds require CHATAPP_API_BASE_URL to use HTTPS."
            )
        }
    }
}

tasks.configureEach {
    if (name == "preReleaseBuild") {
        dependsOn(validateReleaseApiBaseUrl)
    }
}

android {
    namespace = "com.app.chatapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.app.chatapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val apiBaseUrl = apiBaseUrlProvider.get().trim().let { value ->
            if (value.endsWith("/")) value else "$value/"
        }

        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")

        val localProperties = Properties().apply {
            val localPropertiesFile = rootProject.file("local.properties")
            if (localPropertiesFile.exists()) {
                localPropertiesFile.inputStream().use { load(it) }
            }
        }

        val googleWebClientId = providers.gradleProperty("google.web_client_id").orNull
            ?: providers.environmentVariable("GOOGLE_WEB_CLIENT_ID").orNull
            ?: localProperties.getProperty("google.web_client_id")

        if (googleWebClientId == null) {
            throw GradleException(
                "google.web_client_id is missing. " +
                "Please add 'google.web_client_id=YOUR_ID' to local.properties in the android directory " +
                "or set the GOOGLE_WEB_CLIENT_ID environment variable."
            )
        }

        resValue("string", "default_web_client_id", googleWebClientId)

        val giphyApiKey = providers.gradleProperty("giphy.api_key").orNull
            ?: providers.environmentVariable("GIPHY_API_KEY").orNull
            ?: localProperties.getProperty("giphy.api_key") ?: ""

        val klipyApiKey = providers.gradleProperty("klipy.api_key").orNull
            ?: providers.environmentVariable("KLIPY_API_KEY").orNull
            ?: localProperties.getProperty("klipy.api_key") ?: ""

        buildConfigField("String", "GIPHY_API_KEY", "\"$giphyApiKey\"")
        buildConfigField("String", "KLIPY_API_KEY", "\"$klipyApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures {
        buildConfig = true
        resValues = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.gson)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.swiperefreshlayout)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.room.runtime)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.security.crypto)
    implementation(libs.dagger)
    implementation(libs.glide)
    implementation(libs.glide.okhttp3)
    implementation(libs.photoview)
    annotationProcessor(libs.glide.compiler)

    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    annotationProcessor(libs.dagger.compiler)
    annotationProcessor(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation("org.mockito:mockito-core:5.14.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.11.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    implementation(platform("com.google.firebase:firebase-bom:34.14.1"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.android.gms:play-services-auth:21.2.0")
    implementation("com.google.android.gms:play-services-base:18.5.0")
    implementation("com.google.android.gms:play-services-tasks:18.2.0")
}
