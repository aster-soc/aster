rootProject.name = "aster"
gradle.extra.set("rootVersion", "2026.12.1.0-SNAPSHOT")
gradle.extra.set("repository", "https://github.com/aster-soc/aster")
gradle.extra.set("issueTracker", "https://github.com/aster-soc/aster/issues")

pluginManagement {
	plugins {
		application
		`maven-publish`

		kotlin("jvm") version "2.3.21"
		kotlin("multiplatform") version "2.3.21"
		kotlin("plugin.serialization") version "2.3.21"

		id("io.ktor.plugin") version "3.5.0"
		id("com.gradleup.shadow") version "9.3.0"
		id("org.jetbrains.dokka") version "2.1.0"
		id("org.jetbrains.dokka-javadoc") version "2.1.0"
	}
}

include("frontend")

include("common")
include("common-generators")

include("mfmkt")
