plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.11" /* [SC] DO NOT EDIT */

stonecutter registerChiseled tasks.register("chiseledBuild", stonecutter.chiseled) {
    group = "project"
    ofTask("build")
}

// Build all versions then deploy each JAR to its configured Prism mods directory.
stonecutter registerChiseled tasks.register("chiseledDeploy", stonecutter.chiseled) {
    group = "griefkit"
    ofTask("deploy")
}

// Every version writes its jar to the root `build/libs`, but the version
// projects' own `clean` only removes `versions/<ver>/build`. Make the root
// `clean` remove the shared output directory as well, so `gradlew clean build`
// really rebuilds the jars from scratch.
tasks.register<Delete>("clean") {
    group = "build"
    description = "Deletes the shared build directory at the repository root."
    delete(layout.buildDirectory)
}
