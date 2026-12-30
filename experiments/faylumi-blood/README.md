# faylumi-blood (Experimental Companion CLI)

A small, standalone **offline companion CLI** for [Faylumi](../../README.md) written in pure **Blood (`v0.0.27`)** — kept completely separate from the production Kotlin Android app.

> **Experimental / Pre-alpha notice:** Blood (`anomalyco/blood`) is early pre-alpha software with no backward compatibility guarantees before `1.0`. This CLI is a safe read-only experiment for inspecting exported `faylumi-backup.json` files on Linux x86_64.

## Verified Results (Ubuntu 24.04 x86_64, Clang 18.1.3)

- `blood check` → **ok**
- `blood test` → **5 / 5 passed** (includes `provide { std.sys.MemFs }` in-memory filesystem test)
- `blood lint` → **0 findings**
- `blood build` → **`251 KB`** native x86_64 binary (`faylumi-blood`)

## Usage

```sh
faylumi-blood stats faylumi-backup.json
faylumi-blood search faylumi-backup.json travel
faylumi-blood check-path att_123.jpg
```

## Build from Source

Requires [Blood `v0.0.27`](https://github.com/anomalyco/blood/releases/tag/v0.0.27) and Clang 16+:

```sh
cd experiments/faylumi-blood
blood check
blood test
blood lint
blood build -o faylumi-blood
```
