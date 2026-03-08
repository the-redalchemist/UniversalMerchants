# UniversalMerchants Plugin

Ein Bukkit/Paper-Plugin für Minecraft 1.21, das es Server-Admins erlaubt, vollständig konfigurierbare Händler aus beliebigen Entity-Typen zu erstellen.

## Features

- **Universelle Händler** – Jedes lebende, spawnbare Entity kann als Händler dienen (Snowman, Camel, Villager, …)
- **Preset-System** – Handelsrezepte werden als benannte Presets in der `config.yml` definiert und können mehrfach verwendet werden
- **Custom Voucher** – Neben normalen Materialien können eigene Gutschein-Items (`CUSTOM`) als Zutaten oder Ergebnis genutzt werden
- **Spawn-Flags** – Beim Spawnen kann das Verhalten des Merchants detailliert per Flag gesteuert werden (KI, Bewegung, Lautlosigkeit, Unverwundbarkeit, …)
- **Tab-Completion** – Vollständige Tab-Vervollständigung für Entity-Typen, Presets und Flags
- **One-Time-Spawn** – Ein Händler kann automatisch zu einem konfigurierten Datum/Uhrzeit gespawnt werden
- **Frostie-Event** – Spieler erhalten eine Begrüßungsnachricht, solange das Event-Datum aktiv ist
- **Config-Reload** – Presets können zur Laufzeit neu geladen werden, ohne den Server neu zu starten
- **Op-Only** – Alle Befehle sind auf Operator beschränkt

---

## Befehle

### `/universalmerchants <entityType> <preset> [name] [--flags]`
**Alias:** `/um`

Spawnt einen Custom-Merchant an der Position des ausführenden Spielers (oder an der konfigurierten Spawn-Location, wenn von der Konsole ausgeführt).

| Argument | Beschreibung | Pflicht |
|---|---|---|
| `<entityType>` | Beliebiger lebender, spawnbarer Entity-Typ (z. B. `snow_golem`, `camel`, `villager`) | ✅ |
| `<preset>` | Name eines in der `config.yml` definierten Presets | ✅ |
| `[name]` | Anzeigename des Merchants (in Anführungszeichen, `&`-Farbcodes möglich) | ❌ |
| `[--flags]` | Ein oder mehrere Verhaltens-Flags (siehe unten) | ❌ |

**Beispiele:**
```
/um snow_golem basic "§bFrosty der Schneemann" --no-movement --invulnerable
/um camel food "Kamel-Händler" --ai --silent
/universalmerchants villager basic
```

#### Verfügbare Flags

| Flag | Gegenteil | Standardwert | Beschreibung |
|---|---|---|---|
| `--ai` | `--no-ai` | `--no-ai` | Aktiviert/Deaktiviert die KI |
| `--movement` | `--no-movement` | `--no-movement` | Erlaubt/Verhindert Bewegung |
| `--silent` | `--no-silent` | `--silent` | Unterdrückt/Erlaubt Sounds |
| `--invulnerable` | `--vulnerable` | `--invulnerable` | Macht den Merchant unverwundbar |
| `--collidable` | `--no-collidable` | `--no-collidable` | Aktiviert/Deaktiviert Kollision |
| `--glowing` | `--no-glowing` | `--no-glowing` | Lässt den Merchant leuchten |
| `--gravity` | `--no-gravity` | `--gravity` | Aktiviert/Deaktiviert Schwerkraft |

---

### `/universalmerchants-reload`
**Alias:** `/umreload`

Lädt alle Presets aus der `config.yml` neu, ohne den Server zu stoppen.

---

## Konfiguration (`config.yml`)

### Presets

Jedes Preset besteht aus einer Liste von Handelsrezepten. Jedes Rezept hat genau **ein `result`-Item** und **ein oder zwei Zutaten** (`item1`, `item2`).

```yaml
presets:
  <presetName>:
    - <rezeptId>:
        - result:
          material: <MATERIAL>
          amount: <ANZAHL>
        - item1:
          material: <MATERIAL>
          amount: <ANZAHL>
        - item2:                  # optional
          material: <MATERIAL>
          amount: <ANZAHL>
```

#### Normales Item-Beispiel

```yaml
presets:
  basic:
    - 1:
        - result:
          material: DIAMOND
          amount: 10
        - item1:
          material: EMERALD
          amount: 5
        - item2:
          material: GOLD_INGOT
          amount: 2
    - 2:
        - result:
          material: DIAMOND_BLOCK
          amount: 10
        - item1:
          material: EMERALD
          amount: 50
```

#### Custom Voucher (`material: CUSTOM`)

Items mit `material: CUSTOM` werden als goldene Paper-Gutscheine dargestellt. Über eine `securityId` (PersistentDataContainer) kann die Echtheit des Vouchers geprüft werden.

```yaml
presets:
  food:
    - 1:
        - result:
          material: DIAMOND_BLOCK
          amount: 10
        - item1:
          material: EMERALD_BLOCK
          amount: 5
        - item2:
          material: CUSTOM
          amount: 2
          name: "§6Elytra Voucher"
          lore: "§7Use this as a ingredient to trade for an Elytra"
          securityId: "this-should-be-unique-but-can-be-any-string"
```

---

### One-Time-Spawn

Ein Händler kann automatisch zu einem bestimmten Datum und einer Uhrzeit gespawnt werden. Der Befehl, der dabei ausgeführt wird, ist im `OneTimeMerchantSpawner` hardcodiert.

```yaml
oneTimeSpawn:
  date: "21-10-2025"   # Format: dd-MM-yyyy
  time: "15:14"        # Format: HH:mm
  location:
    world: world
    x: -59
    y: 97
    z: 96
```

> **Hinweis:** Liegt der konfigurierte Zeitpunkt in der Vergangenheit, wird kein Spawn durchgeführt.

---

## Architektur

```
ch.wyss.universalmerchants
├── UniversalMerchants.java                   # Plugin-Hauptklasse (onEnable/onDisable)
├── commands/
│   ├── CustomMerchantsSpawner.java           # /universalmerchants – spawnt Custom-Merchants
│   ├── CustomMerchantsReloader.java          # /universalmerchants-reload – Config neu laden
│   └── completer/
│       └── CustomMerchantCommandCompleter.java  # Tab-Completion für /universalmerchants
├── config/
│   └── PresetManager.java                    # Lädt Presets & One-Time-Spawn aus config.yml
├── listeners/
│   ├── CustomUniversalMerchantsListener.java # Öffnet Merchant-UI beim Rechtsklick
│   ├── FrostieWelcomeMessageListener.java    # Begrüßungsnachricht beim Login (Event-Tag)
│   └── CustomMerchantShulker.java
├── scheduler/
│   └── OneTimeMerchantSpawner.java           # Terminiert automatischen Merchant-Spawn
└── utils/
    └── Lang.java                             # Lokalisierungs-Strings
```

### Wie funktioniert die Erkennung von Custom-Merchants?

Jeder gespawnte Merchant bekommt einen **Scoreboard-Tag** im Format:
```
universalMerchant:<presetName>
```
Der `CustomUniversalMerchantsListener` liest diesen Tag beim Rechtsklick aus und öffnet das passende Merchant-Interface mit den Rezepten des angegebenen Presets.

---

## Trade-Ideen

- `4x Phantom Membrane + 4x Slime Ball` → `Shulker Shell`
- `1x Heart of the Sea + 16x Eye of Ender` → `Elytra`
- Ancient Debris, Nether Star, Ender Eye, Obsidian

---

## Anforderungen

- Paper 1.21
- Java 21+
- Op-Rechte für alle Befehle
