import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("multiplatform") version "2.5.0"
    `maven-publish`
    signing
}

group = "moe.tabidachi.units"
version = "0.1.0"

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_1_8) }
    }
    js {
        nodejs()
        browser {
            testTask {
                useKarma { useChromeHeadless() }
            }
        }
    }
    linuxX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation("com.ionspin.kotlin:bignum:0.3.10")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(8)
}

apply(from = "central-publishing.gradle.kts")
