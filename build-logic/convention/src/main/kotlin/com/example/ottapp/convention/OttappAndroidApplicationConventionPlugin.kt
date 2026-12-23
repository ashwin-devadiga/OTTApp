package com.example.ottapp.convention

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class OttappAndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            val libs = extensions.getByType<org.gradle.api.artifacts.VersionCatalogsExtension>().named("libs")
            val compileSdk = libs.findVersion("android-compileSdk").get().requiredVersion.toInt()
            val compileSdkMinor = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
            val minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()
            val targetSdk = libs.findVersion("android-targetSdk").get().requiredVersion.toInt()

            extensions.configure<ApplicationExtension> {
                compileSdk {
                    version = release(compileSdk) {
                        minorApiLevel = compileSdkMinor
                    }
                }
                defaultConfig {
                    this.minSdk = minSdk
                    this.targetSdk = targetSdk
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
                buildFeatures {
                    compose = true
                }
            }

            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
            }
        }
    }
}
