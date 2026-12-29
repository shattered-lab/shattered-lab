# Shattered Lab

**[Download the latest release](https://github.com/shattered-lab/shattered-lab/releases/latest)**

Shattered Lab is a sandbox mod for [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) 4.0.4. Try any item, any monster and any build without a long run, alone or together with friends.

## Features

- **A library on floor 0.** Endless shelves hold every item in the game, sorted into rooms, with signs that show what is where.
- **The lab assistant's grimoire:**
  - workshop: level, enchantment, glyph, curse, strength requirement
  - cheats: god mode, one-hit kills, infinite charges and talents
  - a lift to any floor and monster summoning
  - floor tools, a hero editor, gear kits and run snapshots
- **An arena** with training dummies that count damage, a bestiary, a trap range, a garden and wells.
- **New items:** scroll of mega upgrade, scroll of degradation, scroll of polymorph, wand of everything, bag of holding and a library card.
- **Co-op for up to four heroes:** play online with friends or offline with bots, with the same content packs and rules. Tap Co-op on the title screen, create an online game and share the invite. Everybody needs the same version of the game.
- **A normal game:** the gear on the hero select screen > "Normal game" starts a run like in the original game, on floor 1 with no library, grimoire or cheats, while keeping the optional effects below.
- **Optional effects:** 3D sound and echo, dynamic light (partial or full) or a light with torches and shadows, glow, water reflections, screen effects and colour saturation, each with its own switch. All are off by default.
- English, Russian and Ukrainian.

## Install

- **Android 5.0+:** `ShatteredLab-*.apk`
- **Windows:** `ShatteredLab-*-windows.zip`, unzip it and run `ShatteredLab.exe`, no Java needed
- **PC (Windows, macOS, Linux):** `ShatteredLab-*.jar`, needs Java 11+
- **macOS:** install Java from [adoptium.net](https://adoptium.net), then run `java -jar ~/Downloads/ShatteredLab-*.jar` in Terminal

The game checks this page for new versions and offers to download them.

## Online co-op

Devices connect directly when possible. Otherwise the encrypted game data goes through public MQTT servers. Players in the same game and these servers can see your IP address, so share invites only with people you trust.

## Crash reports and statistics

If the Android version crashes, it sends an anonymous crash report through Firebase Crashlytics so the bug can be fixed. You can turn this off in Settings, on the connection tab.

The Android version also asks once whether it may send anonymous play statistics through Firebase Analytics: heroes, floors, game modes, country and device. Nothing is sent without consent, the advertising ID is not used, and the same tab turns it off again. The PC version sends neither.

## Building

The project builds with Gradle, the same way as Shattered Pixel Dungeon: see [`docs/`](docs/).

The mod's code lives in `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/hacks/`. Changes to the original game files are marked with `//SHD`.

## License

[GPLv3](LICENSE.txt), like the original game. Shattered Lab is based on [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) by Evan Debenham, which is based on [Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle) by Watabou. 3D sound and echo are adapted from [Warped Pixel Dungeon](https://github.com/GabriWar/warpedpd) by GabriWar, and the dynamic light and shader effects from [Forged Pixel Dungeon](https://github.com/DenySilver/forged-pixel-dungeon) (formerly Reforged Pixel Dungeon) by DenySilver, both GPLv3. The light with torches and shadows is from [Cram Dungeon](https://github.com/Svyyyaaat/CramDungeon) by Svyyyaaat (GPLv3).

This is an unofficial mod and is not affiliated with Shattered Pixel.

## Credits

Content, code and art come from these open-source mods (GPLv3). Thank you to their authors! Each ported file names its source in a comment at the top. The same list is in the game: title screen > About.

If we missed a credit or you have concerns about how we use your work, please email us at [shatteredlab@proton.me](mailto:shatteredlab@proton.me).

Mods we port from:

- [Pixel Dungeon COOP](https://pixeldungeoncoop.github.io) by ceddie (co-op and bots)
- [Re-ARranged Pixel Dungeon](https://github.com/Hoto-Mocha/Re-ARranged-Pixel-Dungeon) by Hoto-Mocha
- [Warped Pixel Dungeon](https://github.com/GabriWar/warpedpd) by GabriWar
- [Magic Ling Pixel Dungeon](https://github.com/LingASDJ/Magic_Ling_Pixel_Dungeon) by LingASDJ
- [Summoning Pixel Dungeon](https://github.com/TrashboxBobylev/Summoning-Pixel-Dungeon) by TrashboxBobylev
- [Experienced Pixel Dungeon](https://github.com/TrashboxBobylev/Experienced-Pixel-Dungeon-Redone) by TrashboxBobylev
- [Rat King Pixel Dungeon (RKPD2)](https://github.com/Zrp200/rkpd2) by Zrp200
- [Forged Pixel Dungeon](https://github.com/DenySilver/forged-pixel-dungeon) by DenySilver
- [Sandbox Pixel Dungeon](https://github.com/AlphaDraxonis/SandboxPixelDungeon) by AlphaDraxonis (the ring of time, concept by Arachnentoma)
- [Cram Dungeon](https://github.com/Svyyyaaat/CramDungeon) by Svyyyaaat (Oni, Kitsune and the light with torches and shadows)
- [Too Cruel Pixel Dungeon: Trials](https://github.com/juh9870/TooCruelPixelDungeonTrials) by juh9870
- [Antiworld Pixel Dungeon](https://github.com/artstrnv-code/antiworld-pixel-dungeon) by artstrnv-code (used with the author's permission)

Mods whose work reached us through the ones above:

- [ARranged Pixel Dungeon](https://github.com/Hoto-Mocha/ARranged-Pixel-Dungeon) by Hoto-Mocha
- [Sprouted Pixel Dungeon](https://github.com/dachhack/SproutedPixelDungeon) by dachhack
- [Unleashed Pixel Dungeon](https://github.com/FthrNature/unleashed-pixel-dungeon) by FthrNature
- [SPS-PD](https://github.com/hmdzl001/SPS-PD) by hmdzl001
- [Remixed Dungeon](https://github.com/NYRDS/remixed-dungeon) by NYRDS
- [Overgrown Pixel Dungeon](https://github.com/AnonymousPD/OvergrownPixelDungeon) by AnonymousPD
- [Survival Pixel Dungeon](https://github.com/CuteLunaMoon/Survival-Pixel-Dungeon) by Luna Moon (the huntsman and skull shaman sprites, which Magic Ling calls "SRPD")

Art: the Rat King splash is by [Prolich Art](https://www.artstation.com/prolichart), as credited by RKPD2.
