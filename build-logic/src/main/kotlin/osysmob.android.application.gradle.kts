plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("osysmob.quality")
}

android {
    configureAndroidCompose(this)
    defaultConfig.targetSdk = catalog.version("targetSdk").toInt()
}
