plugins {
    id("osysmob.android.library")
}

android {
    namespace = "com.osysmob.feature.home"
}

dependencies {
    implementation(projects.coreDesign)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
}
