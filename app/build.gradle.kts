plugins {
    id("osysmob.android.application")
    id("osysmob.hilt")
}

android {
    namespace = "com.osysmob"

    defaultConfig {
        applicationId = "com.osysmob"
        versionCode = 1
        versionName = "0.0.1-dev"
    }
}

dependencies {
    implementation(projects.coreData)
    implementation(projects.coreDesign)
    implementation(projects.featureCommand)
    implementation(projects.featureDrawer)
    implementation(projects.featureHome)
    implementation(projects.featureTheme)
    implementation(libs.androidx.activity.compose)
}
