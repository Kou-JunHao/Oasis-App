/*
 * Copyright (C) 2026 XiaoTong6666
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.gradle.api.publish.maven.MavenPublication

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    `maven-publish`
}

group = providers.gradleProperty("GROUP").getOrElse("io.github.xiaotong6666")
val gitCommitCount = providers.exec {
    workingDir = projectDir
    commandLine("git", "rev-list", "--count", "HEAD")
}.standardOutput.asText.map { it.trim() }
// Explicit versions allow unpublished local smoke builds without overwriting a released artifact.
version = providers.gradleProperty("uihelper.version").orElse(gitCommitCount).get()

android {
    namespace = "io.github.xiaotong6666.uihelper"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        minSdk = 29
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            freeCompilerArgs.addAll(
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
                "-opt-in=io.github.composefluent.ExperimentalFluentApi",
            )
        }
    }
    buildFeatures {
        compose = true
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "uihelper"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("uihelper")
                description.set("Adaptive Compose UI for Android with Material, MIUIX, Glasmio, and Fluent skins.")
                url.set("https://github.com/XiaoTong6666/uihelper")
                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
            }
        }
    }
}

// Publish symbol candidates as assets so binary consumers need no library checkout.
@CacheableTask
abstract class GenerateSymbolCandidates : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        val literal = Regex("\"([a-zA-Z0-9.-]+)\"")
        val names = sources.files.flatMap { file ->
            literal.findAll(file.readText()).map { it.groupValues[1] }.toList()
        }.toSortedSet()
        val declaration = output.file("glasmio/sfcompose-candidates/io.github.xiaotong6666.uihelper.txt").get().asFile
        declaration.parentFile.mkdirs()
        declaration.writeText(names.joinToString("\n", postfix = "\n"))
    }
}

androidComponents {
    onVariants { variant ->
        val generate = tasks.register<GenerateSymbolCandidates>(
            "generate${variant.name.replaceFirstChar(Char::uppercaseChar)}SymbolCandidates",
        ) {
            sources.from(fileTree("src/main") { include("**/*.kt", "**/*.java") })
            output.set(layout.buildDirectory.dir("generated/sfcompose/${variant.name}"))
        }
        variant.sources.assets?.addGeneratedSourceDirectory(generate, GenerateSymbolCandidates::output)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    // Types in public composable signatures must be exposed to independent AAR consumers.
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigationevent.compose)
    implementation(libs.commonmark)
    implementation(libs.appiconloader)
    api(libs.glasmio.core)
    implementation(libs.glasmio.ui)
    implementation(libs.glasmio.scaffold)
    implementation(libs.glasmio.preference)
    implementation(libs.compose.fluent)
    implementation(libs.compose.fluent.icons.extended)
    api(libs.miuix.ui)
    implementation(libs.miuix.symbols)
    implementation(libs.miuix.glass)
    implementation(libs.miuix.material)
    // LayerBackdrop is exposed by the public blur helpers.
    api(libs.miuix.blur)
    implementation(libs.miuix.preference)
    // NavKey/NavBackStack and the public inline Saver contract cross the AAR API boundary.
    api(libs.miuix.nav)
    // Root builds use their own version catalog, not this
    // standalone project's libs. Keep this public inline dependency explicit.
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation("junit:junit:4.13.2")
}
