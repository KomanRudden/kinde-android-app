#!/bin/bash

echo "🔨 Building Kinde SDK..."
cd ../kinde-sdk-android
if ./gradlew :sdk:assembleDebug; then
    echo "✅ SDK build successful"
else
    echo "❌ SDK build failed"
    exit 1
fi

echo "📦 Copying SDK to app..."
if cp sdk/build/outputs/aar/sdk-debug.aar ../android-app/app/libs/kinde-sdk-debug.aar; then
    echo "✅ SDK copied successfully"
else
    echo "❌ Failed to copy SDK"
    exit 1
fi

echo "🔨 Building Android app..."
cd ../android-app
if ./gradlew assembleDebug; then
    echo "✅ App build successful"
else
    echo "❌ App build failed"
    exit 1
fi

echo "📱 Installing app..."
if ./gradlew installDebug; then
    echo "✅ App installed successfully"
else
    echo "❌ App installation failed"
    exit 1
fi

echo "🎉 Done! App updated with latest SDK changes."