plugins {
    id("maven-publish")
    kotlin("jvm") version "2.5.0"
    id("com.gradleup.shadow") version "9.6.1"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
}

kotlin {
    jvmToolchain(25)
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    runServer {
        minecraftVersion("26.3")
        jvmArgs("-Xms2G", "-Xmx2G", "-Dcom.mojang.eula.agree=true")
    }

    processResources {
        val props = mapOf("version" to version)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = project.name.lowercase()
            from(components["shadow"])
        }
    }
    repositories {
        maven {
            name = "timonso"
            url = uri(
                if (version.toString().endsWith("SNAPSHOT")) "https://repo.timonso.de/snapshots"
                else "https://repo.timonso.de/releases"
            )
            credentials {
                username = providers.gradleProperty("swell.repo.user").orNull ?: System.getenv("SWELL_REPO_USER")
                password = providers.gradleProperty("swell.repo.token").orNull ?: System.getenv("SWELL_REPO_TOKEN")
            }
        }
    }
}
