# Android von den Grundlagen bis zur Projektpraxis - Codelistings

[English](README.md) | [日本語](README.ja.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | Deutsch | [Español](README.es.md)

## Über dieses Buch

„Android von den Grundlagen bis zur Projektpraxis“ ist ein Android-Entwicklungslehrbuch, das an der aktuellen stabilen Baseline geschrieben ist und auf praktische Ingenieursarbeit zielt: Es basiert auf Kotlin 2.4.21 + Jetpack Compose 1.12 (BOM 2026.09) + Material 3 1.4 + target API 36 (der seit 2026-08-31 geltenden Pflichtlinie von Google Play) und schließt damit direkt die rund 4-6 Jahre währende Versionslücke samt Paradigmenwechsel im chinesischsprachigen Android-Angebot. Das Buch ist Compose-first ab der ersten Codezeile: Es überspringt den Ballast der XML-Views und lehrt direkt modernes Android. Kern-Mentalmodell ist „alles ist eine Composable-Funktion + deklaratives UI + UI=f(state) + State hat nur einen Schreibzugang“. Ausgehend von Kotlin-Grundlagen geht es über die engineeringmäßige Hauptlinie von Zustandsarchitektur, Navigation, Netzwerk-Datenschicht sowie Test und Release bis zum Abschluss mit zwei echten Fall-Repositories auf eingefrorenen Tags. Die Versionsangaben im Text richten sich nach den Messungen am eingefrorenen Bestand der begleitenden Fall-Repositories; Versionsnummern werden zentral im Version Catalog gradle/libs.versions.toml verwaltet.

Das Buch umfasst 35 Kapitel in vier Bänden: Band 1, Grundlagen, erarbeitet das Mentalmodell von Compose (Umgebungseinrichtung, Kotlin-Grundlagen, Komponentenmodell, Layoutsystem, Material 3 und Listenrendering); Band 2, Aufbau, behandelt Zustand, Seiteneffekte und Navigation (remember/State, State Hoisting und ViewModel, die LaunchedEffect-Familie, Navigation Compose, Coroutinen und Flow, Animation); Band 3, Übergreifende Kompetenzen, behandelt Netzwerk, Daten, Injektion und Qualitätssicherung (Retrofit, Room, Hilt, Offline-First-Architektur, dreistufige Tests und CI-Gates, View-Migration, signierte Veröffentlichung und Store-Upload); Band 4, Projektpraxis, führt von der Backend-Integration zu zwei echten lauffähigen Projekten (vertragsbasierte Integration, Lieferung der beiden Android-Clients für das Laborverwaltungssystem und die SaaS-Identitätsplattform für mehrere Mandanten und Anwendungen, mit einem Ausblick auf KMP für Cross-Platform). Sie können das Buch ohne Vorkenntnisse oder mit etwas Programmiererfahrung in einer beliebigen Sprache lesen; berufstätige Entwickler, die vom XML-View-System wechseln, können über den Migrationspfad zur Interoperabilität in Kapitel 23 einsteigen, und wer sich auf die Sprache konzentrieren möchte, steigt über die Kotlin-Grundlagen in den Kapiteln 2 und 3 direkt in echte Projekte ein.

## Merkmale dieses Buchs

**Erstens: feste Versionsbaseline, lauffähiger Code.** Alle Beispiele des Buchs wurden an der 2026er Technologiebasis aus Kotlin 2.4.21 + Compose BOM 2026.09.00 + Material 3 1.4 + target API 36 geschrieben und getestet; Versionsnummern sind nur an zwei Stellen geführt, im Version Catalog und im Gradle Wrapper; Generationsmerkmale wie Compose 1.12 und Material 3 sind vollständig im Text enthalten – der gelernte Code läuft auf der aktuellen Baseline und ist kein historisches Lehrmaterial.

**Zweitens: zwei echte Fall-Repositories ziehen sich durch das ganze Buch; der Endpunkt ist kein kleines Demo-Werkzeug.** Die Fallstudien in Band 4 liegen auf zwei Enterprise-Repositories mit eingefrorenem Tag: die Android-Version des Laborverwaltungssystems (vertragsbasierte Integration, Login-Proxy, CRUD für Probenaufträge, Workflow-Zustandsmaschine) und die Android-Version der SaaS-Identitätsplattform für mehrere Mandanten und Anwendungen (Mandantenfähigkeit, SSO-Autorisierungscode-Protokoll, RBAC-Autorisierungskette, Integrationsabnahme und Produktivfreigabe). Nach dem Klonen auf den passenden Tag wechseln und Kapitel für Kapitel mitlaufen – ohne API-Keys von Drittanbietern.

**Drittens: entscheidungsorientiert – jede Wahl ist begründet.** Compose vs. XML, StateFlow vs. LiveData, Hilt vs. manuelles DI, Retrofit vs. Ktor, die KMP-Abwägung – jede Technologiewahl erhält Einsatzszenarien, Begründung und Abwägungsanalyse; „Was wählt man in welcher Situation“ ist das Urteilsvermögen, das das Buch wiederholt schult, und kein API-Handbuch.

**Viertens: zweigleisiger Aufbau, auf dem beide Lesergruppen zum Ziel kommen.** Der Haupttext folgt dem Compose-first-Weg für Einsteiger ohne Vorkenntnisse, beginnt mit zwei Kapiteln Kotlin-Grundlagen und setzt weder Android- noch Java-Erfahrung voraus; Spracherwerb und App-Entwicklung greifen ineinander. Berufstätige Leser mit bestehenden View-Projekten vollziehen den Übergang schrittweise über den Migrationspfad zur Interoperabilität in Kapitel 23 (ComposeView einbetten + AndroidView rückwärts umschließen).

**Fünftens: jedes Kapitel ist auf ein Lieferobjekt ausgerichtet, mit klaren Selbstprüfungskriterien.** Maßstab für ein abgeschlossenes Kapitel ist, ob Sie das lauffähige Ergebnis dieses Kapitels selbstständig gebaut haben; UI-Kapitel nutzen ein einheitliches Prüfgate – „je einmal auf zwei Emulatorprofilen laufen lassen, kleines Smartphone und Tablet, ohne Layout-Überlauf“ – und diese Abnahme gilt kapitelweise ab dem Layout-Abschnitt.

**Sechstens: tiefe Engineering-Abdeckung des gesamten Ökosystems.** Ein durchgehender Pfad: Kotlin→Compose→Material 3→Coroutinen/Flow→Retrofit→Room→Hilt→Tests→CI-Gates→signierte Veröffentlichung und Store-Upload, dazu ein Ausblick auf KMP/Compose Multiplatform für Cross-Platform. Die vollständigen Ketten für Netzwerk, Daten und Injektion werden in Band 3 durchlaufen, und Band 4 führt sie in die echte Frontend-Backend-Integration.

## Fall-Repositories

| Repository | Beschreibung |
| :--- | :--- |
| lab-management-system-android @ v0.1.0-20261031 | Android-Client für das bautechnische Laborverwaltungssystem; durchgehendes Projekt der Kapitel 25-29: vertragsbasierte Integration, Login-Proxy, CRUD für Probenaufträge, Workflow-Zustandsmaschine, Test und Lieferung |
| saas-identity-platform-android @ v0.1.0-20261031 | Android-Client für die SaaS-Identitätsplattform für mehrere Mandanten und Anwendungen; durchgehendes Projekt der Kapitel 30-35: SaaS-Architektur und Mandantenfähigkeit, SSO-Autorisierungscode-Protokoll, RBAC-Autorisierungskette, Mitgliederverwaltung und App-Integration, Integrationsabnahme und Produktivfreigabe |

> Die begleitenden Fall-Repositories sind eigenständig lauffähige echte Projekte, jeweils mit eingefrorenem Tag veröffentlicht und an die Buchkapitel angebunden. Nach dem Klonen auf den passenden Tag wechseln und Kapitel für Kapitel mitlaufen; die Repository-Adressen werden mit den Begleitressourcen des Buchs bekanntgegeben.

## Zu den Codelistings

Alle Codelistings des Buchs sind in diesem Verzeichnis gesammelt und entsprechen den Überschriftenblöcken "代码清单 N-M" (Listing N-M) im Manuskript.

### Laufzeitumgebung

```bash
# Installation und Selbsttest von Android Studio (das ganze Buch ist an Rabbit 2 (2026.2.2) getestet; Kapitel 4 enthält einen eigenen Abschnitt zur Umgebungseinrichtung sowie eine Prüfliste)
# JDK 17: in Android Studio enthalten, keine separate Installation nötig (AGP 9.x erfordert JDK 17)
# Android SDK: API 36 (compileSdk/targetSdk sind beide 36, die aktuelle Pflichtlinie von Google Play; Gradle Wrapper 9.8.2 wird vom Projekt automatisch abgeglichen)
# Spiegel für China: drei Alibaba-Cloud-Mirrors für google/central/gradle-plugin, konfiguriert in der settings.gradle.kts des Projekts (Schreibweise siehe Kapitel 4, Listing 4-1)
# Neues Projekt: File → New → New Project, Template Empty Activity wählen (auf die Compose-Version achten), Minimum-SDK auf dem Template-Standard belassen
# Geräte: je ein AVD für zwei Emulatorprofile (kleines Smartphone + Tablet) anlegen – die einheitliche Prüfkonfiguration des Buchs; ein echtes Gerät wird nach Aktivieren von Entwickleroptionen + USB-Debugging erkannt
# Fallstudien-Bände (Kapitel 25-35): die beiden Fall-Repositories klonen und auf den eingefrorenen Tag wechseln (Repository-Adressen werden mit den Begleitressourcen des Buchs bekanntgegeben)
git clone <Repository-Adresse von lab-management-system-android>
cd lab-management-system-android && git checkout v0.1.0-20261031
git clone <Repository-Adresse von saas-identity-platform-android>
cd saas-identity-platform-android && git checkout v0.1.0-20261031
# Projekt in Android Studio öffnen, der Gradle Wrapper synchronisiert automatisch; Startweise und Abhängigkeitsabruf richten sich nach der README im Repository
# Die API-Adresskonfiguration für die Backend-Integration wird Kapitel für Kapitel erläutert, ab Kapitel 25 in Band 4
```

### Verzeichnisstruktur

```
src/
├── 代码清单1-* … 代码清单34-*   # Kapitel 1-34, insgesamt 225 Listing-Dateien (benannt als 代码清单N-M_ 描述.扩展名)
└── extracted_code_manifest.json   # Index aller Listings (title/lang/chapter_file/line/extracted_file/source)
```
