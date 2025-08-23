@file:Suppress("UnstableApiUsage")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.aboutLibraries)
    alias(libs.plugins.ktlint)
}

val javaVersionCode =
    libs.versions.java.jvmTarget
        .get()
        .toInt()
val javaVersion = JavaVersion.toVersion(javaVersionCode)

android {
    namespace = "cz.lastaapps.languagetool"
    compileSdk = 36

    defaultConfig {
        applicationId = "cz.lastaapps.languagetool"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            isMinifyEnabled = false

            extra.set("alwaysUpdateBuildId", false)
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

private typealias KV = org.jetbrains.kotlin.gradle.dsl.KotlinVersion
kotlin {
    compilerOptions {
        languageVersion.set(
            KV.fromVersion(
                libs.versions.kotlin.language
                    .get(),
            ),
        )
        apiVersion.set(
            KV.fromVersion(
                libs.versions.kotlin.api
                    .get(),
            ),
        )

        freeCompilerArgs.addAll(
            listOf(
                "-opt-in=kotlin.ExperimentalStdlibApi",
                "-opt-in=kotlin.time.ExperimentalTime",
                "-Xwhen-guards",
                "-Xcontext-parameters",
                "-Xcontext-sensitive-resolution",
                "-Xannotation-target-all",
                "-Xnested-type-aliases",
                "-Xannotation-default-target=param-property",
            ),
        )
    }
}

java {
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersionCode))
    }
}

dependencies {

    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.arrowkt.bom))
    implementation(platform(libs.ktor.bom))

    implementation(libs.bundles.androidx.compose)
    implementation(libs.bundles.androidx.lifecycle)
    implementation(libs.bundles.arrowkt)
    implementation(libs.bundles.koin)
    implementation(libs.bundles.kotlinx)
    implementation(libs.bundles.ktor.client)

    implementation(libs.aboutLibraries.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.core)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.emoji2.core)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.google.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.kotest.runner)
    testImplementation(libs.kotest.assertions)
}

// Ktlint
ktlint {
    verbose.set(true)
    version.set(libs.versions.ktlintJar.get())
    enableExperimentalRules.set(true)
}

dependencies {
    "ktlintRuleset"(libs.ktlint.compose.rules)
}
