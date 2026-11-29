plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.1.0"
    id("org.jetbrains.intellij.platform") version "2.10.4"
}

group = "dev.ocean-lang"
version = "2.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    intellijPlatform {
        intellijIdea("2025.3")
        plugins("com.redhat.devtools.lsp4ij:0.13.0")
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "dev.ocean-lang.theme"
        name = "Ocean"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = "242"
        }
    }
}
