import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("org.jetbrains.compose") version "1.13.0"
}

// CI passes the run number so every installer is a newer version than the last.
val buildNumber = (System.getenv("BUILD_NUMBER") ?: "1").toInt()
val appVersion = "1.0.$buildNumber"

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("org.json:json:20240303")

    testImplementation("junit:junit:4.13.2")
    testImplementation(kotlin("test"))
}

// The version shown in Settings.
val genVersion by tasks.registering {
    val out = layout.buildDirectory.dir("generated/version")
    outputs.dir(out)
    doLast {
        val f = out.get().file("io/github/akrishna87/selavu/Version.kt").asFile
        f.parentFile.mkdirs()
        f.writeText("package io.github.akrishna87.selavu\n\nconst val APP_VERSION = \"$appVersion\"\n")
    }
}
sourceSets.main { kotlin.srcDir(genVersion) }

tasks.test { useJUnit() }

compose.desktop {
    application {
        mainClass = "io.github.akrishna87.selavu.MainKt"
        // Shrinking isn't worth the risk of ProGuard breaking Compose or org.json at runtime.
        buildTypes.release.proguard { isEnabled.set(false) }
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "Selavu"
            packageVersion = appVersion
            description = "Selavu: an expense manager. Everything stays on your PC."
            vendor = "Selavu"
            windows {
                menuGroup = "Selavu"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                // A fixed id so each new installer upgrades the last one.
                upgradeUuid = "6f3d2c1e-4b8a-4e0a-9a53-5d1c7b2e8f41"
                iconFile.set(project.file("packaging/selavu.ico"))
            }
        }
    }
}
