#!/bin/bash

# Ensure output directory exists
mkdir -p out

# Find all Java files into a variable
JAVA_FILES=$(find src -type f -name "*.java")

# Compile all source files
javac -d out $JAVA_FILES

# Check if compilation succeeded
if [ $? -eq 0 ]; then
    echo " Build successful! Running Mini-Redis..."
    java -cp out com.miniredis.server.Main
else
    echo "❌ Compilation failed. Check errors above."
fi
