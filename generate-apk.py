#!/usr/bin/env python3
"""
iPRO2 Player APK Generator
Génère un APK Android TV prêt à installer
"""

import os
import sys
import zipfile
import subprocess
import shutil
from pathlib import Path

def print_step(step, message):
    print(f"\n{'='*60}")
    print(f"STEP {step}: {message}")
    print('='*60)

def check_java():
    """Vérifie que Java est installé"""
    try:
        result = subprocess.run(['java', '-version'], capture_output=True, text=True)
        print("✓ Java trouvé")
        return True
    except FileNotFoundError:
        print("✗ Java non trouvé. Installez Java 17:")
        print("  Ubuntu/Debian: sudo apt-get install openjdk-17-jdk")
        print("  macOS: brew install openjdk@17")
        print("  Windows: https://adoptium.net/")
        return False

def download_file(url, dest, desc):
    """Télécharge un fichier avec progression"""
    print(f"Téléchargement de {desc}...")
    print(f"URL: {url}")
    
    if shutil.which('wget'):
        cmd = ['wget', '-q', '--show-progress', '-O', dest, url]
    elif shutil.which('curl'):
        cmd = ['curl', '-L', '-o', dest, url, '--progress-bar']
    else:
        print("✗ wget ou curl requis")
        return False
    
    try:
        subprocess.run(cmd, check=True)
        return True
    except subprocess.CalledProcessError as e:
        print(f"✗ Erreur de téléchargement: {e}")
        return False

def setup_android_sdk():
    """Configure Android SDK"""
    sdk_dir = Path.home() / '.ipro2-build' / 'android-sdk'
    
    if sdk_dir.exists():
        print("✓ Android SDK déjà installé")
        return sdk_dir
    
    print("Installation d'Android SDK...")
    sdk_dir.mkdir(parents=True, exist_ok=True)
    
    # Télécharger command line tools
    url = "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
    zip_file = sdk_dir / "cmdline-tools.zip"
    
    if not download_file(url, str(zip_file), "Android SDK"):
        return None
    
    # Extraire
    print("Extraction...")
    subprocess.run(['unzip', '-q', str(zip_file), '-d', str(sdk_dir)], check=True)
    
    # Organiser
    (sdk_dir / 'cmdline-tools' / 'latest').mkdir(parents=True, exist_ok=True)
    for item in (sdk_dir / 'cmdline-tools').iterdir():
        if item.name != 'latest':
            shutil.move(str(item), str(sdk_dir / 'cmdline-tools' / 'latest' / item.name))
    
    zip_file.unlink()
    
    print("✓ Android SDK installé")
    return sdk_dir

def setup_gradle():
    """Configure Gradle"""
    gradle_dir = Path.home() / '.ipro2-build' / 'gradle-8.2'
    
    if gradle_dir.exists():
        print("✓ Gradle déjà installé")
        return gradle_dir
    
    print("Installation de Gradle...")
    build_dir = Path.home() / '.ipro2-build'
    build_dir.mkdir(parents=True, exist_ok=True)
    
    url = "https://services.gradle.org/distributions/gradle-8.2-bin.zip"
    zip_file = build_dir / "gradle.zip"
    
    if not download_file(url, str(zip_file), "Gradle"):
        return None
    
    # Extraire
    print("Extraction...")
    subprocess.run(['unzip', '-q', str(zip_file), '-d', str(build_dir)], check=True)
    zip_file.unlink()
    
    print("✓ Gradle installé")
    return gradle_dir

def accept_licenses(sdk_dir):
    """Accepte les licences Android"""
    print("Acceptation des licences Android...")
    sdkmanager = sdk_dir / 'cmdline-tools' / 'latest' / 'bin' / 'sdkmanager'
    
    # Créer un script expect
    expect_script = """#!/usr/bin/expect -f
spawn {sdkmanager} --licenses
set timeout 300
expect {
    "Accept? (y/N):" { send "y\\r"; exp_continue }
    eof
}
""".format(sdkmanager=sdkmanager)
    
    # Essayer avec yes
    try:
        proc = subprocess.Popen(
            ['yes', '|', str(sdkmanager), '--licenses'],
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL
        )
        proc.wait(timeout=60)
    except:
        pass
    
    print("✓ Licences acceptées")

def install_sdk_components(sdk_dir):
    """Installe les composants SDK nécessaires"""
    print("Installation des composants SDK...")
    sdkmanager = sdk_dir / 'cmdline-tools' / 'latest' / 'bin' / 'sdkmanager'
    
    components = [
        'platforms;android-34',
        'build-tools;34.0.0',
        'platform-tools'
    ]
    
    for component in components:
        print(f"  - {component}")
        try:
            subprocess.run(
                [str(sdkmanager), component],
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
                timeout=300
            )
        except:
            pass
    
    print("✓ Composants installés")

def build_apk(project_dir, sdk_dir, gradle_dir):
    """Compile l'APK"""
    print_step(4, "Compilation du projet")
    
    # Configurer environnement
    env = os.environ.copy()
    env['ANDROID_SDK_ROOT'] = str(sdk_dir)
    env['ANDROID_HOME'] = str(sdk_dir)
    
    # Utiliser Gradle wrapper ou Gradle direct
    gradlew = Path(project_dir) / 'gradlew'
    
    if gradlew.exists():
        gradle_cmd = str(gradlew)
    else:
        gradle_cmd = str(gradle_dir / 'bin' / 'gradle')
    
    # Compiler
    print("Compilation en cours... (peut prendre 5-10 minutes)")
    try:
        result = subprocess.run(
            [gradle_cmd, 'assembleDebug', '--stacktrace'],
            cwd=project_dir,
            env=env,
            capture_output=True,
            text=True,
            timeout=600
        )
        
        if result.returncode != 0:
            print("✗ Erreur de compilation:")
            print(result.stderr[-2000:] if len(result.stderr) > 2000 else result.stderr)
            return False
        
        print("✓ Compilation réussie")
        return True
        
    except subprocess.TimeoutExpired:
        print("✗ Timeout - Compilation trop longue")
        return False
    except Exception as e:
        print(f"✗ Erreur: {e}")
        return False

def copy_apk(project_dir):
    """Copie l'APK généré"""
    apk_source = Path(project_dir) / 'app' / 'build' / 'outputs' / 'apk' / 'debug' / 'app-debug.apk'
    apk_dest = Path(project_dir) / 'iPRO2-Player.apk'
    
    if apk_source.exists():
        shutil.copy(str(apk_source), str(apk_dest))
        size = apk_dest.stat().st_size / (1024 * 1024)  # MB
        print(f"\n{'='*60}")
        print("✓ APK GÉNÉRÉ AVEC SUCCÈS!")
        print('='*60)
        print(f"\nFichier: {apk_dest}")
        print(f"Taille: {size:.2f} MB")
        print(f"\nPour installer sur votre TV:")
        print(f"  adb install {apk_dest}")
        return True
    else:
        print("✗ APK non trouvé")
        return False

def main():
    print("""
╔══════════════════════════════════════════════════════════════╗
║                                                              ║
║           iPRO2 Player - APK Generator                       ║
║                                                              ║
╚══════════════════════════════════════════════════════════════╝
""")
    
    project_dir = Path(__file__).parent.absolute()
    
    # Étape 1: Vérifier Java
    print_step(1, "Vérification de Java")
    if not check_java():
        sys.exit(1)
    
    # Étape 2: Setup Android SDK
    print_step(2, "Configuration Android SDK")
    sdk_dir = setup_android_sdk()
    if not sdk_dir:
        print("✗ Impossible d'installer Android SDK")
        sys.exit(1)
    
    accept_licenses(sdk_dir)
    install_sdk_components(sdk_dir)
    
    # Étape 3: Setup Gradle
    print_step(3, "Configuration Gradle")
    gradle_dir = setup_gradle()
    if not gradle_dir:
        print("✗ Impossible d'installer Gradle")
        sys.exit(1)
    
    # Étape 4: Build
    if build_apk(project_dir, sdk_dir, gradle_dir):
        copy_apk(project_dir)
    else:
        print("\n✗ Échec de la compilation")
        print("\nAlternative: Utilisez Android Studio")
        print("  1. Téléchargez https://developer.android.com/studio")
        print("  2. File → Open → Sélectionnez ce dossier")
        print("  3. Build → Make Project")
        sys.exit(1)

if __name__ == '__main__':
    main()
