Die Datei **[Doko.apk](Doko.apk)** ist die fertig gebaute und signierte Android-App, Version 1.2. Sie unterstützt Android ab Version 8.0 und benötigt keine Internetverbindung.

1. Diesen Projektordner einschließlich `dist/Doko.apk` committen und nach GitHub pushen.
2. Auf dem Tablet das Repository öffnen und die Datei `dist/Doko.apk` herunterladen. Bei der Dateiansicht den Download der eigentlichen Datei wählen.
3. Die heruntergeladene APK öffnen. Falls Android danach fragt, die Installation für die verwendete Browser- oder Dateien-App erlauben und anschließend installieren.

Die APK enthält die deutsche Tablet-Oberfläche, die Punkteverwaltung für vier bis sechs Spieler und automatische Bockphasen. Die Chrome-Vorschau speichert ihre Spiele separat.

Für spätere Updates denselben Signierschlüssel verwenden und die App über die vorhandene Installation aktualisieren. Der lokale Ordner `.signing/` bleibt über `.gitignore` ausgeschlossen. Den Schlüssel privat sichern und nicht nach GitHub hochladen. Gespeicherte Spiele werden beim Deinstallieren oder beim Löschen der App-Daten entfernt.
