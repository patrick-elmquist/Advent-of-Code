import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

class KotlinCompilerOptionsPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("org.jetbrains.kotlin.jvm")
        target.repositories.mavenCentral()
        target.extensions.configure(KotlinJvmProjectExtension::class.java) {
            jvmToolchain(21)
        }

        target.tasks.withType(KotlinJvmCompile::class.java).configureEach {
            compilerOptions {
                freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
                freeCompilerArgs.add("-opt-in=kotlin.time.ExperimentalTime")
                freeCompilerArgs.add("-opt-in=kotlin.ExperimentalStdlibApi")
                freeCompilerArgs.add("-Xname-based-destructuring=only-syntax")
            }
        }

        target.tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
            workingDir = target.projectDir.parentFile
        }
    }
}
