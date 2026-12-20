# SkyBoost – FPS-Boost-Mod für Hypixel SkyBlock

Reine Client-Mod für **Minecraft 26.2 (Fabric)**. Sie spart Rechenzeit beim Rendern dort,
wo SkyBlock besonders viel Last erzeugt. Sie ändert **kein Gameplay** und schickt nichts an den Server.

## Was sie macht

### Ohne sichtbaren Unterschied (immer an)

- **Leere Rüstungsständer**: SkyBlock nutzt viele unsichtbare Rüstungsständer ohne Ausrüstung
  (Hitboxen, Marker, Hologramm-Zeilen). Wenn so einer auch kein Namensschild zeigt, wird er übersprungen.
- **Block-Entities außerhalb des Sichtfelds**: Vanilla prüft nur ganze 16×16×16-Abschnitte. SkyBoost prüft
  jede Truhe, jeden Kopf und jedes Schild einzeln (mit 1,5 Blöcken Rand). Was hinter dir liegt, wird nicht gezeichnet.
- **Hintergrund-FPS**: Begrenzung nur, wenn das Fenster nicht im Fokus ist.

### Nach Entfernung (Preset „ausgewogen“, Standard)

| Bereich | Wirkung | Standard |
| --- | --- | --- |
| Rüstungsständer | ab Entfernung ausgeblendet (Namensschilder zeigt Vanilla ohnehin nur bis 64) | 64 Blöcke |
| Gedroppte Items | ab Entfernung ausgeblendet | 32 |
| Itemrahmen | ab Entfernung ausgeblendet | 32 |
| XP-Orbs | ab Entfernung ausgeblendet | 16 |
| Fallende Blöcke | ab Entfernung ausgeblendet | 48 |
| Andere Spieler | ab Entfernung ausgeblendet | 64 |
| Sonstige Entities (Mobs) | standardmäßig nicht begrenzt | 0 |
| Spielerköpfe (Skulls) | Hub/Dwarven Mines/Inseln haben tausende davon | 32 |
| Schilder, Banner, Truhen | ab Entfernung ausgeblendet | 24 / 32 / 32 |
| Partikel | ferne Partikel entfallen, Dichte einstellbar | 24 Blöcke, 100 % |
| Hintergrund-FPS | FPS-Limit, wenn das Fenster nicht im Fokus ist | 20 FPS |

Leuchtende (glowing) Entities werden nie ausgeblendet, damit Hervorhebungen sichtbar bleiben.
`0` heißt bei jeder Entfernung: kein Limit.

## Zusammen mit RNG Drop FX

SkyBoost erkennt RNG Drop FX (`/rngmation`) automatisch:

- Während eine Drop-Animation, Cutscene oder ein Film läuft, werden **keine Partikel begrenzt**.
  Die Effekte bleiben vollständig.
- Während einer Animation oder einer Clip-Aufnahme gibt es **kein Hintergrund-FPS-Limit**.
  Filmqualität und Clips laufen flüssig weiter, auch wenn du kurz rausgetabbt bist.
- Beide Mods greifen an unterschiedlichen Stellen ein und kommen sich nicht in die Quere.

Abschalten mit `/skyboost option rngDropFxCompat false`.

## Presets

- `/skyboost preset sanft` – größere Entfernungen, kaum etwas verschwindet sichtbar
- `/skyboost preset ausgewogen` – Standard
- `/skyboost preset maximal` – kleinste Entfernungen, Partikel auf 60 %, für schwache PCs

## Befehle (im Spiel)

- `/skyboost` – zeigt alle Werte
- `/skyboost preset <sanft|ausgewogen|maximal>` – Preset wählen
- `/skyboost option <name> <true|false>` – Optimierungen an/aus
- `/skyboost set <einstellung> <wert>` – Wert ändern (Tab-Vervollständigung)
- `/skyboost toggle` – Mod an/aus
- `/skyboost reload` – `config/skyboost.json` neu laden
- `/skyboost reset` – Standardwerte

## Installation

1. Fabric Loader ≥ 0.20.1 für 26.2 installieren.
2. [Fabric API](https://modrinth.com/mod/fabric-api) für 26.2 in den `mods`-Ordner.
3. `skyboost-1.1.0.jar` in den `mods`-Ordner.

Verträgt sich mit Sodium, Lithium und Co.: SkyBoost greift nicht in das Chunk-Rendering ein.

## Selbst bauen

Benötigt JDK 25.

```bash
./gradlew build
```

Das Jar liegt danach in `build/libs/`.

Test in einer echten Welt (startet den Client, legt eine Welt an, prüft Culling und Partikel):

```bash
./gradlew runClientGameTest
```

Mit RNG Drop FX zusammen testen:

```bash
./gradlew runClientGameTest -PextraMods=/pfad/zu/rng-drop-fx-4.1.jar
```

## Hinweis zu Hypixel

Die Mod blendet nur Dinge aus bzw. drosselt Partikel und FPS. Sie verschafft keinen Spielvorteil
und gehört damit zu den Performance-Mods, die Hypixel erlaubt. Die Verantwortung für die Nutzung
liegt trotzdem beim Spieler: Hypixel prüft Mods nicht einzeln vorab.
