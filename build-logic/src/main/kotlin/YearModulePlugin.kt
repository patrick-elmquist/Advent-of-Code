import org.gradle.api.Plugin
import org.gradle.api.Project

class YearModulePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("advent.kotlin-module")
        target.dependencies.add(
            "implementation",
            target.dependencies.project(mapOf("path" to ":common"))
        )
    }
}
