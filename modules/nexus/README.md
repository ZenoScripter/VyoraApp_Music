# Vyora Nexus

Shared Kotlin/JVM logic used by Vyora on Android and Desktop, with no platform SDK or heavy external dependencies.

## What lives here

- Typed `VyoraResult` outcomes and platform-neutral gateway contracts
- Route health tracking, IPv4 and IPv6 address-family ordering and circuit breaking in `VyoraRouteEngine`
- Playback transition rules in `VyoraPlaybackCoordinator` that separate natural track completion, manual skips, replay and error recovery
- Track and artist text normalization, script transliteration, bounded JSON and text playlist parsers, track matching and import review
- Release asset selection, staged rollout checks, SHA-256 validation and optional public-key signature verification in `VyoraUpdateCore`

## Boundaries

Vyora Nexus keeps standard TLS verification intact, installs no permissive trust managers, does not force HTTP/1.1 globally and collects no telemetry. HTTP clients, OS package inspection and media engines stay in the Android and Desktop apps.

Vyora Nexus uses the repository's [GNU GPL v3.0](../../LICENSE). See [LICENSE-NOTICE.md](LICENSE-NOTICE.md).
