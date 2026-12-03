#!/bin/sh
# Builds Photo Mode: sounds and photo-mode.jar.
# Required: Python 3 + numpy, ffmpeg with libvorbis, JDK 17+,
#   GAME_JAR   = a local copy of the game's jar (never redistribute it)
#   LOADER_JAR = EdenModLoader.jar 0.8.0 or newer
# Usage: GAME_JAR=/path/to/AlchemistPG.jar LOADER_JAR=/path/to/EdenModLoader.jar ./build.sh
# Output: pkg/EdenMods/mods/photo-mode/
set -e
cd "$(dirname "$0")"
[ -n "$GAME_JAR" ] && [ -f "$GAME_JAR" ] || { echo "Set GAME_JAR to your local game jar." >&2; exit 1; }
[ -n "$LOADER_JAR" ] && [ -f "$LOADER_JAR" ] || { echo "Set LOADER_JAR to EdenModLoader.jar 0.8.0 or newer." >&2; exit 1; }
MOD=pkg/EdenMods/mods/photo-mode
rm -rf pkg build
mkdir -p "$MOD/sounds" build/tools build/game build/classes build/wav
echo "1/4 sounds"
python3 sound/gen_sounds.py build/wav
for s in shutter beep; do ffmpeg -y -loglevel error -i "build/wav/$s.wav" -c:a libvorbis -q:a 5 "$MOD/sounds/$s.ogg"; done
cp mod.json photomode.properties README.md CREDITS-LICENSE.txt "$MOD/"
mkdir -p "$MOD/fonts" && cp fonts/hud.fnt fonts/hud.png fonts/LICENSE-DejaVu.txt "$MOD/fonts/"     # HUD font (tools/gen_font.py)
echo "2/4 compile"
LIB=tools/lib
ASM="$LIB/asm-9.7.1.jar:$LIB/asm-commons-9.7.1.jar:$LIB/asm-tree-9.7.1.jar"
javac --release 17 -encoding UTF-8 -cp "$ASM" -d build/tools tools/Unclash.java
java -cp "build/tools:$ASM" Unclash "$GAME_JAR" build/game/game-unclashed.jar
javac --release 17 -encoding UTF-8 -Xlint:-options -d build/classes -cp "build/game/game-unclashed.jar:$LOADER_JAR" $(find src -name '*.java')
java -cp "build/tools:$ASM" Unclash --back build/classes
echo "3/4 jar"
mkdir -p build/classes/edenmods-font && cp fonts/hud.fnt fonts/hud.png build/classes/edenmods-font/
jar --create --file "$MOD/photo-mode.jar" -C build/classes .
rm -f build/game/game-unclashed.jar
echo "4/4 check against the real game jar"
javac --release 17 -encoding UTF-8 -cp "$ASM" -d build/tools tools/CheckRefs.java
java -cp "build/tools:$ASM" CheckRefs "$MOD/photo-mode.jar" "$GAME_JAR" "$LOADER_JAR" > build/checkrefs.log || { cat build/checkrefs.log; exit 1; }
tail -2 build/checkrefs.log
echo "Built $MOD"
