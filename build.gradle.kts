import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven
import java.util.Properties

plugins {
    id("java")
    alias(libs.plugins.easyPublishing)
}

val examplesUseMavenArtifacts = providers.gradleProperty("examplesUseMavenArtifacts").orNull ?: Properties()
    .apply { rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use(::load) }
    .getProperty("examplesUseMavenArtifacts", libs.versions.examplesUseMavenArtifacts.get())

extra["examplesUseMavenArtifacts"] = examplesUseMavenArtifacts.toBooleanStrict()
val hostArch = System.getProperty("os.arch")
extra["desktopClassifier"] = when {
    System.getProperty("os.name").startsWith("Windows") -> "windows-x86_64"
    System.getProperty("os.name").startsWith("Mac") ->
        if(hostArch == "aarch64" || hostArch == "arm64") "macos-aarch64" else "macos-x86_64"
    else -> "linux-x86_64"
}

allprojects {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://central.sonatype.com/repository/maven-snapshots/") }
        maven {
            url = uri("http://teavm.org/maven/repository/")
            isAllowInsecureProtocol = true
        }
    }

    configurations.configureEach {
        // Check for updates every sync
        resolutionStrategy.cacheChangingModulesFor(0, "seconds")
    }
}

easyPublishing {
    modules(
        ":box3d:core",
        ":box3d:bindings:jni",
        ":box3d:bindings:ffm",
        ":box3d:bindings:web",
        ":extensions:gdx:gl",
        ":extensions:fdx"
    )

    groupId.set(libs.versions.jbox3dGroup)
    releaseVersion.set(libs.versions.jbox3dRelease)
    snapshotVersion.set(libs.versions.jbox3dSnapshot)

    snapshotRepositoryUrl.set("https://central.sonatype.com/repository/maven-snapshots/")
    releaseRepositoryUrl.set("https://central.sonatype.com")
    username.set(providers.environmentVariable("CENTRAL_PORTAL_USERNAME"))
    password.set(providers.environmentVariable("CENTRAL_PORTAL_PASSWORD"))
    signingKey.set(providers.environmentVariable("SIGNING_KEY"))
    signingPassword.set(providers.environmentVariable("SIGNING_PASSWORD"))

    pomName.set(libs.versions.jbox3dName)
    pomDescription.set("Box3D Java bindings")
    projectUrl.set("https://github.com/xpenatan/jBox3D")

    developerId.set("Xpe")
    developerName.set("Natan")

    scmUrl.set("https://github.com/xpenatan/jBox3D")
    scmConnection.set("scm:git:https://github.com/xpenatan/jBox3D.git")
    scmDeveloperConnection.set("scm:git:ssh://git@github.com/xpenatan/jBox3D.git")
}

// Each backend provides its own implementation of the compile-only API.
fun Project.includeBox3dHelpers() {
    pluginManager.withPlugin("java") {
        extensions.getByType<SourceSetContainer>().named("main") {
            java.srcDir(rootProject.file("box3d/base/src/main/java"))
        }
        tasks.matching { it.name == "sourcesJar" || it.name == "javadoc" }.configureEach {
            dependsOn(":box3d:builder:api_generate_sources")
        }
    }
}

// jParser produces a separate native JAR per target. Keep identical paths on the build and publish hosts.
fun Project.configureBox3DBinding() {
    includeBox3dHelpers()
    val classifiers = layout.buildDirectory.dir("classifiers")
    val nativeJars = tasks.withType<Jar>().matching { it.name.endsWith("_jar") }
    nativeJars.configureEach {
        destinationDirectory.set(classifiers)
        archiveFileName.set(archiveClassifier.map { "$it.jar" })
    }
    // CI can supply prebuilt classifiers. Order local builds without requiring a toolchain on publish hosts.
    tasks.withType<AbstractPublishToMaven>().configureEach {
        mustRunAfter(nativeJars)
    }
}

project(":box3d:core").includeBox3dHelpers()
project(":box3d:bindings:jni").configureBox3DBinding()
project(":box3d:bindings:ffm").configureBox3DBinding()
project(":box3d:bindings:web").includeBox3dHelpers()
