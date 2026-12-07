<img src="src/main/resources/assets/mercury/icon.png" alt="Mercury" width="128">

# Mercury

Mercury is a mod for Fabric, NeoForge, and Forge that improves performance and shader support on Apple Silicon Macs. It does that by running **OpenGL 4.6 over Metal** via [WineMetalGL](https://github.com/metalsharp/WineMetalGL), replacing Apple's deprecated OpenGL 4.1 driver.

- Compatible with all mods, including Sodium and Iris/Oculus shaders.
- Unlocks shader features normally disabled on macOS (such as Complementary's Colored Lighting).
- Modpack safe: automatically disables itself on unsupported systems and servers.

## Downloads & Installation

1. Download the latest `.jar` from the [GitHub Releases](https://github.com/pparanoiidd/mercury/releases) page.
2. Place it in your instance's `mods` folder and launch Minecraft.

To confirm Mercury is active, open the **F3** screen and look for `4.6.0 WineMetalGL` instead of Apple's `4.1 Metal`.

## Compatibility

- **System:** Apple Silicon Mac running macOS 15.0 (2024) or newer
- **Java:** Java 17+ (all standard JDKs and default launcher runtimes work)

### Mod Loaders

| Mod Loader   | Minecraft Versions | Requirements             |
| ------------ | ------------------ | ------------------------ |
| **Fabric**   | 1.19 - 26.x+       | Fabric Loader 0.14.0+    |
| **NeoForge** | 1.21.1 - 26.x+     | —                        |
| **Forge**    | 1.18.2 - 1.20.1    | Forge 47.4.12+ on 1.20.1 |

## Troubleshooting & Issues

If F3 still shows OpenGL 4.1, search `logs/latest.log` for `[Mercury]`:

- `Current Java runtime blocked loading native libraries` — switch your instance's Java runtime to Mojang's runtime or Azul Zulu.
- `Existing org.lwjgl.*.libname JVM arguments detected` — remove any manual `-Dorg.lwjgl.*.libname` flags from your launcher's JVM arguments.
- `Minecraft will render with Vulkan` — on 26.2+, set the in-game **Graphics API** option to **Prefer OpenGL** and restart. (From 26.4, the `Default` is Vulkan.)
- `Forge's early window already initialized Apple OpenGL` — update Forge to 47.4.12+ (or set `earlyWindowControl = false` in `config/fml.toml`).

Optional environment variables:

- `MERCURY_DISABLE=1` — temporarily disable Mercury without removing the mod.
- `MERCURY_KEEP_MAC_OS=1` — keep Iris/Oculus reporting `MC_OS_MAC` to shader packs instead of `MC_OS_WINDOWS`.
- `WMGLHOST_CORE=/path/to/libwinemetalgl.dylib` — override the bundled WineMetalGL core for testing.

Still running into problems? Open an [issue](https://github.com/pparanoiidd/mercury/issues) with your `logs/latest.log`, the newest log from `~/Library/Logs/WineMetalGL/` (if present), macOS version, and launcher.

## Building from Source

### Prerequisites

- macOS on Apple Silicon with Xcode Command Line Tools
- JDK 17+ (`javac` and `jar`)
- Homebrew build tools: `brew install cmake ninja sdl3 glfw`
- A local checkout of [WineMetalGL](https://github.com/metalsharp/WineMetalGL) (default: `~/Documents/Dev/WineMetalGL`)

### Compiling

```sh
./build.sh
```

This compiles Mercury, builds WineMetalGL's arm64 core and GLFW/SDL3 glue, and outputs `build/mercury-<version>.jar`.

<details>
<summary>Optional build environment variables</summary>

- `WMGL_REPO_DIR` — path to your WineMetalGL checkout (default: `~/Documents/Dev/WineMetalGL`)
- `WMGL_DYLIB_DIR` — package prebuilt dylibs from this folder instead of building from source
- `LWJGL_GLFW_JAR` / `LWJGL_SDL_JAR` — override LWJGL macOS arm64 natives jars (auto-detected from Prism, Official, and Modrinth launchers)
- `JAVA_HOME` — JDK providing `javac` and `jar` (auto-detected if unset)
- `FABRIC_LOADER_JAR` — path to `fabric-loader-*.jar` (auto-detected if unset)

</details>

Official release JARs are built reproducibly via GitHub Actions on a clean `macos-15` runner from pinned `metalsharp/WineMetalGL` tags and SHA-256-verified LWJGL/Fabric artifacts (see [`.github/workflows/release.yml`](.github/workflows/release.yml)).

## Credits & License

Mercury is licensed under [LGPL-3.0-or-later](LICENSE) and bundles [WineMetalGL](https://github.com/metalsharp/WineMetalGL) (`LGPL-3.0-or-later`) along with LWJGL's GLFW and SDL3 natives (`zlib`).

Huge thanks to [aaf2tbz](https://github.com/aaf2tbz) for their work on [WineMetalGL](https://github.com/metalsharp/WineMetalGL) ❤️
