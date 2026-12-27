import java.util.Properties

plugins {
    id("java")
    alias(libs.plugins.easyPublishing)
}

val jbox3dPublishedModules = linkedMapOf(
    ":box3d:core" to "core",
    ":box3d:bindings:jni" to "shared-jni",
    ":box3d:desktop:jni" to "desktop-jni",
    ":box3d:bindings:ffm" to "desktop-ffm",
    ":box3d:bindings:web" to "web-wasm",
    ":box3d:android:jni" to "android-jni",
    ":extensions:gdx:gl" to "gdx-gl",
    ":extensions:fdx" to "fdx",
)

val examplesUseMavenArtifacts = Properties()
    .apply { rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use(::load) }
    .getProperty("examplesUseMavenArtifacts", libs.versions.examplesUseMavenArtifacts.get())
    .toBooleanStrict()
extra["examplesUseMavenArtifacts"] = examplesUseMavenArtifacts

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
    modules(jbox3dPublishedModules.keys.toList())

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

project(":box3d:core").includeBox3dHelpers()
project(":box3d:bindings:jni").includeBox3dHelpers()
project(":box3d:bindings:ffm").includeBox3dHelpers()
project(":box3d:bindings:web").includeBox3dHelpers()
