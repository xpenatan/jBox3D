# jBox3D

[![Snapshot build](https://github.com/xpenatan/jBox3D/actions/workflows/snapshot.yml/badge.svg)](https://github.com/xpenatan/jBox3D/actions/workflows/snapshot.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.xpenatan.jBox3D/core)](https://central.sonatype.com/namespace/com.github.xpenatan.jBox3D)

Java bindings for [Box3D](https://github.com/erincatto/box3d) across desktop, web, and Android.

jBox3D uses [jParser 2.0](https://github.com/xpenatan/jParser) to generate a common Java API and implementations for desktop JNI, desktop FFM, Android JNI and the web. The browser samples run on TeaVM WasmGC and load Box3D as an Emscripten WebAssembly module.

**Online samples:** [xpenatan.github.io/jBox3D](https://xpenatan.github.io/jBox3D) | **2D companion project:** [jBox2D](https://github.com/xpenatan/jBox2d)

## Use jBox3D

The Maven group is `com.github.xpenatan.jBox3D`. Use the same version for all jBox3D dependencies. This example uses the unified JNI artifact for Windows x64. Select the classifier for your target when using a build published from this layout.

```kotlin
repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
}

val jbox3dVersion = "-SNAPSHOT"

dependencies {
    compileOnly("com.github.xpenatan.jBox3D:core:$jbox3dVersion")
    runtimeOnly("com.github.xpenatan.jBox3D:box3d-jni:$jbox3dVersion")
    runtimeOnly("com.github.xpenatan.jBox3D:box3d-jni:$jbox3dVersion:windows-x86_64")
}
```

Keep `core` on the compile classpath only. Each backend provides its own implementation of those same Java classes. Platform launchers can use `implementation` on their selected backend directly.

| Artifact | Purpose |
| --- | --- |
| `core` | Java 17 compile-time API for shared code |
| `box3d-jni` | Java 17 JNI bindings for desktop and Android |
| `desktop-ffm` | Java 25 FFM bindings for desktop |
| `web-wasm` | TeaVM binding, Emscripten factory, WebAssembly binary and jParser loader |
| `gdx-gl` | Optional libGDX rendering and math integration |
| `fdx` | Optional libFDX debug renderer and math converters for Java 25 |

JNI and FFM each provide a Java JAR and separate native JARs. Add one `runtimeOnly` dependency per supported target using the same artifact and version as the binding.

| Target | Native classifiers |
| --- | --- |
| Desktop JNI or FFM | `windows-x86_64`, `linux-x86_64`, `macos-x86_64`, `macos-aarch64` |
| Android JNI | `android-arm64-v8a`, `android-armeabi-v7a`, `android-x86`, `android-x86_64` |

For example, an Android launcher targeting ARM devices can use the following dependencies.

```kotlin
dependencies {
    implementation("com.github.xpenatan.jBox3D:box3d-jni:$jbox3dVersion")
    runtimeOnly("com.github.xpenatan.jBox3D:box3d-jni:$jbox3dVersion:android-arm64-v8a")
    runtimeOnly("com.github.xpenatan.jBox3D:box3d-jni:$jbox3dVersion:android-armeabi-v7a")
}
```

For libFDX, add `implementation("com.github.xpenatan.jBox3D:fdx:$jbox3dVersion")` alongside the selected runtime. Import `FdxDebugRenderer` and `FdxBox3DConverter` from `com.github.xpenatan.box3d.fdx`. The renderer owns the native debug draw and its temporary values. Call `dispose()` on the renderer when finished.

## API model

The web binding includes the Emscripten loader and Wasm binary. The jParser loader registers Box3D during asynchronous initialization. For Java 25 desktop applications, pass `--enable-native-access=ALL-UNNAMED` when running on the classpath.

```java
JBox3DLoader.init((success, failure) -> {
    if (!success) {
        throw new IllegalStateException("Box3D initialization failed", failure);
    }
    JBox3D api = JBox3DLoader.box3d();
    B3WorldDef definition = api.createB3WorldDef();
    try {
        B3World world = api.createB3World(definition);
        try {
            world.Step(1.0f / 60.0f, 4);
        } finally {
            world.DestroyHandle();
            world.dispose();
        }
    } finally {
        definition.dispose();
    }
});
```

Use the facade for factories and former static calls. Release owned native wrappers with `dispose()`, including copies returned by WebIDL `[Value]` getters. `DestroyHandle()` destroys the underlying Box3D resource. Borrowed callback arguments are valid only during the callback. Keep callback registrations and their owners alive while Box3D uses them, including the world definition when providing a custom task scheduler.

## Samples

The sample suite includes a libGDX OpenGL renderer, plus libFDX OpenGL, WebGPU, Vulkan, and Direct3D 12 renderers where supported.

## Documentation

- [Build from source and run the samples](docs/usage.md)
- [Binding contract](box3d/builder/src/main/cpp/box3d.idl)

## Status

Box3D and its Java API are still evolving. Binding generation, native packaging, integrations, and cross-platform samples are available, but APIs may change between releases.

## License

jBox3D is licensed under the [Apache License 2.0](LICENSE). Upstream Box3D is developed by Erin Catto and is licensed under the MIT license.
