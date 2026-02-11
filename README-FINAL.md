# iPRO² Player - Android TV

Application IPTV complète pour Android TV avec interface Netflix-style.

## 🚀 Comment obtenir l'APK (3 étapes)

### Étape 1: Créer un compte GitHub
1. Allez sur https://github.com/signup
2. Créez un compte gratuit

### Étape 2: Créer un repository
1. Cliquez sur **+** → **New repository**
2. Nom: `iPRO2-Player`
3. Cochez **Public**
4. Cochez **Add a README file**
5. Cliquez **Create repository**

### Étape 3: Uploader le projet
1. Sur votre repo, cliquez **Add file** → **Upload files**
2. Glissez-déposez le dossier `iPRO2-AndroidTV` complet
3. Cliquez **Commit changes**

### Étape 4: Attendre la compilation
1. Allez dans l'onglet **Actions**
2. Le workflow démarre automatiquement
3. Attendez 5-10 minutes (cercle vert = terminé)

### Étape 5: Télécharger l'APK
1. Cliquez sur le workflow terminé
2. En bas, section **Artifacts**
3. Téléchargez `iPRO2-Player-Debug-APK`
4. Décompressez le ZIP → vous avez votre APK !

---

## 📱 Installation sur Android TV

### Méthode 1: ADB (Recommandé)

```bash
# 1. Activez le débogage réseau sur la TV:
#    Paramètres → À propos → Cliquer 7x sur "Numéro de build"
#    Paramètres → Options développeur → Débogage réseau

# 2. Connectez la TV (remplacez par l'IP de votre TV)
adb connect 192.168.1.100:5555

# 3. Installez l'APK
adb install app-debug.apk
```

### Méthode 2: Clé USB
1. Copiez l'APK sur une clé USB
2. Branchez sur la TV
3. Utilisez un gestionnaire de fichiers pour installer

---

## ✨ Fonctionnalités

- ✅ **Xtream Codes API** - Live TV, VOD, Séries
- ✅ **Interface Netflix** - Grille 4 colonnes, posters films
- ✅ **Lecteur ExoPlayer** - Support HLS et MPEG-TS
- ✅ **Playlist M3U** - URL et fichier local
- ✅ **Navigation TV** - Optimisé pour télécommande

---

## 🎨 Interface

| Écran | Description |
|-------|-------------|
| Accueil | Logo + 3 boutons (Xtream, M3U, Paramètres) |
| Connexion | Formulaire URL/Username/Password |
| Dashboard | Onglets Live/VOD/Séries + grille |
| Lecteur | ExoPlayer avec overlay info |

---

## 🎨 Palette de couleurs

- Fond: `#0F0F0F` (noir profond)
- Accent: `#E50914` (rouge Netflix)
- Texte: `#FFFFFF` (blanc)
- Secondaire: `#AAAAAA` (gris)

---

## 📁 Structure du projet

```
iPRO2-AndroidTV/
├── .github/workflows/build-apk.yml  ← Compilation automatique
├── app/src/main/
│   ├── java/com/ipro2/iptv/         ← Code Kotlin
│   └── res/                         ← Layouts XML
├── gradle/wrapper/
├── build.gradle
└── README.md
```

---

## 🔧 Dépannage

### "INSTALL_FAILED_ALREADY_EXISTS"
```bash
adb uninstall com.ipro2.iptv
adb install app-debug.apk
```

### "Parse Error"
- Vérifiez Android 5.0+ sur la TV
- Réessayez le téléchargement

### Workflow ne démarre pas
- Vérifiez que `.github/workflows/build-apk.yml` existe
- Faites un nouveau commit pour déclencher

---

## 📝 Notes

- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 34 (Android 14)
- **Taille APK**: ~15-25 MB
- **Dépendances**: ExoPlayer, Glide, Coroutines

---

## 📄 Licence

Projet iPRO² - Tous droits réservés
