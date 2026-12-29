plugins {
    `kotlin-dsl`
    `maven-publish`
}
group = "io.github.xiaotong6666.uihelper"
version = providers.gradleProperty("uihelper.glasmio.pluginVersion").getOrElse("0.1.0")
java {
    toolchain {
        // Oasis build hosts provide JDK 21; the plugin still targets the same Gradle API.
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}
dependencies {
    compileOnly("com.android.tools.build:gradle-api:9.5.3")
}
sourceSets.main {
    resources.srcDir("../sfcompose")
    resources.include("shrink.py", "glasmio-0.1.6.txt")
}
gradlePlugin {
    plugins {
        register("glasmioAssets") {
            id = "io.github.xiaotong6666.uihelper.glasmio-assets"
            implementationClass = "io.github.xiaotong6666.uihelper.gradle.GlasmioAssetsPlugin"
        }
    }
}
