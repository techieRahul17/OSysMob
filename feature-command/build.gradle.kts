plugins {
    id("osysmob.android.library.compose")
}

android {
    namespace = "com.osysmob.feature.command"
}

dependencies {
    implementation(projects.coreDesign)
    implementation(libs.androidx.activity.compose)
}
