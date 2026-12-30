**Mercury** is a client-side performance mod that makes the game run much faster on macOS and gets shaders working like they do on Windows.

![Mercury on Apple M3 Pro: 448 FPS vs 228 FPS without shaders (2.0×), 139 FPS vs 84 FPS with Complementary shaders (1.7×)](https://raw.githubusercontent.com/pparanoiidd/mercury/main/docs/page/performance_hero.jpg)

**Works with all your mods**, including Sodium, Iris, Distant Horizons and Voxy.

You also get shader features that macOS normally lacks, like Complementary's coloured lighting. Shaders that used to crash on Mac, like Solas, now run too.

![Complementary's coloured lighting, without and with Mercury](https://raw.githubusercontent.com/pparanoiidd/mercury/main/docs/page/shaders_colored_lighting.jpg)

## Installation

Install it from your launcher, or drop the `.jar` into your `mods` folder. It's the same file for every loader.

| Loader   | Minecraft version |
| -------- | ----------------- |
| Fabric   | 1.19 and newer    |
| NeoForge | 1.21.1 and newer  |
| Forge    | 1.18.2 to 1.20.1  |

You'll need an Apple Silicon Mac (M1 or newer), macOS 15+ and Java 17+. On 1.20.1, Forge needs to be 47.4.12 or newer.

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

## How it works

Mercury swaps Apple's old OpenGL 4.1 driver (deprecated since 2018) for OpenGL 4.6 running on top of Metal, powered by [WineMetalGL](https://github.com/metalsharp/WineMetalGL). Huge thanks to [aaf2tbz](https://github.com/aaf2tbz) for building it ❤️

Mercury is open source under [LGPL-3.0](https://github.com/pparanoiidd/mercury/blob/main/LICENSE), and releases are built straight from the source by GitHub Actions.
