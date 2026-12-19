// Build rules shared by every module live in build-logic/ as convention plugins.

tasks.register("verify") {
    group = "verification"
    description = "Runs every check that CI runs: formatting, static analysis, lint, tests and the debug APK."
    dependsOn(
        subprojects.map { "${it.path}:ktlintCheck" },
        subprojects.map { "${it.path}:detekt" },
        subprojects.map { "${it.path}:testDebugUnitTest" },
        // checkDependencies makes this one report cover the library modules too.
        ":app:lintDebug",
        ":app:assembleDebug",
    )
}
