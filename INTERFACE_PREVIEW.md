# iPRO² Player - Aperçu de l'Interface

## Écrans Principaux

### 1. Écran d'Accueil (MainActivity)
```
+----------------------------------------------------------+
|                                                          |
|                    [LOGO iPRO²]                          |
|                                                          |
|              "Votre solution IPTV ultime"                |
|                                                          |
|         +------------------------------+                 |
|         |   Connexion Xtream Codes     |                 |
|         +------------------------------+                 |
|                                                          |
|         +------------------------------+                 |
|         |      Playlist M3U            |                 |
|         +------------------------------+                 |
|                                                          |
|         +------------------------------+                 |
|         |      Paramètres              |                 |
|         +------------------------------+                 |
|                                                          |
|                    v2.0.0                                |
+----------------------------------------------------------+
```

### 2. Connexion Xtream (XtreamActivity)
```
+----------------------------------------------------------+
|                                                          |
|                    [ICON]                                |
|                                                          |
|              Connexion Xtream Codes                      |
|         Entrez vos identifiants IPTV                     |
|                                                          |
|         +------------------------------------+           |
|         | URL Serveur (http://...)           |           |
|         +------------------------------------+           |
|                                                          |
|         +------------------------------------+           |
|         | Nom d'utilisateur                  |           |
|         +------------------------------------+           |
|                                                          |
|         +------------------------------------+           |
|         | Mot de passe                       |           |
|         +------------------------------------+           |
|                                                          |
|         +----------------+    +----------------+         |
|         |    Retour      |    |   Connecter    |         |
|         +----------------+    +----------------+         |
|                                                          |
+----------------------------------------------------------+
```

### 3. Tableau de Bord (DashboardActivity) - Style Netflix
```
+----------------------------------------------------------+
|  iPRO²    Bienvenue, user    [Recherche] [Paramètres]   |
+----------------------------------------------------------+
|                                                          |
|  [Tout] [Sports] [News] [Movies] [Documentaires] ...     |
|                                                          |
+----------------------------------------------------------+
|                                                          |
|  [LIVE]  [VOD]  [SÉRIES]                                |
|                                                          |
+----------------------------------------------------------+
|                                                          |
|  DIRECT                                                  |
|  +------+ +------+ +------+ +------+ +------+           |
|  | TF1  | |France| | M6   | |ARTE  | |C8    |           |
|  | LOGO | |  2   | | LOGO | | LOGO | | LOGO |           |
|  +------+ +------+ +------+ +------+ +------+           |
|                                                          |
|  +------+ +------+ +------+ +------+ +------+           |
|  |W9    | |TMC   | |TFX   | |NRJ12 | |L'Equi|           |
|  | LOGO | | LOGO | | LOGO | | LOGO | |pe 21 |           |
|  +------+ +------+ +------+ +------+ +------+           |
|                                                          |
+----------------------------------------------------------+
```

### 4. Interface VOD (Films)
```
+----------------------------------------------------------+
|  iPRO²    Bienvenue, user    [Recherche] [Paramètres]   |
+----------------------------------------------------------+
|                                                          |
|  [LIVE]  [VOD]  [SÉRIES]                                |
|                                                          |
+----------------------------------------------------------+
|                                                          |
|  FILMS                                                   |
|  +------+ +------+ +------+ +------+                    |
|  |      | |      | |      | |      |                    |
|  |POSTER| |POSTER| |POSTER| |POSTER|                    |
|  |      | |      | |      | |      |                    |
|  +------+ +------+ +------+ +------+                    |
|  Titre 1  Titre 2  Titre 3  Titre 4                     |
|  2023 ⭐ 8.5                                          |
|                                                          |
|  +------+ +------+ +------+ +------+                    |
|  |      | |      | |      | |      |                    |
|  |POSTER| |POSTER| |POSTER| |POSTER|                    |
|  |      | |      | |      | |      |                    |
|  +------+ +------+ +------+ +------+                    |
|  Titre 5  Titre 6  Titre 7  Titre 8                     |
|                                                          |
+----------------------------------------------------------+
```

### 5. Lecteur Vidéo (PlayerActivity)
```
+----------------------------------------------------------+
|                                                          |
|  +----------------------------------------------------+  |
|  |                                                    |  |
|  |                                                    |  |
|  |              [LECTEUR EXOPLAYER]                   |  |
|  |                                                    |  |
|  |                                                    |  |
|  |                                                    |  |
|  +----------------------------------------------------+  |
|                                                          |
|  [===================PROGRESS BAR====================]  |
|                                                          |
+----------------------------------------------------------+
|  [LOGO]  Nom de la chaîne                    14:32      |
|          Direct                                          |
+----------------------------------------------------------+
```

### 6. Playlist M3U (M3UActivity)
```
+----------------------------------------------------------+
|                                                          |
|                    [ICON M3U]                            |
|                                                          |
|                  Playlist M3U                            |
|         Entrez l'URL de votre playlist                   |
|                                                          |
|         +------------------------------------+           |
|         | URL M3U (http://...)               |           |
|         +------------------------------------+           |
|                                                          |
|         +----------------+    +----------------+         |
|         |  Parcourir     |    |   Charger      |         |
|         +----------------+    +----------------+         |
|                                                          |
|         +------------------------------------+           |
|         |            Retour                  |           |
|         +------------------------------------+           |
|                                                          |
+----------------------------------------------------------+
```

## Palette de Couleurs

| Élément | Couleur | Code HEX |
|---------|---------|----------|
| Fond principal | Noir profond | #0F0F0F |
| Fond secondaire | Gris foncé | #1A1A1A |
| Accent principal | Rouge Netflix | #E50914 |
| Texte principal | Blanc | #FFFFFF |
| Texte secondaire | Gris clair | #AAAAAA |
| Bordure | Gris moyen | #333333 |
| Focus/Selection | Rouge transparent | #33E50914 |

## Navigation TV

```
+----------------------------------------------------------+
|                                                          |
|   Flèches directionnelles : Navigation entre éléments   |
|                                                          |
|   Bouton OK/Enter         : Sélectionner un élément      |
|                                                          |
|   Bouton Retour           : Retour à l'écran précédent   |
|                                                          |
|   Bouton Accueil          : Retour à l'écran d'accueil   |
|                                                          |
+----------------------------------------------------------+
```

## Comportement du Focus

1. **Survol (Hover)**: Élément agrandi à 105%
2. **Sélection**: Bordure rouge (#E50914) de 3px
3. **Actif**: Fond rouge transparent (#33E50914)

## Caractéristiques Techniques

- **Grille Live TV**: 4 colonnes
- **Grille VOD**: 4 colonnes, posters 2:3
- **Animations**: 150ms ease-out
- **Polices**: Système Android (Roboto)
- **Icônes**: Material Design + Vector Drawables
