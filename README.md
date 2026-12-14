# Torche

Petite torche Android sans fioritures : un bouton, et surtout un **widget de
déclenchement rapide** à poser sur l’écran d’accueil.

## Ce que ça fait

- **Widget 1×1** : un tap allume, un tap éteint. L’icône (éclair jaune / gris)
  reflète l’état de la torche.
- **Écran principal** : gros bouton Allumer/Éteindre, état de la torche et
  rappel pour ajouter le widget (appui long sur l’écran d’accueil → Widgets).
- **Permission appareil photo** : `setTorchMode` l’exige (aucun cliché n’est
  pris). Elle est demandée au premier allumage, depuis l’app ou depuis le widget.
- L’état est suivi via `TorchCallback` : si une autre app (l’appareil photo)
  reprend le flash, le bouton et le widget se resynchronisent.

## Technique

- Kotlin, `CameraManager.setTorchMode`, minSdk 26 / target 34.
- Le clic du widget ouvre une activité translucide (`WidgetToggleActivity`)
  qui bascule la torche puis se ferme — c’est le seul chemin fiable pour
  demander une permission et appeler l’API caméra depuis un widget.
- L’état « allumé » est persisté dans `SharedPreferences` (le process peut
  renaître entre deux taps du widget).

## Build

Avec JDK 17, Gradle 8.7 et Android SDK 34 (`local.properties : sdk.dir`) :

```sh
export TORCHE_SIGNING_FILE=/chemin/vers/torche.p12
export TORCHE_SIGNING_PASSWORD=***
gradle assembleRelease --no-daemon
```

Sans variable d’environnement, `assembleDebug` suffit pour tester.

## Licence

MIT.
