import org.jetbrains.gradle.ext.settings
import org.jetbrains.gradle.ext.taskTriggers
import net.researchgate.release.ReleaseExtension

plugins {
    `java-library`
    alias(libs.plugins.idea.ext)
    `maven-publish`
    signing
    alias(libs.plugins.lombok) apply false
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.jreleaser) apply false
    alias(libs.plugins.release)
}

group = "dev.mrdoc.minecraft"
version = project.property("version").toString()

val projectArtifactName = rootProject.name.lowercase()
val isRelease = !version.toString().endsWith("-SNAPSHOT")
val projectVersion = version.toString()
val projectGroup = group.toString()

configure<ReleaseExtension> {
    versionPropertyFileEncoding.set("UTF-8")
    preTagCommitMessage.set("chore: Release version")
    tagCommitMessage.set("chore: Release version")
    newVersionCommitMessage.set("chore: Next development version")
    failOnSnapshotDependencies.set(false)
    buildTasks.set(listOf(":core:build"))
    with(git) {
        requireBranch.set("")
        pushToRemote.set("")
    }
}

project.idea.project.settings.taskTriggers.afterSync(tasks.named("assemble"))

tasks.register("downloadDependencies") {
    description = "Download all dependencies to the Gradle cache"
    doLast {
        subprojects.forEach { subproject ->
            subproject.configurations.matching { it.isCanBeResolved }.forEach { it.resolve() }
        }
    }
}

tasks.wrapper {
    distributionType = Wrapper.DistributionType.ALL
}
