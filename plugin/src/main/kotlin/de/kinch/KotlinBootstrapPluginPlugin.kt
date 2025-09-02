package de.kinch

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

class KotlinBootstrapPluginPlugin : Plugin<Project> {

    object Config {
        val CommonPlugins = listOf(
            "org.jetbrains.kotlin.jvm",
            "io.kotest",
            "java"
        )
        val LibraryPlugins = listOf("java-library", "java-test-fixtures")
        val ApplicationPlugins = listOf("application")
    }

    override fun apply(project: Project) {
        val rootProject = project.rootProject
        readLocalProperties(rootProject)
        val jvmVersion = rootProject.properties["jvmVersion"]?.toString()?.toIntOrNull() ?: 24
        Configurator(
            rootProject,
            JavaLanguageVersion.of(jvmVersion)
        ).configure()
    }

    inner class Configurator(
        private val rootProject: Project,
        private val jvmVersion: JavaLanguageVersion
    ) {
        fun configure() {
            configureRootProject()
            rootProject.subprojects { p -> configureProject(p) }
        }

        private fun configureRootProject() {
            rootProject.pluginManager.apply("java")
            rootProject.pluginManager.apply("org.jetbrains.kotlin.jvm")
            rootProject.setJvmVersion(jvmVersion)
        }

        fun Project.setJvmVersion(jvmVersion: JavaLanguageVersion) {
            extensions.getByType(JavaPluginExtension::class.java).toolchain.languageVersion.set(jvmVersion)
            extensions.getByType(KotlinJvmProjectExtension::class.java).apply {
                jvmToolchain(jvmVersion.asInt())
                compilerOptions {
                    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(jvmVersion.toString()))
                }
            }

        }

        private fun configureProject(project: Project) {
            when (project.projectDir.name) {
                "libraries", "modules" -> project.subprojects { sub -> configureLibraryProjects(sub) }
                "applications" -> project.subprojects { sub -> configureApplicationProjects(sub) }
                else -> {}
            }
        }

        private fun configureCommonProjects(project: Project) {
            project.pluginManager.applyAll(Config.CommonPlugins)
            project.dependencies {
                testImplementation(
                    "io.kotest:kotest-runner-junit5:6.0.1"
                )
            }
            project.tasks.withType(Test::class.java) {
                it.useJUnitPlatform()
            }
            project.setJvmVersion(jvmVersion)
        }

        private fun configureLibraryProjects(project: Project) {
            configureCommonProjects(project)
            project.pluginManager.applyAll(Config.LibraryPlugins)
            project.dependencies {
                testFixturesImplementation(
                    "io.kotest:kotest-framework-engine:6.0.1",
                    "io.kotest:kotest-framework-engine-jvm:6.0.1"
                )
            }
        }
    }

    private fun configureApplicationProjects(project: Project) {
        project.subprojects { sub ->
            with(sub.pluginManager) {
                apply("io.kotest")
                apply("application")
            }
            sub.tasks.withType(Test::class.java) {
                it.useJUnitPlatform()
            }
        }
    }
}


private fun readLocalProperties(project: Project) {
    val root = project.rootProject
    val localPropsFile = root.file("local.properties")
    if (!localPropsFile.exists() || !localPropsFile.isFile) return

    val props = java.util.Properties()
    localPropsFile.inputStream().use { props.load(it) }

    val extras = project.extensions.extraProperties
    props.forEach { (k, v) ->
        val key = k.toString()
        val value = v?.toString()
        if (value != null) {
            if (!project.hasProperty(key)) {
                extras.set(key, value)
            }
        }
    }
}
