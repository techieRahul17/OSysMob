plugins {
    id("com.google.devtools.ksp")
    id("androidx.room")
}

room {
    // Each database version is saved here and committed, so later versions can test their migrations.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("implementation", catalog.findLibrary("androidx-room-ktx").get())
    add("implementation", catalog.findLibrary("androidx-room-runtime").get())
    add("ksp", catalog.findLibrary("androidx-room-compiler").get())
}
