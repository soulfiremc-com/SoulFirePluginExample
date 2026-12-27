plugins {
    base
    id("sf.java-conventions")
    idea
    id("net.fabricmc.fabric-loom")
}

tasks.named<UpdateDaemonJvm>("updateDaemonJvm") {
    languageVersion = JavaLanguageVersion.of(25)
}

allprojects {
    group = "com.soulfiremc"
    version = "1.0.0-SNAPSHOT"
    description = "An example plugin for SoulFire, a Minecraft bot platform."
    repositories {
        mavenLocal()
        maven("https://repo.viaversion.com") {
            name = "ViaVersion Repository"
            content {
                includeGroup("com.viaversion")
                includeGroup("com.viaversion.mcstructs")
                includeGroup("net.raphimc")
            }
        }
        maven("https://jitpack.io") {
            name = "Jitpack Repository"
            content {
                includeGroupByRegex("com\\.github\\..*")
            }
        }
        maven("https://libraries.minecraft.net") {
            name = "Minecraft Repository"
            content {
                includeGroup("net.minecraft")
                includeGroup("com.mojang")
            }
        }
        maven("https://nexus.lucko.me/repository/hosted/") {
            name = "Lucko Nexus"
            content {
                includeGroup("me.lucko")
                includeModule("net.kyori", "adventure-text-feature-pagination")
            }
        }
        maven("https://maven.parchmentmc.org") {
            name = "ParchmentMC"
            content {
                includeGroup("org.parchmentmc.data")
            }
        }
        maven("https://maven.fabricmc.net") {
            name = "FabricMC"
            content {
                includeGroup("net.fabricmc")
            }
        }
        ivy("https://github.com/3arthqu4ke") {
            patternLayout {
                artifact("/[organisation]/releases/download/[revision]/[artifact]-[revision](-[classifier])(.[ext])")
            }
            metadataSources {
                artifact()
            }
            content {
                includeGroup("headlessmc")
            }
        }
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            name = "Sonatype Snapshot Repository"
            mavenContent { snapshotsOnly() }
        }
        maven("https://maven.lenni0451.net/everything") {
            name = "Lenni0451 Repository"
            content {
                includeGroup("net.raphimc")
            }
        }
        maven("https://repo.opencollab.dev/maven-snapshots") {
            name = "OpenCollab Snapshot Repository"
            content {
                includeGroup("org.cloudburstmc.netty")
            }
        }
        maven("https://repo.codemc.org/repository/maven-public/") {
            name = "CodeMC Repository"
            content {
                includeGroup("com.soulfiremc")
            }
        }
        maven("https://repo.codemc.org/repository/maven-snapshots/") {
            name = "CodeMC Snapshot Repository"
            mavenContent { snapshotsOnly() }
            content {
                includeGroup("com.soulfiremc")
            }
        }
        mavenCentral()
    }
}

loom {
    accessWidenerPath = file("src/main/resources/soulfire-plugin-example.accesswidener")

    // Disable run configurations as this is a plugin, not a standalone mod
    runs {
        removeIf { true }
    }
}

tasks.processResources {
    val metadata = mapOf(
        "version" to project.version,
        "description" to project.description,
        "minecraft" to libs.versions.minecraft.get(),
    )
    inputs.properties(metadata)
    filesMatching("fabric.mod.json") {
        expand(metadata)
    }
}

// libs are declared in gradle/libs.versions.toml
dependencies {
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)

    implementation(libs.soulfire.mod)
    // SoulFire provides these at runtime, but its published POM does not list them
    compileOnly(libs.lambdaevents)

    // For code generation
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    testImplementation(libs.junit)
    testRuntimeOnly(libs.junit.launcher)
    testImplementation(libs.lambdaevents)
    testRuntimeOnly(libs.reflect)
    testImplementation(libs.soulfire.proto) { isTransitive = false }
    testImplementation(libs.protobuf)
}

// Exercise the distributable plugin, including its processed metadata.
tasks.test {
    workingDir(layout.buildDirectory)
    classpath = files(sourceSets.test.get().output, tasks.jar, configurations.testRuntimeClasspath)
}
