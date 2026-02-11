# Compiler iPRO2 Player APK

## Méthode 1: Compilation Automatique (Recommandée)

### Prérequis
- Java 17 ou supérieur
- 2GB d'espace disque libre
- Connexion Internet

### Étapes

1. **Ouvrir un terminal** dans le dossier du projet:
```bash
cd iPRO2-AndroidTV
```

2. **Lancer le script de compilation**:
```bash
./build-apk.sh
```

Le script va automatiquement:
- Télécharger Android SDK
- Télécharger Gradle
- Compiler le projet
- Générer l'APK

3. **Récupérer l'APK**:
Le fichier `iPRO2-Player.apk` sera créé dans le dossier du projet.

---

## Méthode 2: Android Studio (Plus Simple)

### Prérequis
- [Android Studio Hedgehog (2023.1.1)](https://developer.android.com/studio) ou supérieur

### Étapes

1. **Télécharger et installer Android Studio**:
   - Windows/Mac: https://developer.android.com/studio
   - Linux: `sudo snap install android-studio --classic`

2. **Ouvrir le projet**:
   - File → Open → Sélectionner le dossier `iPRO2-AndroidTV`
   - Attendre la synchronisation Gradle (barre de progression en bas)

3. **Compiler**:
   - Build → Make Project (Ctrl+F9)
   - Ou cliquer sur l'icône marteau 🔨

4. **Récupérer l'APK**:
   - L'APK se trouve dans: `app/build/outputs/apk/debug/app-debug.apk`
   - Copier le fichier sur une clé USB

---

## Méthode 3: Ligne de Commande (Avancé)

### Linux/macOS

```bash
# 1. Installer Java 17
sudo apt-get install openjdk-17-jdk  # Ubuntu/Debian
brew install openjdk@17               # macOS

# 2. Télécharger Android SDK
mkdir -p ~/Android/Sdk
cd ~/Android/Sdk
wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip commandlinetools-linux-11076708_latest.zip
mkdir -p cmdline-tools/latest
mv cmdline-tools/* cmdline-tools/latest/ 2>/dev/null || true

# 3. Configurer variables
export ANDROID_SDK_ROOT=~/Android/Sdk
export PATH=$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$PATH

# 4. Accepter licences
yes | sdkmanager --licenses

# 5. Installer composants
sdkmanager "platforms;android-34" "build-tools;34.0.0"

# 6. Télécharger Gradle
wget https://services.gradle.org/distributions/gradle-8.2-bin.zip
unzip gradle-8.2-bin.zip
export PATH=$PWD/gradle-8.2/bin:$PATH

# 7. Compiler
cd /chemin/vers/iPRO2-AndroidTV
gradle assembleDebug

# 8. Récupérer l'APK
cp app/build/outputs/apk/debug/app-debug.apk ~/iPRO2-Player.apk
```

### Windows

```powershell
# 1. Installer Java 17 depuis https://adoptium.net/

# 2. Télécharger Android SDK
# https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip

# 3. Extraire dans C:\Android\Sdk

# 4. Configurer variables d'environnement:
# ANDROID_SDK_ROOT = C:\Android\Sdk
# PATH += %ANDROID_SDK_ROOT%\cmdline-tools\latest\bin

# 5. Accepter licences
sdkmanager.bat --licenses

# 6. Installer composants
sdkmanager.bat "platforms;android-34" "build-tools;34.0.0"

# 7. Télécharger Gradle
# https://services.gradle.org/distributions/gradle-8.2-bin.zip

# 8. Compiler
gradlew.bat assembleDebug
```

---

## Installation sur Android TV

### Méthode A: ADB (Recommandée)

1. **Activer le débogage sur la TV**:
   - Paramètres → À propos → Cliquer 7 fois sur "Numéro de build"
   - Paramètres → Options développeur → Activer "Débogage USB" ou "Débogage réseau"

2. **Connecter la TV**:
```bash
# Par USB
adb devices

# Par réseau (remplacer par l'IP de votre TV)
adb connect 192.168.1.100:5555
```

3. **Installer l'APK**:
```bash
adb install iPRO2-Player.apk
```

### Méthode B: Clé USB

1. Copier `iPRO2-Player.apk` sur une clé USB
2. Brancher la clé sur la TV
3. Utiliser un gestionnaire de fichiers (FX File Explorer, X-Plore)
4. Cliquer sur l'APK pour installer

### Méthode C: Send Files to TV (App)

1. Installer l'app "Send Files to TV" sur votre téléphone et TV
2. Sélectionner l'APK sur le téléphone
3. Envoyer vers la TV
4. Installer depuis la TV

---

## Dépannage

### Erreur "INSTALL_FAILED_ALREADY_EXISTS"
```bash
adb uninstall com.ipro2.iptv
adb install iPRO2-Player.apk
```

### Erreur "INSTALL_FAILED_UPDATE_INCOMPATIBLE"
```bash
adb shell pm uninstall -k --user 0 com.ipro2.iptv
adb install iPRO2-Player.apk
```

### Erreur "Parse Error"
- Vérifier que l'APK n'est pas corrompu
- Réessayer la compilation
- Vérifier la version Android de la TV (min SDK 21)

---

## Taille de l'APK

L'APK final fait environ **15-25 MB** selon les optimisations.

---

## Support

Pour toute question, consultez:
- README.md pour la documentation
- INTERFACE_PREVIEW.md pour l'aperçu UI
