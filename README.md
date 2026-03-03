# Jira Time Tracker

Lokaler Spring Boot Proxy + Web-Frontend für Jira Time Tracking.

## Warum ein Proxy?

Jira Cloud blockiert direkte Browser-Requests via CORS. Diese App läuft lokal
und proxied alle Jira API-Calls serverseitig – keine CORS-Probleme.

## Voraussetzungen

- Java 21+
- Maven 3.8+

## Starten

```bash
./start.sh
# oder manuell:
mvn spring-boot:run
```

Browser öffnet sich automatisch auf → http://localhost:8080

## Konfiguration

1. Jira URL eingeben: `https://deinefirma.atlassian.net`
2. Email (Jira-Login)
3. API Token → https://id.atlassian.com/manage-profile/security/api-tokens

**Sicherheit:** Credentials werden nur im Arbeitsspeicher des Servers gehalten,
nie auf Disk geschrieben. Nach Neustart der App müssen sie neu eingegeben werden.

## Funktionen

- ✅ Alle zugewiesenen Jira Issues laden
- ✅ Start/Stop Timer pro Issue
- ✅ Buchungs-Dialog mit editierbarer Zeit + Kommentar
- ✅ Worklog direkt an Jira übertragen
- ✅ Tagesübersicht gebuchter Zeiten

## Build (standalone JAR)

```bash
mvn package
java -jar target/jira-timetracker-1.0.0.jar
```
