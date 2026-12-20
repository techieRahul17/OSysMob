plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("osysmob.quality")
}

android {
    configureAndroid(this)
    configureCompose(this)
    defaultConfig.targetSdk = catalog.version("targetSdk").toInt()
}
