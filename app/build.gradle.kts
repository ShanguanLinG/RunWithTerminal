plugins {
    application
    id("org.graalvm.buildtools.native") version "0.11.0"
}

repositories {
    mavenCentral()
}

group = "com.runwithterminal"
version = "1.0.0"

val appName = "RunWithTerminal"
val nativeExecutableName = "$appName.exe"
val nativePortableDir = layout.buildDirectory.dir("native/portable")

dependencies {
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

application {
    mainClass = "com.runwithterminal.RunWithTerminalLauncher"
}

graalvmNative {
    toolchainDetection.set(false)
    metadataRepository {
        enabled.set(false)
    }
    binaries {
        named("main") {
            imageName.set(appName)
            mainClass.set(application.mainClass)
            fallback.set(false)
            buildArgs.addAll(
                "--no-fallback",
                "-O2",
                "-H:Name=$appName"
            )
        }
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

tasks.named<Jar>("jar") {
    archiveBaseName.set(appName)
    manifest {
        attributes["Main-Class"] = application.mainClass.get()
    }
}

fun writeWrapperScripts(outputDir: File, launcherFileName: String) {
    if (!outputDir.exists()) {
        return
    }

    val scriptBody = """
@echo off
set "RWT_CALLER_WORKING_DIR=%CD%"
"%~dp0$launcherFileName" %*
""".trimIndent() + System.lineSeparator()

    outputDir.resolve("runwithterminal.bat").writeText(scriptBody)
    outputDir.resolve("rwt.bat").writeText(scriptBody)
}

val nativePortable by tasks.registering(Sync::class) {
    dependsOn(tasks.named("nativeCompile"))
    into(nativePortableDir)
    from(layout.buildDirectory.file("native/nativeCompile/$nativeExecutableName"))
    doLast {
        writeWrapperScripts(destinationDir, nativeExecutableName)
    }
}

tasks.register<Zip>("nativePortableZip") {
    dependsOn(nativePortable)
    archiveBaseName.set(appName)
    archiveClassifier.set("native-portable")
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
    from(nativePortableDir)
}
