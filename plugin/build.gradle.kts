plugins {
    `java-gradle-plugin`
    alias(libs.plugins.kotlin.jvm)
    `maven-publish`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.2.0")
    implementation("io.kotest:io.kotest.gradle.plugin:6.0.1")
}

group = "de.kinch"
version = System.getenv("PLUGIN_VERSION") ?: providers.gradleProperty("version").orNull ?: "0.1.0-SNAPSHOT"

testing {
    suites {
        val test by getting(JvmTestSuite::class) {
            useKotlinTest("2.2.0")
        }

        val functionalTest by registering(JvmTestSuite::class) {
            useKotlinTest("2.2.0")

            dependencies {
                implementation(project())
            }

            targets {
                all {
                    testTask.configure { shouldRunAfter(test) }
                }
            }
        }
    }
}

java {
    toolchain {
    }
}

kotlin {

    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8)
    }
}

gradlePlugin {
    val greeting by plugins.creating {
        id = "de.kinch.kotlin-bootstrap-plugin"
        implementationClass = "de.kinch.KotlinBootstrapPluginPlugin"
    }
}

gradlePlugin.testSourceSets.add(sourceSets["functionalTest"])

publishing { }

tasks.named<Task>("check") {
    dependsOn(testing.suites.named("functionalTest"))
}
