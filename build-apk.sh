#!/bin/bash

# Script de compilation iPRO2 Player APK
# Usage: ./build-apk.sh

set -e

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}=== iPRO2 Player - Build Script ===${NC}"
echo ""

# Vérifier Java
if ! command -v java &> /dev/null; then
    echo -e "${RED}Java n'est pas installé. Installation...${NC}"
    # Instructions selon l'OS
    if [[ "$OSTYPE" == "linux-gnu"* ]]; then
        echo "sudo apt-get install openjdk-17-jdk"
    elif [[ "$OSTYPE" == "darwin"* ]]; then
        echo "brew install openjdk@17"
    fi
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
echo -e "${GREEN}✓ Java trouvé: $JAVA_VERSION${NC}"

# Créer répertoire pour les outils
mkdir -p ~/.ipro2-build
cd ~/.ipro2-build

# Télécharger Android SDK Command Line Tools
if [ ! -d "android-sdk" ]; then
    echo -e "${YELLOW}Téléchargement Android SDK...${NC}"
    
    # URL officiel Google
    SDK_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
    
    if command -v wget &> /dev/null; then
        wget -q --show-progress "$SDK_URL" -O cmdline-tools.zip
    elif command -v curl &> /dev/null; then
        curl -L -o cmdline-tools.zip "$SDK_URL"
    else
        echo -e "${RED}wget ou curl requis${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✓ SDK téléchargé${NC}"
    
    # Extraire
    unzip -q cmdline-tools.zip
    mkdir -p android-sdk/cmdline-tools/latest
    mv cmdline-tools/* android-sdk/cmdline-tools/latest/ 2>/dev/null || true
    rm -rf cmdline-tools cmdline-tools.zip
fi

# Configurer variables d'environnement
export ANDROID_SDK_ROOT="$HOME/.ipro2-build/android-sdk"
export PATH="$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$PATH"

# Accepter licences
echo -e "${YELLOW}Acceptation des licences...${NC}"
yes | sdkmanager --licenses > /dev/null 2>&1 || true

# Installer composants nécessaires
echo -e "${YELLOW}Installation des composants SDK...${NC}"
sdkmanager "platforms;android-34" "build-tools;34.0.0" "platform-tools" > /dev/null 2>&1

echo -e "${GREEN}✓ SDK configuré${NC}"

# Télécharger Gradle
if [ ! -d "gradle-8.2" ]; then
    echo -e "${YELLOW}Téléchargement Gradle...${NC}"
    GRADLE_URL="https://services.gradle.org/distributions/gradle-8.2-bin.zip"
    
    if command -v wget &> /dev/null; then
        wget -q --show-progress "$GRADLE_URL" -O gradle.zip
    else
        curl -L -o gradle.zip "$GRADLE_URL"
    fi
    
    unzip -q gradle.zip
    rm gradle.zip
    echo -e "${GREEN}✓ Gradle téléchargé${NC}"
fi

export PATH="$HOME/.ipro2-build/gradle-8.2/bin:$PATH"

# Aller dans le projet
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

echo ""
echo -e "${GREEN}=== Compilation du projet ===${NC}"
echo ""

# Compiler l'APK
./gradlew assembleDebug

# Vérifier que l'APK a été créé
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"

if [ -f "$APK_PATH" ]; then
    echo ""
    echo -e "${GREEN}=== Compilation réussie! ===${NC}"
    echo ""
    echo -e "APK généré: ${YELLOW}$PROJECT_DIR/$APK_PATH${NC}"
    echo ""
    echo "Taille: $(du -h "$APK_PATH" | cut -f1)"
    echo ""
    echo "Pour installer sur votre TV:"
    echo "  1. Activez le mode développeur sur la TV"
    echo "  2. Activez 'Débogage USB' ou 'Débogage réseau'"
    echo "  3. Connectez-vous: adb connect <IP_TV>"
    echo "  4. Installez: adb install $APK_PATH"
    echo ""
    # Copier dans un emplacement facile d'accès
    cp "$APK_PATH" "$PROJECT_DIR/iPRO2-Player.apk"
    echo -e "${GREEN}APK copié: $PROJECT_DIR/iPRO2-Player.apk${NC}"
else
    echo -e "${RED}Erreur: APK non trouvé${NC}"
    exit 1
fi
