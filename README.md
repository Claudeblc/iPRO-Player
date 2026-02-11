# iPRO² Player - Android TV

Application IPTV pour Android TV avec support Xtream Codes API et playlists M3U.

## Fonctionnalités

- **Xtream Codes API**
  - Connexion avec URL, username et password
  - Lecture des chaînes Live TV
  - Lecture des films VOD avec interface Netflix-style
  - Lecture des séries avec saisons et épisodes
  - Recherche de contenu

- **Playlist M3U**
  - Chargement par URL
  - Chargement depuis fichier local
  - Parsing automatique des chaînes

- **Lecteur Vidéo**
  - ExoPlayer intégré
  - Support HLS et MPEG-TS
  - Contrôles TV optimisés
  - Affichage des informations chaîne/film

## Architecture

```
app/src/main/
├── java/com/ipro2/iptv/
│   ├── MainActivity.kt              # Écran d'accueil
│   ├── XtreamActivity.kt            # Connexion Xtream
│   ├── DashboardActivity.kt         # Tableau de bord
│   ├── PlayerActivity.kt            # Lecteur vidéo
│   ├── M3UActivity.kt               # Chargement M3U
│   ├── M3UDashboardActivity.kt      # Dashboard M3U
│   ├── SeriesDetailActivity.kt      # Détail série
│   ├── SettingsActivity.kt          # Paramètres
│   ├── models/                      # Modèles de données
│   └── adapters/                    # Adapters RecyclerView
└── res/
    ├── layout/                      # Fichiers XML de layout
    └── drawable/                    # Ressources graphiques
```

## Prérequis

- Android Studio Hedgehog (2023.1.1) ou supérieur
- SDK Android 34
- Min SDK 21 (Android 5.0)

## Compilation

1. Ouvrir le projet dans Android Studio
2. Synchroniser les dépendances Gradle
3. Compiler avec `Build > Make Project`
4. Déployer sur Android TV avec `Run > Run 'app'`

## Installation sur Android TV

### Méthode 1: ADB
```bash
adb connect <TV_IP_ADDRESS>
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Méthode 2: USB
1. Copier l'APK sur une clé USB
2. Brancher la clé sur la TV
3. Utiliser un gestionnaire de fichiers pour installer

## Navigation TV

- **Flèches directionnelles** : Navigation
- **Bouton OK/Enter** : Sélection
- **Bouton Retour** : Retour/←
- **Bouton Accueil** : Retour à l'accueil

## Interface

L'interface est inspirée de Netflix avec :
- Fond sombre (#0F0F0F)
- Accent rouge (#E50914)
- Grille de contenu 4 colonnes
- Navigation par onglets (Live/VOD/Séries)
- Focus visuel sur les éléments sélectionnés

## Licence

Projet iPRO² - Tous droits réservés
