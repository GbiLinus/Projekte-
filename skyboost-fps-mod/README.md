# SkyBoost – FPS-Boost-Mod für Hypixel SkyBlock

Reine Client-Mod für **Minecraft 26.2 (Fabric)**. Sie spart Rechenzeit beim Rendern dort,
wo SkyBlock besonders viel Last erzeugt. Sie ändert **kein Gameplay** und schickt nichts an den Server.

## Was sie macht

| Bereich | Wirkung | Standard |
| --- | --- | --- |
| Rüstungsständer | Hologramme/Namensschilder weiter weg werden nicht gerendert | 48 Blöcke |
| Gedroppte Items | ab Entfernung ausgeblendet | 32 |
| Itemrahmen | ab Entfernung ausgeblendet | 32 |
| XP-Orbs | ab Entfernung ausgeblendet | 16 |
| Fallende Blöcke | ab Entfernung ausgeblendet | 48 |
| Andere Spieler | ab Entfernung ausgeblendet | 64 |
| Sonstige Entities (Mobs) | standardmäßig nicht begrenzt | 0 |
| Spielerköpfe (Skulls) | Hub/Dwarven Mines/Inseln haben tausende davon | 32 |
| Schilder, Banner, Truhen | ab Entfernung ausgeblendet | 24 / 32 / 32 |
| Partikel | ferne Partikel entfallen, Rest wird ausgedünnt | 24 Blöcke, 60 % |
| Hintergrund-FPS | FPS-Limit, wenn das Fenster nicht im Fokus ist | 20 FPS |

Leuchtende (glowing) Entities werden nie ausgeblendet, damit Hervorhebungen sichtbar bleiben.
`0` heißt bei jeder Entfernung: kein Limit.

## Befehle (im Spiel)

- `/skyboost` – zeigt alle Werte
- `/skyboost set <einstellung> <wert>` – Wert ändern (Tab-Vervollständigung)
- `/skyboost toggle` – Mod an/aus
- `/skyboost reload` – `config/skyboost.json` neu laden
- `/skyboost reset` – Standardwerte

## Installation

1. Fabric Loader ≥ 0.20.1 für 26.2 installieren.
2. [Fabric API](https://modrinth.com/mod/fabric-api) für 26.2 in den `mods`-Ordner.
3. `skyboost-1.0.0.jar` in den `mods`-Ordner.

Verträgt sich mit Sodium, Lithium und Co.: SkyBoost greift nicht in das Chunk-Rendering ein.

## Selbst bauen

Benötigt JDK 25.

```bash
./gradlew build
```

Das Jar liegt danach in `build/libs/`.

## Hinweis zu Hypixel

Die Mod blendet nur Dinge aus bzw. drosselt Partikel und FPS. Sie verschafft keinen Spielvorteil
und gehört damit zu den Performance-Mods, die Hypixel erlaubt. Die Verantwortung für die Nutzung
liegt trotzdem beim Spieler: Hypixel prüft Mods nicht einzeln vorab.
