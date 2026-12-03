# NOI Ristorante Pizzeria – Website-Entwurf

Konzept-Website für **NOI Ristorante Pizzeria**, Birkenstraße 2, 49214 Bad Rothenfelde. Das Restaurant hat bisher keine eigene Website, nur eine Facebook-Seite.

Öffnen: `index.html` im Browser. Die Seite braucht keinen Build-Schritt und lädt nichts von fremden Servern (keine Google Fonts, keine Karten-Einbettung).

## Funktionen

- Design im Stil von Apples „Liquid Glass“: durchscheinende Glasflächen mit Lichtkante, Glanzlicht, das dem Mauszeiger folgt, und farbigem Hintergrund
- Darstellung **Automatisch / Hell / Dunkel** (Auswahl wird gespeichert)
- **Allergen-Schalter** für alle 14 Hauptallergene nach LMIV
- Live-Anzeige „Jetzt geöffnet“ / „Geschlossen“ nach deutscher Zeit, heutiger Tag in der Tabelle markiert
- Galerie mit Vollbildansicht (Pfeiltasten, Wischen, Esc)
- Tab-Leiste unten auf dem Handy wie bei iOS
- Barrierearm: Tastaturbedienung, Fokusrahmen, Alternativtexte; berücksichtigt „Bewegung reduzieren“ und „Transparenz reduzieren“
- Strukturierte Daten (schema.org `Restaurant`) für Suchmaschinen
- Bilder als WebP in drei Größen (480 / 960 / bis 1600 px) mit `srcset`, der Browser lädt nur die passende Größe
- Sparsam im Betrieb: Hintergrund ohne Dauer-Animation, Foto-Mosaik pausiert außerhalb des Bildschirms, Maus-Effekte nur einmal pro Bild berechnet

## Bilder

Die Gästefotos sind im Original nur ca. 240–430 px breit. Sie wurden mit einem KI-Modell (OpenCV `dnn_superres`, EDSR ×4) auf die vierfache Größe hochgerechnet, vorher leicht entrauscht und danach als WebP gespeichert. Das macht Kanten sauberer und entfernt JPEG-Blöcke, erzeugt aber **keine echten neuen Details**. Für die echte Seite braucht es eigene Fotos des Restaurants.

## Speisekarte: was online zu finden ist (Stand 02.12.2026)

- Eine vollständige Speisekarte ist online nicht öffentlich zugänglich. Restaurant Guru nennt acht Fotos der Karte, die Seite sperrt aber automatische Abrufe. Speisekarte.menu, menuweb.menu, foodpearl und wanderboat sperren ebenfalls.
- Mit Preis belegt sind nur die vier Gerichte der Monatskarte (speisekartenweb.de, Angaben von 2021).
- **Preis-Widerspruch:** Pizza Fantasia steht einmal mit 10,50 € und einmal mit 10 € im Netz. Auf der Seite steht 10,50 €.
- Weitere Gerichte (Pizza La Verde, Meeresfrüchte, Prosciutto, Funghi, Calzone, gefüllte Pizzabrötchen, Tiramisu) stammen aus Bewertungen und stehen deshalb ohne Preis da.

## Quellen (Stand 02.12.2026)

| Angabe | Quelle |
|---|---|
| Adresse, Telefon 05424 3639168 | mehrere Verzeichnisse (speisekartenweb.de, mymenuweb.com, destination.one, Restaurant Guru) |
| Öffnungszeiten Di–Sa 17:30–23:00, Mo + So Ruhetag | Restaurant Guru (aktualisiert 27.10.2026) und speisekartenweb.de. **Ältere Einträge nennen So 17:00–22:00.** |
| Google 4,8 (518), Facebook 5,0 (25), Platz 5 in Bad Rothenfelde | Restaurant Guru |
| Monatskarte (Pizza Fantasia, Fritto Misto, Risotto di Mare, Bruschetta) mit Preisen | speisekartenweb.de (Angaben von 2021) |
| Gerichte und Zitate aus Bewertungen | Google-Bewertungen über Restaurant Guru und PlaceJuice |
| ca. 20 Sitzplätze innen, Sprachen Deutsch/Italienisch, Ruhetag Montag | Tourismusgesellschaft Osnabrücker Land (destination.one) |
| Terrasse, Mitnehmen, kein Lieferdienst, Kartenzahlung, rollstuhlgerecht, Hochstühle, Kamin | Restaurant Guru, PlaceJuice |
| Fotos | Gästefotos von Restaurant Guru, aus Collagen ausgeschnitten, per KI hochgerechnet |
| Facebook | facebook.com/MakeitNoi |

## Vor der Veröffentlichung mit dem Restaurant klären

1. **Öffnungszeiten**, vor allem ob sonntags geöffnet ist.
2. **Vollständige Speisekarte mit aktuellen Preisen.** Die Monatskarte stammt von 2021.
3. **Allergene**: Die Kennzeichnung ist aus den Zutaten abgeleitet und nicht vollständig. Alle Gerichte stehen auf `data-geprueft="false"`, deshalb erscheint bei aktivem Filter „Bitte beim Service nachfragen“. Erst wenn das Restaurant die Angaben bestätigt, `data-allergene` korrigieren und `data-geprueft="true"` setzen.
4. **Fotos**: Es sind Gästefotos aus Bewertungsportalen, ursprünglich ca. 240–430 px breit und per KI hochgerechnet (siehe oben). Für die echte Seite eigene Fotos des Restaurants verwenden, sonst fehlen die Bildrechte.
5. **Impressum und Datenschutzerklärung** ergänzen.
6. Den Hinweis „Konzept-Entwurf“ im Footer und `<meta name="robots" content="noindex, nofollow">` entfernen.
7. Mit der endgültigen Domain Open-Graph-Angaben (`og:title`, `og:image` mit absoluter Adresse) ergänzen, damit geteilte Links eine Vorschau zeigen.
