plugins {
    `java-library`
}

// В core НЕТ JavaFX: любой import javafx.* здесь не скомпилируется.
// Библиотеки подключены через implementation, а не api, поэтому app их не видит
// и не может обратиться к SQLite, JNA или Jackson напрямую — только через интерфейсы core.
dependencies {
    implementation(libs.jackson.databind)
    implementation(libs.sqlite.jdbc)
    implementation(libs.jna)
    implementation(libs.jna.platform)

    // Java-обёртка для Tolk
    implementation(files("libs/Tolk.jar"))

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

tasks.register<JavaExec>("tolkSmokeTest") {
    group = "verification"
    description = "Проверка Tolk с NVDA"

    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("ru.eltyping.core.speech.TolkSmokeTest")

    val nativeDir = file("native/windows-x64")

    systemProperty(
        "java.library.path",
        nativeDir.absolutePath
    )

    workingDir = nativeDir

    environment(
        "PATH",
        nativeDir.absolutePath +
            File.pathSeparator +
            (System.getenv("PATH") ?: "")
    )
}
