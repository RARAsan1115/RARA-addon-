plugins {
    id("fabric-loom") version "1.14-SNAPSHOT"
    id("dev.kikugie.stonecutter")
}

loom {
    accessWidenerPath = rootProject.file("src/main/resources/griefkit.accesswidener")
}

val mcVersion = stonecutter.current.version
// The HunterBuddy render port is built against the 1.21.11 Blaze3D pipeline.
// On 1.21.1 the sources and assets are left out entirely so the base addon
// still builds and loads.
val modernRender = mcVersion.startsWith("1.21.11")

if (!modernRender) {
    // The render pipeline port (Shader / Skybox / DroneCamera / ChunkRadar and their
    // supporting classes) uses the 1.21.11 Blaze3D API. Keep only the parts that are
    // version-neutral: the spawner detector and its HUD.
    sourceSets["main"].java.apply {
        exclude("com/hunterbuddy/modules/Shader.java")
        exclude("com/hunterbuddy/modules/Skybox.java")
        exclude("com/hunterbuddy/modules/ChunkRadar.java")
        exclude("com/hunterbuddy/modules/DroneCamera.java")
        exclude("com/hunterbuddy/modules/DroneStageSource.java")
        exclude("com/hunterbuddy/modules/mixin/**")
        exclude("com/hunterbuddy/render/**")
        exclude("com/hunterbuddy/hud/ChunkRadarHud.java")
        exclude("com/hunterbuddy/hud/HudEditing.java")
        exclude("com/hunterbuddy/util/**")
    }
}

base {
    archivesName = properties["archives_base_name"] as String
    version = "${properties["mod_version"] as String}+$mcVersion"
    group = properties["maven_group"] as String
    // All version jars land in a single dir at the repo root.
    libsDirectory = rootProject.rootDir.resolve("build/libs").let { project.layout.projectDirectory.dir(it.absolutePath).asFile }.let { project.objects.directoryProperty().fileValue(it) }
}

repositories {
    maven {
        name = "meteor-maven"
        url = uri("https://maven.meteordev.org/releases")
    }
    maven {
        name = "meteor-maven-snapshots"
        url = uri("https://maven.meteordev.org/snapshots")
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings("net.fabricmc:yarn:${properties["yarn_mappings"] as String}:v2")
    modImplementation("net.fabricmc:fabric-loader:${properties["loader_version"] as String}")
    modImplementation("meteordevelopment:meteor-client:${properties["meteor_version"] as String}")
    implementation("net.java.dev.jna:jna:5.15.0")
    implementation("net.java.dev.jna:jna-platform:5.15.0")
    include("net.java.dev.jna:jna:5.15.0")
    include("net.java.dev.jna:jna-platform:5.15.0")
    if (mcVersion.startsWith("1.21.11")) {
        compileOnly(files(
            rootProject.file("libs/LambdaEvents-2.4.2.jar"),
            rootProject.file("libs/XaeroPlus-2.33.1+fabric-1.21.11-WM1.41.2-MM26.1.4.jar"),
            rootProject.file("libs/xaerominimap-fabric-1.21.11-26.1.4.jar"),
            rootProject.file("libs/xaeroworldmap-fabric-1.21.11-1.41.2.jar")
        ))
    }
}

tasks {
    processResources {
        val propertyMap = mapOf(
            "version" to project.version,
            "mc_version" to mcVersion,
        )

        if (!modernRender) {
            exclude("assets/hunterbuddy/shaders/**")
            exclude("assets/hunterbuddy/textures/radar/**")
            exclude("hunterbuddy_port.mixins.json")
            exclude("assets/minecraft/shaders/core/rendertype_outline.fsh")
        }

        inputs.properties(propertyMap)
        filteringCharset = "UTF-8"

        filesMatching("fabric.mod.json") {
            expand(propertyMap)
        }

        if (!modernRender) {
            doLast {
                val modJson = layout.buildDirectory.file("resources/main/fabric.mod.json").get().asFile
                if (modJson.exists()) {
                    val text = modJson.readText()
                    modJson.writeText(text.replace(",\n    \"hunterbuddy_port.mixins.json\"", ""))
                }
            }
        }
    }

    jar {
        inputs.property("archivesName", project.base.archivesName.get())

        from("LICENSE") {
            rename { "${it}_${inputs.properties["archivesName"]}" }
        }

        // Sanitize manifest — no environment leaks.
        manifest {
            attributes(
                "Built-By" to "GriefKit",
                "Build-Jdk" to "21",
                "Specification-Title" to "GriefKit",
                "Specification-Version" to project.version.toString(),
                "Implementation-Title" to "GriefKit",
                "Implementation-Version" to project.version.toString()
            )
        }
    }

    java {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release = 21
        options.compilerArgs.add("-Xlint:deprecation")
        options.compilerArgs.add("-Xlint:unchecked")
    }

}

// Deploy: copy the remapped JAR to the Prism Launcher mods directory for this version.
// Deploy path is configured per-version in versions/<ver>/gradle.properties via deploy_path.
val deployPath = (properties["deploy_path"] as String?)?.trim()
if (!deployPath.isNullOrBlank()) {
    tasks.register<Copy>("deploy") {
        group = "griefkit"
        description = "Install the remapped JAR into the configured Prism Launcher mods directory."
        dependsOn(tasks.named("remapJar"))
        from(tasks.named("remapJar").map { (it as AbstractArchiveTask).archiveFile })
        into(deployPath)
        doLast {
            println("Deployed ${project.base.archivesName.get()}-${project.version} → $deployPath")
        }
    }
}
