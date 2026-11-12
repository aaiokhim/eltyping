plugins {
    `java-library`
}

// В core НЕТ JavaFX: любой import javafx.* здесь не скомпилируется.
// Библиотеки подключены через implementation, а не api, поэтому app их не видит
// и не может обратиться к SQLite, JNA или Jackson напрямую — только через интерфейсы core.
dependencies {
    implementation(libs.jackson.databind)   // чтение уроков и профилей клавиатуры из JSON
    implementation(libs.sqlite.jdbc)        // результаты, профиль, настройки
    implementation(libs.jna)                // вызов Tolk.dll
    implementation(libs.jna.platform)       // WinAPI: текущая раскладка (GetKeyboardLayout)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}
