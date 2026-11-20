#!/bin/bash
set -e

echo "=========================================="
echo "  Building Native macOS App: Black Jack   "
echo "=========================================="

# Locate Java binaries
if [ -z "$JAVA_HOME" ]; then
    if [ -d "/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home" ]; then
        JAVA_HOME="/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home"
    else
        JAVA_HOME=$(/usr/libexec/java_home 2>/dev/null || echo "")
    fi
fi

if [ -n "$JAVA_HOME" ]; then
    JAVAC="$JAVA_HOME/bin/javac"
    JAR="$JAVA_HOME/bin/jar"
    JPACKAGE="$JAVA_HOME/bin/jpackage"
    JAVA="$JAVA_HOME/bin/java"
else
    JAVAC="javac"
    JAR="jar"
    JPACKAGE="jpackage"
    JAVA="java"
fi

echo "Using Java from: $JAVA_HOME"

# Clean target directories
mkdir -p target/classes target/input dist

# 1. Compile Java sources
echo "[1/5] Compiling Java classes with -Xlint:all..."
$JAVAC -Xlint:all -d target/classes $(find src/main/java -name "*.java")

# 2. Generate custom high-res app icon
echo "[2/5] Generating luxury casino icons..."
$JAVA scripts/GenerateIcon.java
if command -v iconutil >/dev/null 2>&1; then
    iconutil -c icns target/BlackJack.iconset -o target/BlackJack.icns
fi

# Copy icon into classes for runtime frame & taskbar
if [ -f src/main/resources/icon.png ]; then
    cp src/main/resources/icon.png target/classes/icon.png
fi

# 3. Package JAR
echo "[3/5] Packaging standalone JAR..."
$JAR cfe target/input/Blackjack.jar blackjack.Main -C target/classes .
cp target/input/Blackjack.jar target/Blackjack.jar

# 4. Run jpackage to create native .app bundle
echo "[4/5] Running jpackage to produce self-contained native macOS app..."
TEMP_DIST="/tmp/blackjack_jpackage_$$"
mkdir -p "$TEMP_DIST"

$JPACKAGE \
  --type app-image \
  --dest "$TEMP_DIST" \
  --input target/input \
  --name "Black Jack" \
  --main-jar Blackjack.jar \
  --main-class blackjack.Main \
  --icon target/BlackJack.icns \
  --mac-package-name "Black Jack" \
  --mac-package-identifier com.blackjack.game \
  --app-version 1.0.0

rm -rf "dist/Black Jack.app"
cp -R "$TEMP_DIST/Black Jack.app" dist/
rm -rf "$TEMP_DIST"

# 5. Create Distributable ZIP
echo "[5/5] Compressing native app for distribution..."
cd dist
rm -f BlackJack-macOS.zip
zip -q -r BlackJack-macOS.zip "Black Jack.app"
cd ..

echo "=========================================="
echo "  SUCCESS! Native Mac App is Ready:       "
echo "  - App Bundle : dist/Black Jack.app      "
echo "  - Dist Zip   : dist/BlackJack-macOS.zip "
echo "=========================================="

