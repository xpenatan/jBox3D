plugins {
    id("java-library")
}

java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.javaWeb.get())
    withJavadocJar()
    withSourcesJar()
}

tasks.jar {
    from(layout.buildDirectory.dir("emscripten/web_wasm/lib")) {
        include("box3d.js", "box3d.wasm")
    }
    mustRunAfter(":box3d:builder:web_release_compile_wasm")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "web-wasm"
            from(components["java"])
        }
    }
}
