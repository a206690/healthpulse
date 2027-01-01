// Top-level build file. Plugin versions are declared once here.
// AGP 9 has built-in Kotlin support, so the separate kotlin-android plugin is not needed.
plugins {
    id("com.android.application") version "9.4.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
