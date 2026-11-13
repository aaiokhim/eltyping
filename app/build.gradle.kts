plugins {
    application
    alias(libs.plugins.javafx)
}

javafx {
    version = libs.versions.javafx.get()
    modules = listOf("javafx.controls")
}

dependencies {
    implementation(project(":core"))   // app зависит от core, обратной зависимости нет

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

application {
    // Запуск через отдельный класс без JavaFX — пригодится для установщика (jpackage)
    mainClass.set("ru.eltyping.app.Launcher")
}

// Настройки только для запуска из среды разработки: gradlew :app:run

tasks.named<JavaExec>("run") {
    jvmArgs(
        "-Dfile.encoding=UTF-8",
        "-Deltyping.stubs=true"
    )

    if (System.getProperty("os.name").startsWith("Windows")) {
        val nativeDir = project(":core")
            .file("native/windows-x64")

        jvmArgs(
            "-Djava.library.path=${nativeDir.absolutePath}",
            "-Deltyping.tolk=true"
        )

        environment(
            "PATH",
            nativeDir.absolutePath +
                File.pathSeparator +
                (System.getenv("PATH") ?: "")
        )
    }
}
