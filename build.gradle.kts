plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(ktorLibs.plugins.ktor) apply false
    alias(libs.plugins.ktlint) apply false
}

allprojects {
    group = "com.leaoettel.ktorlibraryservice"
    version = "1.0.0-SNAPSHOT"

    apply(plugin = "org.jlleitschuh.gradle.ktlint")
}
