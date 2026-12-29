// SPDX-License-Identifier: Apache-2.0
package io.github.xiaotong6666.uihelper.gradle

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.gradle.process.ExecOperations
import java.io.File
import javax.inject.Inject

@CacheableTask
abstract class ShrinkGlasmioAssets : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val inputDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Input
    abstract val packager: Property<String>

    @get:Input
    abstract val manifest: Property<String>

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceFiles: ConfigurableFileCollection

    @get:Input
    abstract val keep: ListProperty<String>

    @get:Input
    abstract val python: Property<String>

    @get:Inject
    abstract val execOperations: ExecOperations

    @TaskAction
    fun shrink() {
        val sources = temporaryDir.resolve("sources.txt")
        val files = sourceFiles.asFileTree.matching { include("**/*.kt", "**/*.java", "**/*.xml") }
        sources.writeText(files.files.sortedBy { it.absolutePath }.joinToString("\n") { it.absolutePath })
        val script = temporaryDir.resolve("shrink.py").apply { writeText(packager.get()) }
        val names = temporaryDir.resolve("glasmio-0.1.6.txt").apply { writeText(manifest.get()) }
        execOperations.exec {
            commandLine(
                listOf(
                    python.get(), script.absolutePath,
                    "--input", inputDirectory.get().asFile.absolutePath,
                    "--output", outputDirectory.get().asFile.absolutePath,
                    "--manifest", names.absolutePath,
                    "--sources-list", sources.absolutePath,
                ) + keep.get().flatMap { listOf("--keep", it) },
            )
        }
    }
}

/** Apply to the consuming Android application, where the complete asset set is known. */
class GlasmioAssetsPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        pluginManager.withPlugin("com.android.application") {
            configureAssets()
        }
    }

    private fun Project.configureAssets() {
        if (!providers.gradleProperty("uihelper.glasmio.shrink").map(String::toBooleanStrict).getOrElse(true)) return
        val shrinkDebug = providers.gradleProperty("uihelper.glasmio.shrinkDebug")
            .map(String::toBooleanStrict)
            .getOrElse(false)
        val buildTypes = if (shrinkDebug) setOf("release", "debug") else setOf("release")
        val keepSymbols = providers.gradleProperty("uihelper.glasmio.keep")
            .map { value -> value.split(',').map(String::trim).filter(String::isNotEmpty) }
            .orElse(emptyList())
        val pythonCommand = providers.gradleProperty("uihelper.glasmio.python").orElse("python3")
        val additionalSources = providers.gradleProperty("uihelper.glasmio.sourceRoots").orNull
            ?.split(File.pathSeparator)?.filter(String::isNotBlank)?.map(rootProject::file)
            ?: emptyList()
        require(additionalSources.all { it.isDirectory }) {
            "Every explicitly configured uihelper.glasmio.sourceRoots entry must exist."
        }
        val sources = rootProject.allprojects.map { project ->
            project.fileTree("src") {
                include("**/*.kt", "**/*.java", "**/*.xml")
                exclude("test/**", "androidTest/**", "testFixtures/**")
            }
        } + additionalSources.map { root ->
            fileTree(root) { include("**/*.kt", "**/*.java", "**/*.xml") }
        }
        fun resource(name: String): String = checkNotNull(GlasmioAssetsPlugin::class.java.classLoader.getResourceAsStream(name)) { "Missing $name" }
            .bufferedReader().use { it.readText() }
        val script = resource("shrink.py")
        val names = resource("glasmio-0.1.6.txt")
        val components = extensions.getByType<ApplicationAndroidComponentsExtension>()
        components.onVariants { variant ->
            if (variant.buildType !in buildTypes) return@onVariants
            val task = tasks.register<ShrinkGlasmioAssets>("shrink${variant.name.replaceFirstChar(Char::uppercaseChar)}GlasmioAssets") {
                packager.set(script)
                manifest.set(names)
                sourceFiles.from(sources)
                // Read the application's actual variant source sets, including relocated roots.
                // Static directories avoid pulling generated-resource tasks into the asset transform.
                variant.sources.java?.static?.let { sourceFiles.from(it) }
                variant.sources.kotlin?.static?.let { sourceFiles.from(it) }
                variant.sources.res?.static?.let { roots -> sourceFiles.from(roots.map { it.flatten() }) }
                keep.set(keepSymbols)
                python.set(pythonCommand)
            }
            variant.artifacts.use(task)
                .wiredWithDirectories(ShrinkGlasmioAssets::inputDirectory, ShrinkGlasmioAssets::outputDirectory)
                .toTransform(SingleArtifact.ASSETS)
        }
    }
}
