plugins {
    id("fabric-loom") version "1.14-SNAPSHOT"
    id("dev.kikugie.stonecutter")
}

loom {
    accessWidenerPath = rootProject.file("src/main/resources/griefkit.accesswidener")
}

val mcVersion = stonecutter.current.version

// Stonecutter only shares the root `src` directory with the currently active
// version. Building an inactive version directly therefore compiled nothing
// and produced an empty jar without `fabric.mod.json`, which made remapJar
// fail with "Cannot nest jars into none mod jar".
//
// Point inactive versions at the copy Stonecutter generates for them
// (`build/chiseledSrc`) and make compilation wait for that copy to exist.
// This keeps `gradlew build` building *every* version regardless of which one
// is active, without having to switch back and forth by hand.
if (!stonecutter.current.isActive) {
    val chiseledSrc = layout.buildDirectory.dir("chiseledSrc")
    sourceSets["main"].java.srcDir(chiseledSrc.map { it.dir("main/java") })
    sourceSets["main"].resources.srcDir(chiseledSrc.map { it.dir("main/resources") })
    tasks.named("compileJava") { dependsOn("setupChiseledBuild") }
    tasks.named("processResources") { dependsOn("setupChiseledBuild") }
}

// The HunterBuddy render port is built against the 1.21.11 Blaze3D pipeline.
// On 1.21.1 the sources and assets are left out entirely so the base addon
// still builds and loads.
val modernRender = mcVersion.startsWith("1.21.11")

if (!modernRender) {
    // The render pipeline port (Shader / Skybox / DroneCamera / ChunkRadar and their
    // supporting classes) uses the 1.21.11 Blaze3D API. Keep only the parts that are
    // version-neutral.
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
        // SpawnerDetector / StashFinder ports need Baritone + Xaero/XaeroPlus and
        // the 1.21.11-only HUD glass renderer, so they are modern-only.
        exclude("com/hunterbuddy/modules/SpawnerDetector.java")
        exclude("com/hunterbuddy/modules/StashFinder.java")
        exclude("com/hunterbuddy/modules/regear/**")
        exclude("com/hunterbuddy/modules/stash/**")
        exclude("com/hunterbuddy/pet/**")
        exclude("com/hunterbuddy/hud/SpawnerFarmHud.java")
        exclude("com/hunterbuddy/hud/SpawnerRunHud.java")
        exclude("com/hunterbuddy/hud/SpiralCoverageHud.java")
        exclude("com/hunterbuddy/hud/glass/**")
        // Support modules and compat shims that only exist for the SpawnerFarm port.
        exclude("com/hunterbuddy/hud/toast/**")
        exclude("com/hunterbuddy/modules/HMine.java")
        exclude("com/hunterbuddy/modules/AutoEatSync.java")
        exclude("com/hunterbuddy/modules/ElytraBounce.java")
        exclude("com/hunterbuddy/modules/mine/**")
        // Reads Xaero/XaeroPlus classes directly; only built for 1.21.11.
        exclude("com/griefkit/modules/PortalSkipFinder.java")
        // Latest Tim ports (Raidar/Builder, Ringmaster, Detonova/Bomber,
        // Dungeon Assistant, Groundwork/Scaffold, Manuscript/SignBook,
        // Loot Lens + its support classes) use 1.21.11-only APIs.
        exclude("com/griefkit/modules/Raidar.java")
        exclude("com/griefkit/modules/Ringmaster.java")
        exclude("com/griefkit/modules/Detonova.java")
        exclude("com/griefkit/modules/DungeonAssistant.java")
        exclude("com/griefkit/modules/Groundwork.java")
        exclude("com/griefkit/modules/GroundworkScaffoldCompat.java")
        exclude("com/griefkit/modules/Manuscript.java")
        exclude("com/griefkit/modules/ManuscriptScreenCompat.java")
        exclude("com/griefkit/modules/LootLens.java")
        exclude("com/griefkit/utils/placement/**")
        exclude("com/griefkit/render/**")
        exclude("com/griefkit/hud/**")
        exclude("com/griefkit/mixin/timport/**")
        exclude("com/griefkit/utils/GlowingRegistry.java")
        exclude("com/griefkit/utils/MinecraftCompat.java")
        exclude("com/griefkit/utils/MinecraftCompatCamera.java")
        exclude("com/griefkit/utils/XaeroMinimapWaypoints.java")
        exclude("com/griefkit/utils/DetonovaInventorySlots.java")
        exclude("com/griefkit/utils/DetonovaSupplyAlerts.java")
        exclude("com/griefkit/utils/Hotbar.java")
        // The full 1:1 trident port uses 1.21.11-only APIs and mixins.
        exclude("com/griefkit/modules/trident/**")
        exclude("com/griefkit/mixin/trident/**")
        // JJ's Tools ports (Portal Print Detector, Portal Scraps, Rare Item Highlighter)
        // target 1.21.11 APIs and its GUI slot-highlight mixin.
        exclude("com/griefkit/modules/PortalPrintDetector.java")
        exclude("com/griefkit/modules/PortalScraps.java")
        exclude("com/griefkit/modules/RareItemHighlighter.java")
        exclude("com/griefkit/mixin/jjs/**")
        exclude("com/griefkit/utils/AlertPing.java")
        exclude("com/griefkit/utils/SeenStore.java")
        exclude("com/griefkit/utils/SpawnArea.java")
        exclude("com/griefkit/utils/VisitedChunks.java")
    }
}

if (modernRender) {
    // On 1.21.11 the complete trident port replaces the older simplified one.
    sourceSets["main"].java.exclude("com/griefkit/modules/Trident.java")
    // FlightTrail's wingtip capture is version-specific: 1.21.11 uses the deferred
    // ModelCommandRenderer mixin (hunterbuddy_port.mixins.json), so the 1.21.1
    // ElytraFeatureRenderer capture mixin is left out here.
    sourceSets["main"].java.exclude("com/griefkit/mixin/legacy/**")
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
    // GIF decoder used by the kawaii-addon GIF HUD port, plus its runtime dependencies.
    implementation("com.ibasco.gifreader:gif-reader:1.1.0")
    include("com.ibasco.gifreader:gif-reader:1.1.0")
    implementation("org.apache.commons:commons-compress:1.20")
    include("org.apache.commons:commons-compress:1.20")
    implementation("org.apiguardian:apiguardian-api:1.1.1")
    include("org.apiguardian:apiguardian-api:1.1.1")
    if (mcVersion.startsWith("1.21.11")) {
        // Baritone API for the SpawnerFarm port (AreaLoader pathing + SpawnerDetector
        // shaft/exit states). Runtime requires a Baritone build (Meteor's fork).
        modCompileOnly("meteordevelopment:baritone:1.21.11-SNAPSHOT")
        // Xaero's own mods are remapped by Loom so their Minecraft-typed
        // methods (MapBlock#getState, ...) are usable from Yarn-named source.
        modCompileOnly(files(
            rootProject.file("libs/xaerominimap-fabric-1.21.11-26.1.4.jar"),
            rootProject.file("libs/xaeroworldmap-fabric-1.21.11-1.41.2.jar")
        ))
        // XaeroPlus was built with a newer Loom, so it stays a raw compile
        // dependency; only its own (non-Minecraft-typed) API is used.
        compileOnly(files(
            rootProject.file("libs/LambdaEvents-2.4.2.jar"),
            rootProject.file("libs/XaeroPlus-2.33.1+fabric-1.21.11-WM1.41.2-MM26.1.4.jar")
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
            exclude("trident.mixins.json")
            exclude("rara_modern.mixins.json")
            exclude("jjs.mixins.json")
            exclude("assets/minecraft/shaders/core/rendertype_outline.fsh")
        } else {
            exclude("flighttrail_legacy.mixins.json")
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
                    modJson.writeText(
                        text
                            .replace(",\n    \"hunterbuddy_port.mixins.json\"", "")
                            .replace(",\n    \"trident.mixins.json\"", "")
                            .replace(",\n    \"rara_modern.mixins.json\"", "")
                            .replace(",\n    \"jjs.mixins.json\"", "")
                    )
                }
            }
        } else {
            doLast {
                val modJson = layout.buildDirectory.file("resources/main/fabric.mod.json").get().asFile
                if (modJson.exists()) {
                    val text = modJson.readText()
                    modJson.writeText(
                        text.replace(",\n    \"flighttrail_legacy.mixins.json\"", "")
                    )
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
