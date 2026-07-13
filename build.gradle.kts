import org.gradle.api.artifacts.ProjectDependency

buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
        classpath(libs.symbol.processing.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dependency.check)
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
}

dependencyCheck {
    failBuildOnCVSS = 7.0F
    formats = listOf("HTML", "JSON")
    analyzers.assemblyEnabled = false
    suppressionFile = "$rootDir/config/dependency-check/suppressions.xml"
    val nvdApiKey =
        providers
            .environmentVariable("NVD_API_KEY")
            .orElse(providers.systemProperty("NVD_API_KEY"))
    nvdApiKey.orNull?.let { apiKey ->
        nvd.apiKey = apiKey
    }
    nvd.validForHours = 24
}

ktlint {
    ignoreFailures.set(false)
    outputToConsole.set(true)
    filter {
        exclude { entry -> entry.file.path.contains("/generated/") }
    }
}

dependencyAnalysis {
    issues {
        all {
            onUnusedDependencies {
                severity("fail")
            }
            onUnusedAnnotationProcessors {
                severity("fail")
            }
            onRuntimeOnly {
                severity("fail")
            }
            onCompileOnly {
                severity("fail")
            }
            onDuplicateClassWarnings {
                severity("fail")
            }
            onUsedTransitiveDependencies {
                severity("warn")
            }
            onIncorrectConfiguration {
                severity("warn")
            }
        }
    }
}

tasks.register("validateModuleBoundaries") {
    group = "verification"
    description = "Validates clean architecture module dependencies."

    doLast {
        val forbiddenDependencies =
            mapOf(
                ":domain" to setOf(":data", ":presentation", ":app"),
                ":data" to setOf(":presentation", ":app"),
                ":presentation" to setOf(":data", ":app"),
            )

        forbiddenDependencies.forEach { (modulePath, forbiddenPaths) ->
            val moduleProject = project(modulePath)
            val projectDependencies =
                moduleProject.configurations
                    .flatMap { configuration -> configuration.dependencies }
                    .filterIsInstance<ProjectDependency>()
                    .map { dependency -> dependency.path }
                    .toSet()

            val violations = projectDependencies.intersect(forbiddenPaths)
            check(violations.isEmpty()) {
                "$modulePath has forbidden dependencies: ${violations.joinToString()}"
            }
        }
    }
}

tasks.register("staticAnalysis") {
    group = "verification"
    description = "Runs Kotlin style, code smell, and Android lint checks."
    dependsOn(
        "ktlintCheck",
        ":app:detekt",
        ":data:detekt",
        ":domain:detekt",
        ":presentation:detekt",
        ":app:lintDebug",
        ":data:lintDebug",
        ":presentation:lintDebug",
    )
}

tasks.register("dependencyHealth") {
    group = "verification"
    description = "Runs dependency declaration and vulnerability checks."
    dependsOn(
        "buildHealth",
        "dependencyCheckAggregate",
    )
}

tasks.register("installQualityHooks") {
    group = "verification"
    description = "Installs local check-only Git hooks for Kotlin style."
    dependsOn("addKtlintCheckGitPreCommitHook")
}

tasks.register("validateNewCodeHasTests") {
    group = "verification"
    description =
        "Requires unit tests for new UseCase, Policy, and ViewModel files vs origin/develop."

    doLast {
        fun gitLines(vararg args: String): List<String> {
            val output =
                providers
                    .exec {
                        commandLine(args.toList())
                        isIgnoreExitValue = true
                    }.standardOutput
                    .asText
                    .get()
            return output
                .lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toList()
        }

        val mergeBase =
            gitLines("git", "merge-base", "HEAD", "origin/develop").firstOrNull()
        if (mergeBase.isNullOrBlank()) {
            logger.warn(
                "validateNewCodeHasTests: skipped — could not resolve merge-base with origin/develop",
            )
            return@doLast
        }

        val changedFiles =
            gitLines("git", "diff", "--name-only", "--diff-filter=AR", mergeBase, "HEAD")
        if (changedFiles.isEmpty()) {
            return@doLast
        }

        val sourcePatterns =
            listOf(
                Regex("""^domain/src/main/kotlin/.+/usecase/.+UseCase\.kt$"""),
                Regex("""^domain/src/main/kotlin/.+/policy/.+Policy\.kt$"""),
                Regex("""^presentation/src/main/kotlin/.+ViewModel\.kt$"""),
            )

        val untested = mutableListOf<String>()
        changedFiles.forEach { path ->
            if (sourcePatterns.none { it.matches(path) }) {
                return@forEach
            }
            val simpleName = path.substringAfterLast('/').removeSuffix(".kt")
            val testFileName = "${simpleName}Test.kt"
            val modulePrefix = path.substringBefore("/src/main/")
            val testRoot = "$modulePrefix/src/test/kotlin"
            val hasTest =
                changedFiles.any { candidate ->
                    candidate.startsWith(testRoot) && candidate.endsWith(testFileName)
                } ||
                    file(testRoot).walkTopDown().any { it.name == testFileName }
            if (!hasTest) {
                untested += path
            }
        }

        check(untested.isEmpty()) {
            buildString {
                appendLine("New logic files require matching *Test.kt under the same module:")
                untested.forEach { appendLine("  - $it") }
            }
        }
    }
}

tasks.register("architectureGate") {
    group = "verification"
    description = "Runs local architecture, static analysis, and test gate (no NVD network)."
    dependsOn(
        "validateModuleBoundaries",
        "staticAnalysis",
        "validateNewCodeHasTests",
        ":domain:test",
        ":data:testDebugUnitTest",
        ":presentation:testDebugUnitTest",
        ":app:assembleDebug",
    )
}

tasks.register("ciGate") {
    group = "verification"
    description = "Runs architectureGate plus buildHealth (no NVD network). CI on develop/PR."
    dependsOn(
        "architectureGate",
        "buildHealth",
    )
}

tasks.register("vulnerabilityGate") {
    group = "verification"
    description = "Runs OWASP dependency-check NVD scan. Release tag CI only."
    dependsOn(
        "dependencyCheckAggregate",
    )
}
