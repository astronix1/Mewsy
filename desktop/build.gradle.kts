import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm")
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "com.mochyy.mochymusic.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Dmg, TargetFormat.Deb)
            packageName = "Mewsy"
            packageVersion = "1.0.0"
            description = "Mewsy desktop, based on Mochy Music by realidkroo (https://github.com/realidkroo/mochy-music)"
            vendor = "Mochy Music (forked from realidkroo/mochy-music)"

            macOS {
                iconFile.set(project.file("assets/mewsy-icon.icns"))
            }
            linux {
                iconFile.set(project.file("assets/mewsy-icon.png"))
            }
            windows {
                iconFile.set(project.file("assets/mewsy-icon.ico"))
                menuGroup = "Mewsy"
                perUserInstall = true
                upgradeUuid = "b9e2b21c-7e5c-4b4e-8f4d-3e8a7f9c1201"
            }
        }
    }
}

// Render the real Compose UI with offline fixtures, without launching a window or streaming audio.
tasks.register<JavaExec>("renderPreview") {
    group = "verification"
    description = "Render desktop previews and check primary UI interactions"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.mochyy.mochymusic.desktop.PreviewKt")
    systemProperty("java.awt.headless", "true")
    args(rootProject.file("previews").absolutePath)
}

tasks.register<JavaExec>("checkPlayback") {
    group = "verification"
    description = "Check native audio playback with a silent local sample"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.mochyy.mochymusic.desktop.PlaybackChecksKt")
}

tasks.register<JavaExec>("checkLiveServices") {
    group = "verification"
    description = "Opt-in check of live search and stream resolution"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.mochyy.mochymusic.desktop.LiveChecksKt")
}
