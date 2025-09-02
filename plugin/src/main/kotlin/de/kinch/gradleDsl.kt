package de.kinch

import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.plugins.PluginManager

operator fun DependencyHandler.invoke(block: DependencyHandler.() -> Unit) {
    block()
}
fun DependencyHandler.testImplementation(vararg dependencies: Any) {
    dependencies.forEach { dependencyNotation -> add("testImplementation", dependencyNotation) }
}

fun DependencyHandler.testFixturesImplementation(vararg dependencies: Any) {
    dependencies.forEach { dependencyNotation -> add("testFixturesImplementation", dependencyNotation) }
}

fun DependencyHandler.testFixturesApi(vararg dependencies: Any) {
    dependencies.forEach { dependencyNotation -> add("testFixturesApi", dependencyNotation) }
}

fun DependencyHandler.implementation(vararg dependencies: Any) {
    dependencies.forEach { dependencyNotation -> add("implementation", dependencyNotation) }
}

fun DependencyHandler.api(vararg dependencies: Any) {
    dependencies.forEach { dependencyNotation -> add("api", dependencyNotation) }
}

fun PluginManager.applyAll(ids: List<String>) {
    ids.forEach { id -> apply(id) }
}
