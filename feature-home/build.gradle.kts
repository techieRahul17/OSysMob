plugins {
    id("osysmob.android.library.compose")
    id("osysmob.hilt")
}

android {
    namespace = "com.osysmob.feature.home"
}

dependencies {
    implementation(projects.coreData)
    implementation(projects.coreDesign)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.hilt.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
