# Build and sample usage

This guide covers building jBox3D from source and running its sample applications. For library dependencies and artifact selection, see the main [README](../README.md).

## Requirements

- JDK 25 for the full build, FFM runtime, and libFDX modules.
- CMake, Ninja and a platform C/C++ toolchain including MSVC on Windows, clang or GCC on Linux, or Xcode command-line tools on macOS.
- Activate the Emscripten SDK environment before building WebAssembly. On Windows run `& "$env:EMSDK/emsdk_env.ps1"` in the build shell.
- Android SDK 36 and the NDK for Android targets. Set `ANDROID_NDK_HOME` to the NDK installation. libGDX requires API 21 and libFDX requires API 29.
- Access to Maven Central and the configured snapshot repository for Gradle dependencies.

The Gradle wrapper uses Gradle 9.6.1. The commands below use PowerShell on Windows; on macOS or Linux, use `./gradlew` instead of `.\gradlew.bat`.

## Version catalog

Build targets, publication versions, plugin versions, and external dependencies are declared in `gradle/libs.versions.toml`. Catalog aliases use lower camelCase so their generated Gradle accessors remain flat.

## Select dependencies

The samples use the projects in this checkout by default. To test a published jParser 2.0 build of jBox3D, set `jbox3dMavenVersion` in `gradle/libs.versions.toml` and add this override to the root `local.properties` file.

```properties
examplesUseMavenArtifacts=true
```

Pass `-PexamplesUseMavenArtifacts=true` to override the setting for one Gradle invocation. The local property overrides `examplesUseMavenArtifacts` in the catalog. Remove the override or set it to `false` to return to the local projects.

The build uses the jParser snapshot in the version catalog. To use the sibling jParser checkout, pass `-PuseLocalJParser=true`. Override its location with `-PjParserPath=E:/src/jParser`.

The libFDX samples use `:extensions:fdx` locally and `com.github.xpenatan.jBox3D:fdx` in Maven mode. Choose the same jBox3D version for the extension and its runtime. The libFDX plugin and graphics backends use the same snapshot. WebGPU and Box3D both use jParser 2.0.

On Linux x64 the pinned libFDX native shader compiler requires glibc 2.43 or newer. With an older glibc the libFDX samples can report an unavailable shader compiler or an invalid WebGPU pipeline layout. The Box3D JNI and FFM libraries and the libGDX samples also run on Ubuntu with glibc 2.39.

## Project layout

| Area | Modules | Purpose |
| --- | --- | --- |
| Source and bindings | `:box3d:download`, `:box3d:builder` | Download Box3D, generate bindings, and build native targets. |
| Core Java API | `:box3d:base`, `:box3d:core` | Runtime-loader support and the platform-neutral API. |
| Desktop and Android JNI | `:box3d:bindings:jni` | One JNI binding with a native JAR per desktop platform and Android ABI. |
| Desktop FFM | `:box3d:bindings:ffm` | Java 25 FFM bindings and native libraries. |
| WebAssembly | `:box3d:bindings:web` | TeaVM web API and the Emscripten module. |
| libGDX | `:extensions:gdx:gl` | OpenGL debug renderer and math conversions. |
| libFDX | `:extensions:fdx` | Instanced solid and wireframe debug rendering and math conversions. |
| Samples | `:samples:shared`, `:samples:gdx:*`, `:samples:fdx:*` | Shared scenarios and platform launchers. |

Each sample framework has a `core` module and a `platforms` directory containing `desktop-jni`, `desktop-ffm`, `android` and `web` launchers. Only the sample apps use the Android Gradle plugin.

## Generate the bindings

Download the pinned Box3D source and generate the Java and native bindings:

```powershell
.\gradlew.bat :box3d:download:box3d_download_source
.\gradlew.bat :box3d:builder:api_generate_sources
```

Set `box3dSource` in `gradle/libs.versions.toml` to either a released Box3D version such as `0.1.0` or a 7- to 40-character Git commit hash. Released versions resolve to `v<version>` tags; commit hashes resolve directly. To override the catalog value for one invocation, pass `-Pbox3dSource=<version-or-commit>`:

```powershell
.\gradlew.bat :box3d:builder:api_generate_sources "-Pbox3dSource=3fc20f5b453ba9e14cdf54ecafa87a2a4bcdf53c"
```

The downloaded source lives under `box3d/download/build/box3d-source`. Generated Java files under `box3d/core` and `box3d/bindings` are ignored by Git. Edit the WebIDL, the C++ wrapper or the handwritten helpers in `box3d/base`. Run `:box3d:builder:verifyBox3dApiCoverage` to check the wrapper against the pinned headers.

## Build native runtimes

The local desktop and Android launchers build their required native JARs. The commands below also let you build them independently. Build the Wasm runtime before running web samples.

### Desktop

Windows x64:

```powershell
.\gradlew.bat :box3d:builder:jni_windows_x64_release
.\gradlew.bat :box3d:builder:ffm_windows_x64_release
```

Replace `windows_x64` with `linux_x64`, `macos_x64`, or `macos_arm64` for the corresponding desktop target.

After building both desktop libraries, exercise the bindings and both sets of math conversions with the test tasks.

```powershell
.\gradlew.bat :box3d:bindings:jni:test :box3d:bindings:ffm:test :extensions:gdx:gl:test :extensions:fdx:test
```

### WebAssembly

```powershell
.\gradlew.bat :box3d:builder:web_wasm_release
```

### Android

The JNI build packages arm64-v8a, armeabi-v7a, x86 and x86_64.

```powershell
.\gradlew.bat :box3d:builder:jni_android_release
```

Use `-PandroidAbi=x86_64` to build or run for just the x86_64 emulator.

### Prepare a local Maven repository

Build the target runtimes first. Then run `.\gradlew.bat prepareSnapshot` in a separate invocation. Gradle includes the native JARs present in `box3d/bindings/jni/build/classifiers` and `box3d/bindings/ffm/build/classifiers` when it configures the publications. The resulting repository is under `build/snapshot-deploy`.

## Run the samples

### Desktop

libGDX OpenGL:

```powershell
.\gradlew.bat :samples:gdx:platforms:desktop-jni:box3d_gdx_desktop_jni_run
.\gradlew.bat :samples:gdx:platforms:desktop-ffm:box3d_gdx_desktop_ffm_run
```

libFDX OpenGL, WebGPU, Vulkan, and Direct3D 12 (Windows):

```powershell
.\gradlew.bat :samples:fdx:platforms:desktop-jni:box3d_fdx_desktop_gl_jni_run
.\gradlew.bat :samples:fdx:platforms:desktop-jni:box3d_fdx_desktop_wgpu_jni_run
.\gradlew.bat :samples:fdx:platforms:desktop-jni:box3d_fdx_desktop_vulkan_jni_run
.\gradlew.bat :samples:fdx:platforms:desktop-jni:box3d_fdx_desktop_d3d12_jni_run

.\gradlew.bat :samples:fdx:platforms:desktop-ffm:box3d_fdx_desktop_gl_ffm_run
.\gradlew.bat :samples:fdx:platforms:desktop-ffm:box3d_fdx_desktop_wgpu_ffm_run
.\gradlew.bat :samples:fdx:platforms:desktop-ffm:box3d_fdx_desktop_vulkan_ffm_run
.\gradlew.bat :samples:fdx:platforms:desktop-ffm:box3d_fdx_desktop_d3d12_ffm_run
```

### Web

The browser samples run on TeaVM WasmGC. Build the WebAssembly runtime first and then launch one of the following samples.

libGDX OpenGL:

```powershell
.\gradlew.bat :samples:gdx:platforms:web:gdx_teavm_web_wasm_run
```

libFDX OpenGL and WebGPU:

```powershell
.\gradlew.bat :samples:fdx:platforms:web:libfdx_web_webgl_run
.\gradlew.bat :samples:fdx:platforms:web:libfdx_web_webgpu_run
```

These are the target-specific build-and-run tasks registered directly by the
libFDX Gradle plugin.

Stage the complete GitHub Pages site with renderer and runtime directory levels:

```powershell
.\gradlew.bat :samples:gdx:platforms:web:box3d_web_samples_pages_build
```

The site includes libGDX WebGL at `gdx/gl/wasm/`, libFDX WebGL at `fdx/gl/wasm/` and libFDX WebGPU at `fdx/webgpu/wasm/?graphics=webgpu`.

### Android

Build the JNI runtime, then install and launch a sample through `adb`:

```powershell
.\gradlew.bat :box3d:builder:jni_android_release
.\gradlew.bat :samples:gdx:platforms:android:box3d_gdx_android_jni_run
.\gradlew.bat :samples:fdx:platforms:android:box3d_fdx_android_gles_run
.\gradlew.bat :samples:fdx:platforms:android:box3d_fdx_android_wgpu_jni_run
.\gradlew.bat :samples:fdx:platforms:android:box3d_fdx_android_vulkan_run
```

`adb` is resolved from `local.properties`, `ANDROID_HOME`, `ANDROID_SDK_ROOT`, or `PATH`.

## Controls and sample selection

Use the sample menu and settings panel to choose a scenario, renderer options, solver settings, and debug views. In the libGDX front end:

- Hold the right mouse button to look around.
- Use `WASD` or the arrow keys to move and `Q`/`E` to move vertically.
- Press `R` to restart the scenario, `C` to reset the camera, or `T` to throw the selected shape.
- Click to throw toward the pointer.
- Hold `Ctrl` and drag with the primary button to pick a body.

Launchers accept a category and name through `jbox3d.sample.sample`, or a registry index through `jbox3d.sample.sampleIndex`:

```powershell
$env:GRADLE_OPTS = '-Djbox3d.sample.sample=Stacking/Single Box'
.\gradlew.bat :samples:gdx:platforms:desktop-jni:box3d_gdx_desktop_jni_run
```
