plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaMain.get())
    withJavadocJar()
    withSourcesJar()
}

tasks.jar {
    mustRunAfter(":box3d:builder:jni_release_compile_shared")
    from(project(":box3d:builder").layout.buildDirectory.dir("staged/jni"))
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "desktop-jni"
            from(components["java"])
        }
    }
}

dependencies {
    api(project(":box3d:bindings:jni"))
    testImplementation(libs.junit)
}

tasks.test {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.processTestResources {
    mustRunAfter(":box3d:builder:jni_release_compile_shared")
    from(project(":box3d:builder").layout.buildDirectory.dir("staged/jni"))
}

sourceSets.test {
    java.srcDir(rootProject.file("box3d/base/src/support/java"))
}
