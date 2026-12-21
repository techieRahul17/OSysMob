plugins {
    id("com.google.devtools.ksp")
    id("androidx.room")
}

room {
    // Each database version is saved here and committed, so later versions can test their migrations.
    schemaDirectory("$projectDir/schemas")
}

// Migration tests read the saved versions.
extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    sourceSets.getByName("test").assets.directories.add("$projectDir/schemas")
}

dependencies {
    add("implementation", catalog.findLibrary("androidx-room-ktx").get())
    add("implementation", catalog.findLibrary("androidx-room-runtime").get())
    add("ksp", catalog.findLibrary("androidx-room-compiler").get())
    add("testImplementation", catalog.findLibrary("androidx-room-testing").get())
}
