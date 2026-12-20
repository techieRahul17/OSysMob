plugins {
    id("osysmob.android.library")
    id("osysmob.hilt")
}

android {
    namespace = "com.osysmob.core.data"
}

dependencies {
    implementation(libs.androidx.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.mockk)
}
