buildscript {
    dependencies {
        // AGP 9.2.1 приносит встроенный Kotlin 2.2.10. Поднимаем компилятор до 2.3.x,
        // чтобы он совпал с библиотеками (собраны под Kotlin 2.4). Это убирает рассинхрон
        // без форса stdlib. Потолок — 2.3.x: под 2.4 ещё нет KSP.
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.20")
    }
}

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.navigation.safeargs) apply false
}