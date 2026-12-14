buildscript {
    repositories { google() }
    dependencies {
        // Newer D8/R8 than AGP 8.5.2 bundles; see docs/niagara-parity/00-README.md (00-A).
        classpath("com.android.tools:r8:8.7.18")
    }
}

plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
}
