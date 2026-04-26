plugins {
    alias(libs.plugins.neoforge.moddev)
}

base {
    group = "io.github.startsmercury"
    archivesName = "simply-no-shading"
    version = "1.0.0+mc1.21.1"
}

neoForge {
    version = libs.versions.neoforge.get()

    runs {
        create("client") {
            client()
        }
    }

    mods {
        register("simply_no_shading") {
            sourceSet(sourceSets.main.get())
        }
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<ProcessResources> {
    val replaceProps = mapOf("version" to version)
    inputs.properties(replaceProps)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(replaceProps)
    }
}
