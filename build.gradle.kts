object Constants {
    const val MOD_NAME: String = "Simply No Shading"
    const val MOD_VERSION: String = "7.6.4"
}

plugins {
    alias(libs.plugins.neoforge.moddev)
}

base {
    group = "io.github.startsmercury"
    archivesName = "simply-no-shading"
    version = createVersionString()
}

// Map the Fabric-style split source directories to the default source set
sourceSets {
    main {
        java { srcDir("src/client/java") }
        resources { srcDir("src/client/resources") }
    }
}

neoForge {
    version = libs.versions.neoforge.get()

    accessTransformers {
        publish(file("src/client/resources/META-INF/accesstransformer.cfg"))
    }

    parchment {
        // Optional: use Parchment mappings for better parameter names.
        // Remove this block if you don't need Parchment.
        // mappingsVersion = "2024.07.28"
        // minecraftVersion = "1.21"
    }

    runs {
        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            systemProperty("forge.logging.console.level", "debug")
        }

        create("client") {
            client()
        }
    }

    mods {
        register("simply-no-shading") {
            sourceSet(sourceSets.main.get())
        }
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get()))
    }

    withSourcesJar()
}

repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth Maven"
                url = uri("https://api.modrinth.com/maven")
            }
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
}

dependencies {
    // Sodium (CaffeineMC NeoForge build) — optional, for compile-time compat mixin stubs.
    // Comment this out if you don't have a NeoForge Sodium build available.
    // compileOnly(libs.sodium) { isTransitive = false }
}

tasks {
    withType<ProcessResources> {
        val data = mapOf(
            "javaVersion" to libs.versions.java.get(),
            "minecraftVersion" to libs.versions.minecraft.get(),
            "neoForgeVersion" to libs.versions.neoforge.get(),
            "version" to version,
        )

        inputs.properties(data)

        filesMatching("META-INF/neoforge.mods.toml") {
            expand(data)
        }
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    jar {
        manifest {
            attributes(mapOf(
                "Implementation-Title" to Constants.MOD_NAME,
                "Implementation-Version" to Constants.MOD_VERSION,
                "Implementation-Vendor" to "StartsMercury",
            ))
        }
    }
}

fun createVersionString(): String {
    val builder = StringBuilder()

    val isReleaseBuild = project.hasProperty("build.release")
    val buildId = System.getenv("GITHUB_RUN_NUMBER")

    if (isReleaseBuild) {
        builder.append(Constants.MOD_VERSION)
    } else {
        builder.append(Constants.MOD_VERSION.substringBefore('-'))
        builder.append("-snapshot")
    }

    builder.append("+mc").append(libs.versions.minecraft.get())

    if (!isReleaseBuild) {
        if (buildId != null) {
            builder.append("-build.${buildId}")
        } else {
            builder.append("-local")
        }
    }

    return builder.toString()
}
