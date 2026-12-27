import net.ltgt.gradle.errorprone.errorprone

plugins {
    `java-library`
    `maven-publish`
    id("sf.license-conventions")
    id("net.ltgt.errorprone")
    id("com.github.spotbugs")
    id("org.openrewrite.rewrite")
}

rewrite {
    activeRecipe("org.openrewrite.staticanalysis.CommonStaticAnalysis")
    activeRecipe("org.openrewrite.staticanalysis.CodeCleanup")
    activeRecipe("org.openrewrite.staticanalysis.JavaApiBestPractices")
    activeRecipe("org.openrewrite.java.testing.junit5.JUnit5BestPractices")
    activeRecipe("org.openrewrite.java.testing.cleanup.BestPractices")
    activeRecipe("org.openrewrite.java.migrate.UpgradeToJava25")
    isExportDatatables = true
}

spotbugs {
    excludeFilter = file("config/spotbugs-exclude.xml")
}

dependencies {
    errorprone("com.google.errorprone:error_prone_core:2.54.0")
    spotbugs("com.github.spotbugs:spotbugs:4.10.5")

    rewrite("org.openrewrite.recipe:rewrite-static-analysis:2.41.1")
    rewrite("org.openrewrite.recipe:rewrite-migrate-java:3.42.1")
    rewrite("org.openrewrite.recipe:rewrite-rewrite:0.30.0")
}

tasks {
    compileJava {
        options.errorprone {
            disableWarningsInGeneratedCode = true
        }
        options.encoding = Charsets.UTF_8.name()
        options.compilerArgs.addAll(
            listOf(
                "-parameters",
                "-nowarn",
                "-Xlint:-unchecked",
                "-Xlint:-deprecation",
                "-Xlint:-processing"
            )
        )
        options.isFork = true
    }
    test {
        reports.junitXml.required = true
        reports.html.required = true
        useJUnitPlatform()
        maxParallelForks = Runtime.getRuntime().availableProcessors().div(2).coerceAtLeast(1)
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:unchecked"))
}
