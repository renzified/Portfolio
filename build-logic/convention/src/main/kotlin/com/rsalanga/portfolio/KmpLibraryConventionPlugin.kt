package com.rsalanga.portfolio

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Kotlin Multiplatform library targeting Android and iOS. Modules still set
 * their own `namespace` inside `kotlin { android { ... } }`.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("kotlin-multiplatform"))
            pluginManager.apply(libs.pluginId("android-kotlin-multiplatform-library"))
            configureCodeQuality()

            extensions.configure<KotlinMultiplatformExtension> {
                extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                    compileSdk = AndroidConfig.COMPILE_SDK
                    minSdk = AndroidConfig.MIN_SDK
                    compilerOptions {
                        jvmTarget.set(JvmTarget.fromTarget(AndroidConfig.JVM_TARGET.toString()))
                    }
                    // JVM tests: commonTest runs here too, so `./gradlew test` covers it without
                    // an iOS simulator. JVM-only tests (java.io.File) go in src/androidHostTest.
                    withHostTest {}
                    // Instrumented tests live in src/androidDeviceTest.
                    withDeviceTest {
                        instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                    }
                }

                iosArm64()
                iosSimulatorArm64()
            }

            // KMP has no `test` task, so CI's `./gradlew test` would skip this module.
            tasks.register("test") {
                group = "verification"
                description = "Runs the JVM host tests (commonTest + androidHostTest)."
                dependsOn("testAndroidHostTest")
            }

            dependencies {
                add("commonTestImplementation", libs.library("kotlin-test"))
                add("androidDeviceTestImplementation", libs.library("androidx-junit"))
                add("androidDeviceTestImplementation", libs.library("androidx-test-runner"))
            }
        }
    }
}
