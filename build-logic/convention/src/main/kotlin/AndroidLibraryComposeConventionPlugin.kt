import com.android.build.gradle.LibraryExtension
import com.dpconde.weathertracker.buildlogic.configureAndroidCompose
import com.dpconde.weathertracker.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager){
                apply("com.android.library")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            dependencies {
                add("implementation", libs.findLibrary("androidx.compose.bom").get())
                add("implementation", libs.findLibrary("androidx.ui").get())
                add("implementation", libs.findLibrary("androidx.ui.graphics").get())
                add("implementation", libs.findLibrary("ui.tooling").get())
                add("implementation", libs.findLibrary("androidx.ui.tooling.preview").get())
                add("implementation", libs.findLibrary("androidx.material3").get())
                add("implementation", libs.findLibrary("androidx-lifecycle-runtime-compose").get())

                //Testing
                add("androidTestImplementation", libs.findLibrary("androidx.compose.bom").get())
                add("androidTestImplementation", libs.findLibrary("androidx.ui.test.junit4").get())
                add("androidTestImplementation", libs.findLibrary("androidx.junit").get())
                add("androidTestImplementation", libs.findLibrary("androidx.espresso.core").get())
                add("debugImplementation", libs.findLibrary("androidx.ui.test.manifest").get())
            }

            val extension = extensions.getByType<LibraryExtension>()
            configureAndroidCompose(extension)
        }
    }
}