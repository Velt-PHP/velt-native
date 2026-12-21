# Démarrage autonome de l'interface VeltPHP

Cette étape permet de démarrer le shell Android depuis son icône avec un document UI VeltPHP généré avant la compilation.

## Générer le document

Depuis `velt-native` :

```powershell
$asset = Join-Path (Get-Location) 'android/app/src/main/assets/velt-ui.json'
php .\examples\hello-world.php $asset
```

Le script utilise les classes PHP existantes et `UiDocument::toJson()`. Sans argument, il conserve son comportement initial et écrit le JSON sur la sortie standard.

Le document généré est en UTF-8 sans BOM. Il est ignoré par Git et doit être régénéré après chaque modification de l'interface PHP.

## Compiler et installer manuellement

```powershell
Set-Location 'C:\Users\semka\Desktop\travail\velt\velt-native\android'
.\gradlew.bat :app:assembleDebug --no-daemon --console plain

$adb = "$env:ANDROID_HOME\platform-tools\adb.exe"
$apk = '.\app\build\outputs\apk\debug\app-debug.apk'
& $adb install -r $apk
```

Ouvrir ensuite l'application depuis son icône. Aucun document ne doit être transmis par ADB pour ce démarrage normal.

## Priorité des sources

`MainActivity` utilise les sources dans cet ordre :

1. l'extra Intent `velt.ui.document`, utile pour les tests et les aperçus ;
2. l'asset `assets/velt-ui.json` ;
3. le message explicite indiquant qu'aucun document n'a été fourni.

Un document présent mais invalide n'est jamais remplacé silencieusement par l'asset. Il est rejeté par `UiProtocol.decode()`.

## Limites du MVP

- Le document est généré avant la compilation ; PHP n'est pas exécuté dans l'APK.
- Aucun serveur PHP externe n'est nécessaire pour afficher l'interface statique.
- Le moteur PHP embarqué et le transport JNI restent indépendants de ce démarrage.
- Le transport JNI reste initialisé uniquement lorsqu'un événement UI doit être envoyé.
