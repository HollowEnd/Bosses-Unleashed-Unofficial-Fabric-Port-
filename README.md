# Bosses Unleashed — Unofficial Fabric Port

This is an unofficial Fabric port of [Bosses Unleashed](https://github.com/min2222/Bosses-Unleashed) for Minecraft 1.20.1. It is a modified version, first published in 2026, and is not maintained, approved, or endorsed by the original Bosses Unleashed team.

The port aims to preserve the original gameplay, content, visual effects, and identifiers as closely as Fabric permits. See [PORTING_PLAN.md](PORTING_PLAN.md) for the audited feature inventory and staged plan, and [PARITY_REPORT.md](PARITY_REPORT.md) for implementation and verification details.

## Credits

- Original mod author and programmer: **min01**
- Original artwork: **SupremeKingOfCats**
- Original CurseForge project owner: **hite1207**
- Japanese translation: **saga5368965-dev**
- Fabric port maintainer: **HollowEnd**
- Fabric adaptation and port-specific fixes: **HollowEnd and Unofficial Fabric port contributors**

The [original Forge project](https://www.curseforge.com/minecraft/mc-mods/bosses-unleashed) and its [upstream source repository](https://github.com/min2222/Bosses-Unleashed) remain the authoritative locations for the original work. Additional acknowledgements and provenance information are in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## License and source availability

The original work and this modified Fabric port are distributed under the [GNU General Public License version 3 only](LICENSE) (`GPL-3.0-only`). The [Fabric port repository](https://github.com/HollowEnd/Bosses-Unleashed-Unofficial-Fabric-Port-) is the preferred form of the port for modification and provides its complete corresponding source.

Anyone distributing a compiled JAR must preserve the applicable license and attribution notices, clearly state that the work was modified, and provide recipients equivalent access to the complete corresponding source for that exact build. Published binaries should therefore link to a matching version tag in the Fabric port repository; linking only to the original Forge repository is not sufficient for the Fabric modifications.

Modpack redistribution is permitted under GPLv3 provided these obligations are met and redistribution does not imply endorsement by the original team or the port contributors.

## Development

Use Java 17 and run:

```text
gradlew build
```

The distributable Fabric JAR is written to `build/libs`.

## Minecraft disclaimer

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**
