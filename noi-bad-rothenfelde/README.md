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
| Fotos | Gästefotos von Restaurant Guru, aus Collagen ausgeschnitten |
| Facebook | facebook.com/MakeitNoi |

## Vor der Veröffentlichung mit dem Restaurant klären

1. **Öffnungszeiten**, vor allem ob sonntags geöffnet ist.
2. **Vollständige Speisekarte mit aktuellen Preisen.** Die Monatskarte stammt von 2021.
3. **Allergene**: Die Kennzeichnung ist aus den Zutaten abgeleitet und nicht vollständig. Alle Gerichte stehen auf `data-geprueft="false"`, deshalb erscheint bei aktivem Filter „Bitte beim Service nachfragen“. Erst wenn das Restaurant die Angaben bestätigt, `data-allergene` korrigieren und `data-geprueft="true"` setzen.
4. **Fotos**: Es sind Gästefotos aus Bewertungsportalen mit geringer Auflösung (ca. 240–430 px breit). Für die echte Seite eigene Fotos des Restaurants verwenden, sonst fehlen die Bildrechte.
5. **Impressum und Datenschutzerklärung** ergänzen.
6. Den Hinweis „Konzept-Entwurf“ im Footer und `<meta name="robots" content="noindex, nofollow">` entfernen.
