# Jugg Internal · Local compilation edition

[简体中文](README.zh-CN.md) · [Internal builds](https://github.com/rendonglugit/jugg-internal/releases) · [Build & update guide](internal/README.md)

A public, MIT-licensed fork of [TencentMusic/Jugg](https://github.com/tencentmusic/jugg) for Android Studio / IntelliJ. It retains local incremental compilation and device deployment, including the existing local application hot-reload paths, while deliberately removing optional networking and agent integrations.

**Install only a verified internal ZIP built from the local-only branch.** Older internal prereleases do not contain the new hardening. Do not install the upstream Marketplace package when you need this privacy boundary.

## What remains

- Jugg run configurations alongside the ordinary Android run configurations.
- Baseline Gradle build, incremental Java/Kotlin/resource compilation, and local ADB deployment / application hot reload.
- Ordinary local build output, error logs and cache management. Legacy investigation/diagnostic files are cleaned after 7 days, without creating new investigation snapshots.
- The upstream build/compatibility architecture and MIT/third-party notices. This fork is based on upstream 4.0.9 (dev-latest commit `0a656bd`); actual IDE and device compatibility must be verified in your environment.

## What is disabled

- Telemetry, event database, automatic or manual report upload, diagnostics bundle export, ASK AI and automatic failure evidence snapshots.
- MCP/HTTP listener, MCP tools, device view-hierarchy control server, IDE/agent CLI, standalone distribution, agent skills/hooks, permission-rule installation and updater.
- Backend discovery, remote build/SSH/rsync, remote credentials and remote commands, plugin public updates and loading cached plugin-update JARs.
- Dynamic compiler downloads and explicit standalone compiler JAR loading.
- External XML entities, DTDs, schemas and XInclude. The released plugin must not package the agent/CLI bundle or the unused HTTP and SSH client libraries.

No plugin network service is intentionally started. This is not a network sandbox for Android Studio, Gradle, project build scripts or other plugins. They may download dependencies or communicate independently. Local compilation logs may contain sensitive data.

## Installation

1. Disable or uninstall official Jugg; the internal plugin retains its separate ID.
2. Install the verified local-only ZIP from [internal releases](https://github.com/rendonglugit/jugg-internal/releases) (or build the current clean source using the guide below) via Settings → Plugins → gear → Install Plugin from Disk.
3. Restart Android Studio, sync your project, select its Jugg run configuration, and establish the Gradle baseline. Continue using local compilation and deployment as usual.
4. If you previously installed older Jugg CLI/agent integrations, remove their managed hooks, skills, command permissions and CLI files separately. The new plugin does not modify or remove historical Agent/CLI integration configuration. See the [migration checklist](internal/README.md#migration--旧版迁移).

## Maintenance

See [internal/README.md](internal/README.md) for review, build, checksum and upstream sync procedures, and [security and local-only changes](docs/task/2026-12/internal-local-only.md) for verification boundaries. Upstream documentation retained in this repository is historical/reference material where it describes disabled features.

Original project and contributors: [TencentMusic/Jugg](https://github.com/tencentmusic/jugg). Code is [MIT licensed](LICENSE); third-party component and source notices are retained.
