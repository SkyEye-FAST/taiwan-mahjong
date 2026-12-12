# Changelog

## [Unreleased]

## [0.2.1] - 2026-12-12

### Changed

- Compute shanten and all improving tile kinds in a single search for each discard.
- Skip wait enumeration when the supplied tile does not complete the hand.

### Fixed

- Report a triplet and a sequence starting at the same tile kind in a single order while retaining both winning placements.

## [0.2.0] - 2026-10-11

### Added

- Public ordinary and flower-win scoring candidate lists for host-defined awards, retaining every decomposition and winning placement before maximum selection, with existing exclusions, caps and separate flower components.

## [0.1.0] - 2026-10-05

### Added

- Independent Kotlin/JVM 17 Taiwanese sixteen-tile hand structure, exact copy-aware shanten, effective tiles, discard analysis and five-meld winning decompositions.
- Source-qualified Pocket and composed Southern scoring profiles, configurable values/exclusions, ordinary scoring and distinct flower victories.
- Java/Kotlin Maven consumers, checked public ABI, sources and Dokka API reference in a standard javadoc JAR, publication metadata checks and signed Central Portal publishing.

### Rules baseline

[The 0.1.0 RULES.md ledger](https://github.com/SkyEye-FAST/taiwan-mahjong/blob/0.1.0/RULES.md) freezes the current scoring definitions, exclusions, interpretations and supported structural forms. This release changes packaging and validation without expanding algorithms or changing rule semantics or public call shapes.

[Unreleased]: https://github.com/SkyEye-FAST/taiwan-mahjong/compare/0.2.1...HEAD
[0.2.1]: https://github.com/SkyEye-FAST/taiwan-mahjong/compare/0.2.0...0.2.1
[0.2.0]: https://github.com/SkyEye-FAST/taiwan-mahjong/compare/0.1.0...0.2.0
[0.1.0]: https://github.com/SkyEye-FAST/taiwan-mahjong/releases/tag/0.1.0
