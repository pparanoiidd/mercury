#!/bin/sh
# Builds the single universal Mercury mod JAR (Fabric + NeoForge, no Gradle required).
#
# By default, builds the arm64 WineMetalGL core and GLFW/SDL3 glue directly from
# WMGL_REPO_DIR into ./build/.
#
# Environment overrides:
#   MOD_VERSION        Mod base version (default: 0.2.0)
#   VERSION            Full mod version string (default: <MOD_VERSION>+wmgl<WMGL_VERSION>)
#   WMGL_REPO_DIR      WineMetalGL source checkout (default: $HOME/Documents/Dev/WineMetalGL)
#   WMGL_DYLIB_DIR     Optional: skip building from source and package prebuilt dylibs from this dir
#   LWJGL_GLFW_JAR     Optional: override path to lwjgl-glfw*natives-macos-arm64*.jar
#   LWJGL_SDL_JAR      Optional: override path to lwjgl-sdl*natives-macos-arm64*.jar
#   JAVA_HOME          Optional: JDK containing javac and jar (auto-detected if unset)
#   FABRIC_LOADER_JAR  Optional: path to fabric-loader-*.jar for compile-time API
set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
MOD_VERSION=${MOD_VERSION:-0.2.0}
WMGL_REPO_DIR=${WMGL_REPO_DIR:-"$HOME/Documents/Dev/WineMetalGL"}
PRISM_DIR="$HOME/Library/Application Support/PrismLauncher"
MC_DIR="$HOME/Library/Application Support/minecraft"
MODRINTH_DIR="$HOME/Library/Application Support/ModrinthApp/meta"

find_jdk_bin() {
    if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
        printf '%s\n' "$JAVA_HOME/bin"
        return 0
    fi
    for candidate in \
        "$PRISM_DIR/java/java-runtime-delta/bin" \
        "$PRISM_DIR/java/java-runtime-epsilon/bin" \
        "$PRISM_DIR/java/java-runtime-beta/bin"; do
        if [ -x "$candidate/javac" ] && [ -x "$candidate/jar" ]; then
            printf '%s\n' "$candidate"
            return 0
        fi
    done
    if command -v javac >/dev/null 2>&1 && javac -version >/dev/null 2>&1; then
        dirname "$(command -v javac)"
        return 0
    fi
    printf '%s\n' "ERROR: No JDK (javac + jar) found. Set JAVA_HOME." >&2
    exit 1
}

find_fabric_loader() {
    if [ -n "${FABRIC_LOADER_JAR:-}" ] && [ -f "$FABRIC_LOADER_JAR" ]; then
        printf '%s\n' "$FABRIC_LOADER_JAR"
        return 0
    fi
    found=$(find \
        "$PRISM_DIR/libraries/net/fabricmc/fabric-loader" \
        "$MC_DIR/libraries/net/fabricmc/fabric-loader" \
        "$MODRINTH_DIR/libraries/net/fabricmc/fabric-loader" \
        -name 'fabric-loader-*.jar' 2>/dev/null | sort | tail -n 1 || true)
    if [ -n "$found" ]; then
        printf '%s\n' "$found"
        return 0
    fi
    printf '%s\n' "ERROR: No fabric-loader-*.jar found. Set FABRIC_LOADER_JAR." >&2
    exit 1
}

find_lwjgl_natives() {
    module=$1
    find \
        "$PRISM_DIR/libraries/org/lwjgl" \
        "$MC_DIR/libraries/org/lwjgl" \
        "$MODRINTH_DIR/libraries/org/lwjgl" \
        -name "$module*natives-macos-arm64*.jar" 2>/dev/null | sort | tail -n 1 || true
}

WMGL_VERSION=""
if [ -f "$WMGL_REPO_DIR/CMakeLists.txt" ]; then
    WMGL_VERSION=$(sed -n 's/^project(WineMetalGL VERSION \([^ ]*\).*/\1/p' "$WMGL_REPO_DIR/CMakeLists.txt" | head -n 1)
fi
if [ -n "${VERSION:-}" ]; then
    FINAL_VERSION="$VERSION"
elif [ -n "$WMGL_VERSION" ]; then
    FINAL_VERSION="${MOD_VERSION}+wmgl${WMGL_VERSION}"
else
    FINAL_VERSION="$MOD_VERSION"
fi

JDK_BIN=$(find_jdk_bin)
FABRIC_JAR=$(find_fabric_loader)
JAVAC="$JDK_BIN/javac"
JAR="$JDK_BIN/jar"

OUT_DIR="$SCRIPT_DIR/build"
STUBS_DIR="$OUT_DIR/stubs-classes"
STAGE_DIR="$OUT_DIR/stage"
NATIVES_DIR="$STAGE_DIR/natives/macos-arm64"
MANIFEST_FILE="$OUT_DIR/MANIFEST.MF"
JAR_PATH="$OUT_DIR/mercury-$FINAL_VERSION.jar"

rm -rf "$STUBS_DIR" "$STAGE_DIR"
mkdir -p "$STUBS_DIR" "$NATIVES_DIR" "$STAGE_DIR/META-INF/services"

echo "==> Compiling compile-only loader API stubs"
"$JAVAC" \
    --release 17 \
    -d "$STUBS_DIR" \
    "$SCRIPT_DIR/src/stubs/java/net/neoforged/neoforgespi/ILaunchContext.java" \
    "$SCRIPT_DIR/src/stubs/java/net/neoforged/neoforgespi/earlywindow/GraphicsBootstrapper.java" \
    "$SCRIPT_DIR/src/stubs/java/net/neoforged/neoforgespi/locating/IModFileCandidateLocator.java" \
    "$SCRIPT_DIR/src/stubs/java/net/neoforged/neoforgespi/locating/IDiscoveryPipeline.java" \
    "$SCRIPT_DIR/src/stubs/java/net/neoforged/neoforgespi/locating/ModFileDiscoveryAttributes.java" \
    "$SCRIPT_DIR/src/stubs/java/net/neoforged/neoforgespi/locating/IncompatibleFileReporting.java" \
    "$SCRIPT_DIR/src/stubs/java/net/minecraftforge/fml/loading/ImmediateWindowProvider.java" \
    "$SCRIPT_DIR/src/stubs/java/net/minecraftforge/forgespi/locating/IModFile.java" \
    "$SCRIPT_DIR/src/stubs/java/net/minecraftforge/forgespi/locating/IModLocator.java"

echo "==> Compiling Java sources (--release 17) using $JAVAC"
"$JAVAC" \
    --release 17 \
    -cp "$FABRIC_JAR:$STUBS_DIR" \
    -d "$STAGE_DIR" \
    "$SCRIPT_DIR/src/main/java/dev/mercury/MercuryBootstrap.java" \
    "$SCRIPT_DIR/src/main/java/dev/mercury/fabric/MercuryFabric.java" \
    "$SCRIPT_DIR/src/main/java/dev/mercury/neoforge/MercuryNeoForge.java" \
    "$SCRIPT_DIR/src/main/java/dev/mercury/neoforge/MercuryNeoForgeLocator.java" \
    "$SCRIPT_DIR/src/main/java/dev/mercury/forge/MercuryForgeEarlyWindow.java" \
    "$SCRIPT_DIR/src/main/java/dev/mercury/forge/MercuryForgeLocator.java"

echo "==> Staging resources, metadata, and service descriptors (version $FINAL_VERSION)"
sed "s/\${version}/$FINAL_VERSION/g" "$SCRIPT_DIR/src/main/resources/fabric.mod.json" > "$STAGE_DIR/fabric.mod.json"
cp "$SCRIPT_DIR/src/main/resources/META-INF/services/"* "$STAGE_DIR/META-INF/services/"
if [ -d "$SCRIPT_DIR/src/main/resources/assets" ]; then
    cp -R "$SCRIPT_DIR/src/main/resources/assets" "$STAGE_DIR/assets"
fi
cat "$SCRIPT_DIR/src/main/resources/META-INF/MANIFEST.MF" > "$MANIFEST_FILE"
printf 'Implementation-Version: %s\n' "$FINAL_VERSION" >> "$MANIFEST_FILE"

# Build metadata-only sub-JAR so Mercury and its icon appear in NeoForge's in-game Mods screen.
META_JAR_STAGE="$OUT_DIR/neoforge-meta-stage"
META_JAR_MANIFEST="$OUT_DIR/NEOFORGE-META-MANIFEST.MF"
rm -rf "$META_JAR_STAGE"
mkdir -p "$META_JAR_STAGE/META-INF"
sed "s/\${version}/$FINAL_VERSION/g" "$SCRIPT_DIR/src/main/resources/META-INF/neoforge.mods.toml.template" \
    > "$META_JAR_STAGE/META-INF/neoforge.mods.toml"
cp "$SCRIPT_DIR/src/main/resources/assets/mercury/icon.png" "$META_JAR_STAGE/mercury-icon.png"
cat > "$META_JAR_MANIFEST" <<EOF
Manifest-Version: 1.0
Automatic-Module-Name: dev.mercury.mod
Implementation-Version: $FINAL_VERSION
EOF
"$JAR" --create --file "$STAGE_DIR/META-INF/mercury-neoforge-mod.jar" \
    --manifest="$META_JAR_MANIFEST" -C "$META_JAR_STAGE" .

WMGL_LIBS="libwinemetalgl.dylib libwmglhost.dylib libglfw.dylib libglfw-real.dylib libSDL3.dylib libSDL3-real.dylib"
REQUIRED_LIBS="$WMGL_LIBS libmercury_glinterop.dylib"

if [ -n "${WMGL_DYLIB_DIR:-}" ]; then
    echo "==> Staging prebuilt arm64 dylibs from $WMGL_DYLIB_DIR"
    for lib in $WMGL_LIBS; do
        src="$WMGL_DYLIB_DIR/$lib"
        if [ ! -f "$src" ]; then
            printf 'ERROR: Missing required library: %s\n' "$src" >&2
            exit 1
        fi
        cp "$src" "$NATIVES_DIR/$lib"
        chmod 755 "$NATIVES_DIR/$lib"
    done
    install_name_tool -id @loader_path/libglfw-real.dylib "$NATIVES_DIR/libglfw-real.dylib"
    install_name_tool -id @loader_path/libSDL3-real.dylib "$NATIVES_DIR/libSDL3-real.dylib"
else
    echo "==> Building WineMetalGL ${WMGL_VERSION:-source} arm64 core from $WMGL_REPO_DIR"
    cmake -S "$WMGL_REPO_DIR" -B "$WMGL_REPO_DIR/build/arm64-release" -G Ninja \
        -DWMGL_HOST_ONLY=ON -DCMAKE_BUILD_TYPE=Release -DCMAKE_OSX_ARCHITECTURES=arm64 >/dev/null
    cmake --build "$WMGL_REPO_DIR/build/arm64-release" --target winemetalgl_core

    GLFW_JAR=${LWJGL_GLFW_JAR:-$(find_lwjgl_natives lwjgl-glfw)}
    SDL_JAR=${LWJGL_SDL_JAR:-$(find_lwjgl_natives lwjgl-sdl)}
    if [ -z "$GLFW_JAR" ] || [ -z "$SDL_JAR" ]; then
        printf 'ERROR: Missing LWJGL natives jar (GLFW=%s SDL=%s). Set LWJGL_GLFW_JAR / LWJGL_SDL_JAR.\n' "$GLFW_JAR" "$SDL_JAR" >&2
        exit 1
    fi
    echo "==> Building Minecraft GLFW & SDL3 glue directly into $NATIVES_DIR"
    LWJGL_GLFW_JAR="$GLFW_JAR" LWJGL_SDL_JAR="$SDL_JAR" \
        "$WMGL_REPO_DIR/Game Specific Patched Files/Minecraft (Java Edition)/install.sh" "$NATIVES_DIR"
fi

echo "==> Building OpenGL.framework interop library"
clang -dynamiclib -arch arm64 -mmacosx-version-min=15.0 -O2 -Wall -Wextra \
    -o "$NATIVES_DIR/libmercury_glinterop.dylib" \
    "$SCRIPT_DIR/src/main/native/glinterop.c" \
    -install_name @loader_path/libmercury_glinterop.dylib \
    -compatibility_version 1.0.0 -current_version 1.0.0

# Verify all 7 dylibs exist, GLFW exports _glfwGetWindowTitle (3.5.0+), and signatures are valid.
for lib in $REQUIRED_LIBS; do
    if [ ! -f "$NATIVES_DIR/$lib" ]; then
        printf 'ERROR: Expected staged library missing: %s\n' "$NATIVES_DIR/$lib" >&2
        exit 1
    fi
done

if ! dyld_info -exports "$NATIVES_DIR/libglfw-real.dylib" | grep -q '_glfwGetWindowTitle'; then
    echo "ERROR: libglfw-real.dylib is missing _glfwGetWindowTitle (needs LWJGL 3.4.1+ / GLFW 3.5.0)." >&2
    exit 1
fi

xattr -dr com.apple.quarantine "$NATIVES_DIR"/*.dylib 2>/dev/null || true
for lib in $REQUIRED_LIBS; do
    codesign --force --sign - "$NATIVES_DIR/$lib" 2>&1 | grep -v "replacing existing signature" || true
    codesign --verify "$NATIVES_DIR/$lib"
done

# Compute deterministic content fingerprint for the runtime cache directory.
FINGERPRINT=$( (cd "$NATIVES_DIR" && shasum -a 256 $REQUIRED_LIBS) | shasum -a 256 | awk '{print substr($1, 1, 16)}' )
printf '%s\n' "$FINGERPRINT" > "$NATIVES_DIR/fingerprint.txt"
echo "==> Native bundle fingerprint: $FINGERPRINT"

# Include LGPL-3.0-or-later and third-party license notices from WineMetalGL.
if [ -f "$WMGL_REPO_DIR/LICENSE" ]; then
    mkdir -p "$STAGE_DIR/META-INF/licenses/winemetalgl"
    cp "$WMGL_REPO_DIR/LICENSE" "$STAGE_DIR/META-INF/licenses/winemetalgl/LICENSE"
    if [ -d "$WMGL_REPO_DIR/LICENSES" ]; then
        cp -R "$WMGL_REPO_DIR/LICENSES" "$STAGE_DIR/META-INF/licenses/winemetalgl/LICENSES"
    fi
fi

echo "==> Packaging $JAR_PATH"
rm -f "$JAR_PATH"
"$JAR" --create --file "$JAR_PATH" --manifest="$MANIFEST_FILE" -C "$STAGE_DIR" .

ls -lh "$JAR_PATH"
echo "==> Done! Drop $JAR_PATH into any Fabric, NeoForge, or Forge instance's mods/ folder."
