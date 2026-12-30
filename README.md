# <img src="src/main/resources/assets/mercury/icon.png" width="44" height="44" align="absmiddle" alt=""> Mercury

**Mercury** is a client-side performance mod that makes the game run much faster on macOS and gets shaders working like they do on Windows.

![Mercury on Apple M3 Pro: 448 FPS vs 228 FPS without shaders (2.0×), 139 FPS vs 84 FPS with Complementary shaders (1.7×)](docs/page/performance_hero.jpg)

**Works with all your mods**, including Sodium, Iris, Distant Horizons and Voxy.

Also you get shader features that macOS normally lacks, like Complementary's coloured lighting. Shaders that used to crash on Mac, like Solas, now run too.

![Complementary's coloured lighting, without and with Mercury](docs/page/shaders_colored_lighting.jpg)

## Installation

Install Mercury from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mercury-mac) through your launcher, or download the `.jar` from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mercury-mac) or [GitHub Releases](https://github.com/pparanoiidd/mercury/releases) and drop it into your instance's `mods` folder. It's the same file for every loader.

| Loader       | Minecraft version | Notes                    |
| ------------ | ----------------- | ------------------------ |
| **Fabric**   | 1.19 and newer    | Fabric Loader 0.14.0+    |
| **NeoForge** | 1.21.1 and newer  | —                        |
| **Forge**    | 1.18.2 to 1.20.1  | Forge 47.4.12+ on 1.20.1 |

You'll need an Apple Silicon Mac (M1 or newer), macOS 15+ and Java 17+.

**Playing 26.4 or newer?** Minecraft now defaults to Vulkan, so set Video Settings → Graphics API to Prefer OpenGL and restart to use Mercury.

To check it's working, press **F3** and look at the GPU Driver line on the right. It should start with `4.6 Mercury` instead of `4.1 Metal`.

## FAQ & troubleshooting

**Is it safe to put in a modpack?**  
Yes. It does nothing on Windows, Linux, Intel Macs, servers, or when Minecraft is using Vulkan.

**Are any mods incompatible?**  
Only rare ones that also replace the graphics backend, like GLA, VulkanMod or Metallum.

**F3 still says `4.1 Metal`?**  
Search `logs/latest.log` for `[Mercury]` to see why it didn't start. It's usually one of these:

- **Java blocked native libraries.** Switch the instance to Mojang's Java or Azul Zulu.
- **Java is running as x86_64 (Rosetta).** Switch the instance to an ARM64 (`aarch64`) Java.
- **Something else is overriding LWJGL.** Remove any `-Dorg.lwjgl.*.libname` flags or conflicting renderer mods.
- **Minecraft is using Vulkan (26.2+).** Set Graphics API to Prefer OpenGL and restart. Vulkan is the default from 26.4.
- **Forge is too old (1.20.1).** Update Forge, or set `earlyWindowControl = false` in `config/fml.toml`.

**Found a bug?**  
[Open an issue](https://github.com/pparanoiidd/mercury/issues) with your `logs/latest.log`, macOS version and launcher. If there's a log in `~/Library/Logs/WineMetalGL/`, attach the newest one too.

<details>
<summary>Environment variables</summary>

| Variable                | Effect                                                                                                        |
| ----------------------- | ------------------------------------------------------------------------------------------------------------- |
| `MERCURY_DISABLE=1`     | Disable Mercury without removing it.                                                                          |
| `MERCURY_KEEP_MAC_OS=1` | Keep macOS OS reporting for shader packs (`MC_OS_MAC`) and Distant Horizons instead of overriding to Windows. |
| `WMGLHOST_CORE=<path>`  | Use a different `libwinemetalgl.dylib` (for testing).                                                         |

</details>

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

Official releases are built by [GitHub Actions](.github/workflows/release.yml) on a clean `macos-26` runner, from pinned WineMetalGL commits and SHA-256-verified dependencies.

## How it works & license

Mercury swaps Apple's old OpenGL 4.1 driver (deprecated since 2018) for OpenGL 4.6 running on top of Metal, powered by [WineMetalGL](https://github.com/metalsharp/WineMetalGL). Huge thanks to [aaf2tbz](https://github.com/aaf2tbz) for building it ❤️

Mercury is open source under [LGPL-3.0-or-later](LICENSE). It bundles [WineMetalGL](https://github.com/metalsharp/WineMetalGL) (LGPL-3.0-or-later) and LWJGL's GLFW and SDL3 natives (BSD-3-Clause / zlib).
