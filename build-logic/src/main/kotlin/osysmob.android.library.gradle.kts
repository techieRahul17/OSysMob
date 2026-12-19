plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("osysmob.quality")
}

android {
    configureAndroidCompose(this)
}
