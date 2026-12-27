plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaFFM.get())
    withJavadocJar()
    withSourcesJar()
}

tasks.jar {
    mustRunAfter(":box3d:builder:ffm_release_compile_shared")
    from(project(":box3d:builder").layout.buildDirectory.dir("staged/ffm"))
}

// Exercise the same API and lifecycle tests through the FFM implementation.
dependencies {
    testImplementation(libs.junit)
}

sourceSets.test {
    java.srcDir(rootProject.file("box3d/desktop/jni/src/test/java"))
    java.srcDir(rootProject.file("box3d/base/src/support/java"))
}

tasks.processTestResources {
    mustRunAfter(":box3d:builder:ffm_release_compile_shared")
    from(project(":box3d:builder").layout.buildDirectory.dir("staged/ffm"))
}

tasks.test {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "desktop-ffm"
            from(components["java"])
        }
    }
}
