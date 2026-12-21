plugins {
    id("osysmob.android.library")
    id("osysmob.hilt")
    id("osysmob.room")
}

android {
    namespace = "com.osysmob.core.data"
}

dependencies {
    implementation(libs.androidx.core)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.mockk)
}
