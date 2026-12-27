pluginManagement {
    repositories {
        google {
            content {
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.google.android")
                includeGroup("com.google.testing.platform")
            }
        }
        mavenCentral {
            mavenContent { releasesOnly() }
        }
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            mavenContent { snapshotsOnly() }
        }
        gradlePluginPortal()
    }
}

rootProject.name = "jBox3D"

include(":box3d:builder")
include(":box3d:download")
include(":box3d:base")
include(":box3d:core")
include(":box3d:bindings:jni")
include(":box3d:bindings:ffm")
include(":box3d:bindings:web")
include(":extensions:gdx:gl")
include(":extensions:fdx")

include(":samples:shared")
include(":samples:gdx:core")
include(":samples:gdx:platforms:desktop-jni")
include(":samples:gdx:platforms:desktop-ffm")
include(":samples:gdx:platforms:web")
include(":samples:gdx:platforms:android")
include(":samples:fdx:core")
include(":samples:fdx:platforms:desktop-jni")
include(":samples:fdx:platforms:desktop-ffm")
include(":samples:fdx:platforms:web")
include(":samples:fdx:platforms:android")

if (providers.gradleProperty("useLocalJParser").orNull.toBoolean()) {
    val jParserCheckout = file(providers.gradleProperty("jParserPath").getOrElse("../jParser"))
    require(jParserCheckout.resolve("settings.gradle.kts").isFile) { "Missing jParser checkout at $jParserCheckout" }
    includeBuild(jParserCheckout) {
        dependencySubstitution {
            val group = "com.github.xpenatan.jParser"
            substitute(module("$group:$group.gradle.plugin")).using(project(":gradle-plugin"))
            substitute(module("$group:api-core")).using(project(":jParser:api:api-core"))
            substitute(module("$group:loader-core")).using(project(":jParser:loader:loader-core"))
            substitute(module("$group:loader-web")).using(project(":jParser:loader:loader-web"))
            substitute(module("$group:jvm")).using(project(":jParser:runtime:core"))
        }
    }
}
