#!/bin/bash

echo "🔧 Nothing Launcher - Build & Fix Script"
echo "========================================"
echo ""

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

echo "Step 1: Removing duplicate .webp icon files..."
find app/src/main/res/mipmap-*/ic_launcher*.webp -type f -delete 2>/dev/null || true
echo "✅ Done"
echo ""

echo "Step 2: Cleaning build..."
./gradlew clean
echo "✅ Done"
echo ""

echo "Step 3: Building APK..."
./gradlew assembleDebug
echo ""

if [ $? -eq 0 ]; then
    echo "✅ BUILD SUCCESSFUL!"
    echo ""
    echo "Next steps:"
    echo "  adb install -r app/build/outputs/apk/debug/app-debug.apk"
    echo "  adb logcat -s NothingLauncher:D"
else
    echo "❌ BUILD FAILED - Check output above"
    exit 1
fi
