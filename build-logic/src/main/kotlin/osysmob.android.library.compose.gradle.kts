plugins {
    id("osysmob.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    configureCompose(this)
}
