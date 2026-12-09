<img src="src/main/resources/assets/mercury/icon.png" alt="Mercury" width="128">

# Mercury

A Minecraft mod for better performance and shader support on **Apple Silicon Macs**.

Mercury replaces Apple's deprecated OpenGL 4.1 driver with **OpenGL 4.6 over Metal**, using [WineMetalGL](https://github.com/metalsharp/WineMetalGL).

- Compatible with all mods, including Sodium, Distant Horizons and Iris/Oculus shaders.
- Unlocks shader features normally disabled on macOS, like Complementary's Colored Lighting.
- Modpack safe: stays inactive on unsupported systems, servers, or when Vulkan is enabled.

![Mercury 1080p benchmark on Apple M3 Pro](docs/benchmark.jpg)

## Installation

1. Download the latest `.jar` from [Releases](https://github.com/pparanoiidd/mercury/releases).
2. Drop it into your instance's `mods` folder and launch.

To check it's working, open **F3** and look for `4.6.0 WineMetalGL` instead of `4.1 Metal`.

## Requirements

- Apple Silicon Mac on macOS 15.0 or newer
- Java 17+ (all standard JDKs and default launcher runtimes work)

| Loader       | Minecraft       | Notes                    |
| ------------ | --------------- | ------------------------ |
| **Fabric**   | 1.19 – 26.x+    | Fabric Loader 0.14.0+    |
| **NeoForge** | 1.21.1 – 26.x+  | —                        |
| **Forge**    | 1.18.2 – 1.20.1 | Forge 47.4.12+ on 1.20.1 |

## Troubleshooting

If F3 still shows OpenGL 4.1, search `logs/latest.log` for `[Mercury]`:

| Log message                                             | Fix                                                                                                |
| ------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| `Current Java runtime blocked loading native libraries` | Switch the instance's Java to Mojang's runtime or Azul Zulu.                                       |
| `Existing org.lwjgl.*.libname JVM arguments detected`   | Remove any `-Dorg.lwjgl.*.libname` flags from your JVM arguments.                                  |
| `Minecraft will render with Vulkan`                     | On 26.2+, set **Graphics API** to **Prefer OpenGL** and restart (Vulkan is the default from 26.4). |
| `Forge's early window already initialized Apple OpenGL` | Update Forge to 47.4.12+, or set `earlyWindowControl = false` in `config/fml.toml`.                |

Still stuck? [Open an issue](https://github.com/pparanoiidd/mercury/issues) with your `logs/latest.log`, the newest log in `~/Library/Logs/WineMetalGL/` (if any), your macOS version, and launcher.

### Environment variables

| Variable                | Effect                                                         |
| ----------------------- | -------------------------------------------------------------- |
| `MERCURY_DISABLE=1`     | Disable Mercury without removing it.                           |
| `MERCURY_KEEP_MAC_OS=1` | Report `MC_OS_MAC` to shader packs instead of `MC_OS_WINDOWS`. |
| `WMGLHOST_CORE=<path>`  | Use a different `libwinemetalgl.dylib` (for testing).          |

## Building from source

Requires an Apple Silicon Mac with:

- Xcode Command Line Tools
- JDK 17+
- `brew install cmake ninja sdl3 glfw`
- A [WineMetalGL](https://github.com/metalsharp/WineMetalGL) checkout (default: `~/Documents/Dev/WineMetalGL`)

```sh
./build.sh
```

This builds Mercury and WineMetalGL's arm64 core, and writes `build/mercury-<version>.jar`.

<details>
<summary>Build options</summary>

| Variable                           | Purpose                                                                       |
| ---------------------------------- | ----------------------------------------------------------------------------- |
| `WMGL_REPO_DIR`                    | WineMetalGL checkout path.                                                    |
| `WMGL_DYLIB_DIR`                   | Package prebuilt dylibs from this folder instead of building.                 |
| `LWJGL_GLFW_JAR` / `LWJGL_SDL_JAR` | LWJGL macOS arm64 natives (auto-detected from Prism, Official, and Modrinth). |
| `JAVA_HOME`                        | JDK to build with (auto-detected).                                            |
| `FABRIC_LOADER_JAR`                | `fabric-loader-*.jar` path (auto-detected).                                   |

</details>

Official releases are built reproducibly by [GitHub Actions](.github/workflows/release.yml) on a clean `macos-15` runner from pinned WineMetalGL commits and SHA-256-verified dependencies.

## Credits & license

Mercury is [LGPL-3.0-or-later](LICENSE). It bundles [WineMetalGL](https://github.com/metalsharp/WineMetalGL) (LGPL-3.0-or-later) and LWJGL's GLFW and SDL3 natives (BSD-3-Clause / zlib).

Huge thanks to [aaf2tbz](https://github.com/aaf2tbz) for their work on WineMetalGL ❤️
