import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
    implementation(libs.compose.components.resources)
}

compose.desktop {
    application {
        mainClass = "com.soiadmahedi.qurantask.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb)
            packageName = "Quran Task"
            packageVersion = "1.0.0"
            description = "Offline Noble Quran Reader & Reading Task Tracker"
            vendor = "Soiad Mahedi"

            windows {
                menuGroup = "Quran Task"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "9f4d7b2a-3c81-4e6a-9a15-8b2d4c7e1026"
                iconFile.set(project.file("src/main/resources/icons/icon.ico"))
            }
            macOS {
                iconFile.set(project.file("src/main/resources/icons/icon.icns"))
            }
            linux {
                iconFile.set(project.file("src/main/resources/icons/icon.png"))
            }
        }
    }
}

fun configureCustomWixPackaging(
    project: Project,
    typeStr: String,
    destDir: File,
) {
    val buildDir = project.layout.buildDirectory.get().asFile
    val wixResourcesDir = project.file("wix-resources")
    val appImageDir = buildDir.resolve("compose/binaries/main/app/Quran Task")
    destDir.mkdirs()

    val resolvedWixDir = buildDir.resolve("compose/tmp/wix-custom")
    resolvedWixDir.mkdirs()
    val resolvedMainWxs = wixResourcesDir.resolve("main.wxs").readText()
        .replace("__WIX_DIR__", wixResourcesDir.absolutePath)
    resolvedWixDir.resolve("main.wxs").writeText(resolvedMainWxs)

    val jpackageExe = File(System.getProperty("java.home"), "bin/jpackage.exe")
    val wixDir = project.rootProject.layout.buildDirectory.dir("wix311").get().asFile
    val cmd = listOf(
        jpackageExe.absolutePath,
        "--type", typeStr,
        "--app-image", appImageDir.absolutePath,
        "--resource-dir", resolvedWixDir.absolutePath,
        "--dest", destDir.absolutePath,
        "--name", "Quran Task",
        "--app-version", "1.0.0",
        "--vendor", "Soiad Mahedi",
        "--description", "Offline Noble Quran Reader & Reading Task Tracker",
        "--icon", project.file("src/main/resources/icons/icon.ico").absolutePath,
        "--license-file", wixResourcesDir.resolve("license.rtf").absolutePath,
        "--about-url", "https://soiadmahedi.top/",
        "--win-help-url", "https://github.com/soiadmahedi/QuranTask/blob/main/PRIVACY.md",
        "--win-update-url", "https://github.com/soiadmahedi/QuranTask/releases",
        "--win-dir-chooser",
        "--win-per-user-install",
        "--win-shortcut",
        "--win-menu",
        "--win-menu-group", "Quran Task",
        "--win-upgrade-uuid", "9f4d7b2a-3c81-4e6a-9a15-8b2d4c7e1026",
    )
    val pb = ProcessBuilder(cmd).inheritIO()
    val env = pb.environment()
    env["PATH"] = "${wixDir.absolutePath};${env["PATH"].orEmpty()}"
    val exit = pb.start().waitFor()
    if (exit != 0) {
        error("jpackage failed with exit code $exit for $typeStr")
    }
}

val releaseOutDir = layout.buildDirectory.dir("windows-release")

val packageCustomMsi = tasks.register("packageCustomMsi") {
    group = "compose desktop"
    dependsOn("createDistributable", ":unzipWix")
    inputs.dir(project.file("wix-resources"))
    doLast {
        val outDir = releaseOutDir.get().asFile
        outDir.resolve("Quran Task-1.0.0.msi").delete()
        configureCustomWixPackaging(project, "msi", outDir)
    }
}

val packageCustomExe = tasks.register("packageCustomExe") {
    group = "compose desktop"
    dependsOn("createDistributable", ":unzipWix")
    inputs.dir(project.file("wix-resources"))
    doLast {
        val outDir = releaseOutDir.get().asFile
        outDir.resolve("Quran Task-1.0.0.exe").delete()
        configureCustomWixPackaging(project, "exe", outDir)
    }
}

val packagePortableZip = tasks.register<Zip>("packagePortableZip") {
    dependsOn("createDistributable")
    val appVersion = compose.desktop.application.nativeDistributions.packageVersion ?: "1.0.0"
    from(layout.buildDirectory.dir("compose/binaries/main/app")) {
        include("Quran Task/**")
    }
    archiveFileName.set("Quran-Task-$appVersion-windows-portable.zip")
    destinationDirectory.set(releaseOutDir)
}

tasks.register("packageAllWindows") {
    group = "compose desktop"
    description = "Build Windows MSI, EXE, and Portable ZIP distributions"
    dependsOn(packageCustomMsi, packageCustomExe, packagePortableZip)
}