# iPRO2 Player - Obtenir l'APK

## 🚀 Méthodes pour obtenir l'APK

### Méthode 1: Script Python Automatique (Recommandé)

```bash
cd iPRO2-AndroidTV
python3 generate-apk.py
```

Ce script va automatiquement:
1. Télécharger Android SDK
2. Télécharger Gradle  
3. Compiler le projet
4. Générer `iPRO2-Player.apk`

---

### Méthode 2: Android Studio (Le Plus Simple)

1. **Télécharger** [Android Studio](https://developer.android.com/studio)

2. **Ouvrir le projet**:
   ```
   File → Open → Sélectionner le dossier iPRO2-AndroidTV
   ```

3. **Attendre la synchronisation** (barre de progression en bas)

4. **Compiler**:
   ```
   Build → Make Project  (ou Ctrl+F9)
   ```

5. **Récupérer l'APK**:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

---

### Méthode 3: GitHub Actions (Automatique)

1. **Créer un compte GitHub** (gratuit)

2. **Uploader le projet**:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/VOTRE_USER/iPRO2-Player.git
   git push -u origin main
   ```

3. **GitHub compilera automatiquement** l'APK

4. **Télécharger l'APK** depuis l'onglet "Actions"

---

## 📱 Installation sur Android TV

### Via ADB (Recommandé)

```bash
# Activer débogage réseau sur la TV d'abord
adb connect 192.168.1.XXX:5555
adb install iPRO2-Player.apk
```

### Via USB

1. Copier `iPRO2-Player.apk` sur clé USB
2. Brancher sur la TV
3. Installer avec gestionnaire de fichiers

---

## 🔧 Dépannage

**"INSTALL_FAILED_ALREADY_EXISTS"**
```bash
adb uninstall com.ipro2.iptv
adb install iPRO2-Player.apk
```

**"Parse Error"**
- Vérifier Android 5.0+ sur la TV
- Réessayer compilation

---

## 💡 Conseil

**Android Studio est la méthode la plus fiable** sur PC Windows/Mac/Linux.
