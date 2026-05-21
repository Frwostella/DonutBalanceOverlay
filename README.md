# Donut Balance Overlay

Client-side Fabric mod that shows DonutSMP money balances above player heads.

## Commands

- `/dbo apikey <key>` - save your DonutSMP API key
- `/dbo reload` - reload config
- `/dbo toggle` - enable/disable overlay
- `/dbo refresh` - clear all cached balances
- `/dbo refresh <username>` - refresh one player's balance
- `/dbo status` - show current status

## Getting an API Key

Join DonutSMP and run:

```text
/api
```

Then paste it in-game:

```text
/dbo apikey YOUR_KEY_HERE
```

## Build

```bash
./gradlew build
```

The jar will be in:

```text
build/libs/
```
