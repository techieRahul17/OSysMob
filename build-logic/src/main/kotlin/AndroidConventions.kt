import com.android.build.api.dsl.CommonExtension
import java.time.Duration
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

private const val TEST_TIMEOUT_MINUTES = 5L

/** Settings that are identical for the application and for every library module. */
internal fun Project.configureAndroid(android: CommonExtension) {
    android.apply {
        compileSdk = catalog.version("compileSdk").toInt()
        defaultConfig.minSdk = catalog.version("minSdk").toInt()

        compileOptions.sourceCompatibility = JavaVersion.VERSION_17
        compileOptions.targetCompatibility = JavaVersion.VERSION_17

        // Robolectric needs the merged resources and manifest.
        testOptions.unitTests.isIncludeAndroidResources = true
        // Robolectric fails when its Android jars are in a path with spaces, such as C:\Users\First Last\.m2.
        val robolectricJars = rootProject.layout.projectDirectory.dir(".gradle/robolectric").asFile.path
        testOptions.unitTests.all {
            it.systemProperty("maven.repo.local", robolectricJars)
            // A test that hangs must fail instead of blocking the build.
            it.timeout.set(Duration.ofMinutes(TEST_TIMEOUT_MINUTES))
        }

        lint.warningsAsErrors = true
        lint.checkDependencies = true
        // Version updates are handled by Dependabot, so a new release must not break the build.
        lint.disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }

    dependencies {
        add("testImplementation", catalog.findBundle("unit-test").get())
    }
}

/** Adds Compose to a module that draws UI. */
internal fun Project.configureCompose(android: CommonExtension) {
    android.buildFeatures.compose = true

    dependencies {
        val composeBom = platform(catalog.findLibrary("androidx-compose-bom").get())
        add("implementation", composeBom)
        add("implementation", catalog.findBundle("compose").get())
        add("debugImplementation", composeBom)
        add("debugImplementation", catalog.findLibrary("androidx-compose-ui-tooling").get())
        add("debugImplementation", catalog.findLibrary("androidx-compose-ui-test-manifest").get())
        add("testImplementation", composeBom)
        add("testImplementation", catalog.findLibrary("androidx-compose-ui-test-junit4").get())
    }
}
