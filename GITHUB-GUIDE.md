# Guide GitHub - iPRO2 Player APK

## 🎯 Objectif
Compiler automatiquement l'APK via GitHub Actions et le télécharger.

---

## 📋 Étapes

### 1. Créer un compte GitHub
- Allez sur https://github.com/signup
- Créez un compte (gratuit)

### 2. Créer un nouveau repository

1. Cliquez sur le **+** en haut à droite → **New repository**
2. Nom du repo : `iPRO2-Player`
3. Cochez **Public** (ou Private si vous préférez)
4. Cochez **Add a README file**
5. Cliquez **Create repository**

### 3. Uploader le projet

#### Option A: Via le site web (Simple)

1. Sur votre repo GitHub, cliquez sur **Add file** → **Upload files**
2. Glissez-déposez le dossier `iPRO2-AndroidTV` complet
3. Cliquez **Commit changes**

#### Option B: Via ligne de commande (Avancé)

```bash
# Sur votre ordinateur
cd iPRO2-AndroidTV
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/VOTRE_USERNAME/iPRO2-Player.git
git push -u origin main
```

### 4. Lancer la compilation

1. Allez dans l'onglet **Actions** de votre repo
2. Vous verrez le workflow "Build iPRO2 Player APK"
3. Cliquez dessus, puis cliquez **Run workflow** → **Run workflow**
4. Attendez 5-10 minutes

### 5. Télécharger l'APK

1. Une fois terminé, allez dans **Actions**
2. Cliquez sur le workflow qui vient de finir
3. En bas, vous verrez **Artifacts**
4. Téléchargez `iPRO2-Player-Debug-APK`
5. Le fichier ZIP contient votre APK !

### 6. Alternative: Release automatique

Le workflow crée aussi une **Release** avec l'APK:
1. Allez dans l'onglet **Releases** (à droite)
2. Cliquez sur la dernière release
3. Téléchargez l'APK directement

---

## 📱 Installation sur Android TV

### Via ADB (Recommandé)

```bash
# 1. Activez le débogage réseau sur votre TV:
#    Paramètres → À propos → Cliquer 7x sur "Numéro de build"
#    Paramètres → Options développeur → Débogage réseau

# 2. Connectez votre TV
adb connect 192.168.1.XXX:5555

# 3. Installez l'APK
adb install iPRO2-Player.apk
```

### Via USB

1. Copiez l'APK sur une clé USB
2. Branchez sur la TV
3. Utilisez un gestionnaire de fichiers pour installer

---

## 🔧 Dépannage

### "Workflow not running"
- Vérifiez que le fichier `.github/workflows/build-apk.yml` existe
- Poussez un nouveau commit pour déclencher le workflow

### "Build failed"
- Cliquez sur le workflow rouge
- Vérifiez les logs d'erreur
- Le problème est généralement une dépendance manquante

### "INSTALL_FAILED_ALREADY_EXISTS"
```bash
adb uninstall com.ipro2.iptv
adb install iPRO2-Player.apk
```

---

## 📁 Structure des fichiers à uploader

```
iPRO2-AndroidTV/
├── .github/
│   └── workflows/
│       └── build-apk.yml    ← IMPORTANT
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/
│           │   └── com/ipro2/iptv/
│           │       ├── MainActivity.kt
│           │       ├── XtreamActivity.kt
│           │       ├── DashboardActivity.kt
│           │       ├── PlayerActivity.kt
│           │       ├── M3UActivity.kt
│           │       ├── M3UDashboardActivity.kt
│           │       ├── SeriesDetailActivity.kt
│           │       ├── SettingsActivity.kt
│           │       ├── models/
│           │       │   ├── Channel.kt
│           │       │   ├── Movie.kt
│           │       │   ├── Series.kt
│           │       │   └── Category.kt
│           │       └── adapters/
│           │           ├── ChannelAdapter.kt
│           │           ├── MovieAdapter.kt
│           │           ├── SeriesAdapter.kt
│           │           └── CategoryAdapter.kt
│           └── res/
│               ├── layout/
│               │   ├── activity_main.xml
│               │   ├── activity_xtream.xml
│               │   ├── activity_dashboard.xml
│               │   ├── activity_player.xml
│               │   ├── activity_m3u.xml
│               │   ├── activity_settings.xml
│               │   ├── activity_series_detail.xml
│               │   ├── item_channel.xml
│               │   ├── item_movie.xml
│               │   ├── item_series.xml
│               │   └── item_category.xml
│               ├── drawable/
│               │   ├── bg_*.xml
│               │   └── ic_*.xml
│               └── values/
│                   ├── colors.xml
│                   ├── strings.xml
│                   └── styles.xml
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
└── README.md
```

---

## ✅ Vérification

Après l'upload, votre repo GitHub doit contenir:
- [ ] Dossier `.github/workflows/build-apk.yml`
- [ ] Dossier `app/` avec tout le code
- [ ] Fichiers Gradle (`build.gradle`, `settings.gradle`, etc.)

---

## 🎉 Résultat

Après 5-10 minutes, vous aurez:
- ✅ Un APK debug prêt à installer
- ✅ Une release GitHub avec l'APK
- ✅ Compilation automatique à chaque mise à jour

---

## 💡 Conseil

Gardez votre repo **Public** pour que le workflow Actions soit gratuit. Si vous le mettez Private, vous aurez des limites sur les minutes de build.
