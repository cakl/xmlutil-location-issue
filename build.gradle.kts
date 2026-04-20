plugins {
    kotlin("multiplatform") version "2.3.20"
    kotlin("plugin.serialization") version "2.3.20"
    id("com.android.library") version "8.12.0"
}

kotlin {
    androidTarget {
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
                }
            }
        }
    }

    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies {
            implementation("io.github.pdvrieze.xmlutil:serialization:1.0.0-SNAPSHOT")
            implementation(kotlin("test"))
        }
    }
}

android {
    namespace = "xmlutil.location.bug"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
