# Photo Mode 1.1.0 (mod for EdenMods)

Take beautiful pictures of your base and the planet. Press **F9** and the HUD disappears, your character holds
still and you fly a smooth free camera anywhere around you. Press **K** and a clean, full-resolution PNG is saved.

## New in 1.1.0
- **F9 always answers**: it starts photo mode with a chat message, and when it cannot (the mod is switched off in
  F8, a game window is open), the chat tells you why instead of doing nothing.
- F9 now also works when the game has let go of the mouse pointer; photo mode takes the pointer back.
- New sharp, readable font for the help panel, the timer and messages.
- Switching Photo Mode on in the F8 menu works straight away, no restart needed.

## Features
- **One key**: F9 starts and stops photo mode.
- **Free camera**: mouse to look, W A S D to fly, Space / Ctrl up and down, Shift faster, Alt slower. Smooth,
  cinematic movement (adjustable).
- **Zoom and tilt**: arrow up / down zoom from wide angle to telephoto, arrow left / right tilt the horizon,
  R resets both.
- **Clean photos**: K saves the frame without HUD, help text or grid, at your screen resolution, to
  `C:\EdenMods\photos\photo-<date>_<time>.png`. A shutter sound and a soft flash confirm it.
- **Self-timer**: L starts a 3-second countdown (with beeps), so you can frame the shot and wait for the moment.
- **Framing grid**: B shows a rule-of-thirds grid and a centre mark (never saved in the photo).
- **Show yourself**: P shows or hides your character in the picture.
- All keys and speeds can be changed in `photomode.properties` (`/photo reload` applies them).
- Chat: `/photo`, `/photo folder`, `/photo status`, `/photo reload`.
- Switch the mod on or off at any time in the F8 mod menu (it takes effect at once).

## Requirements
- EdenMods with **Eden Mod Loader 0.9.6 or newer** (the mod needs the camera and frame-end hooks from 0.8.0+; 0.9.6 is the current loader).
- Singleplayer.

## Install
This repository is the source. Built release zips can be added on GitHub later.

1. Close the game.
2. After building (see below), copy the built `photo-mode` folder into `C:\EdenMods\mods\` for the regular 1.11 game, so you have `C:\EdenMods\mods\photo-mode\mod.json`.
3. There is no separate 1.11d beta build of this mod.
4. Start the game with EdenModLoader **0.9.6 or newer** and press F8 to confirm the mod is listed and on.

Uninstall: delete `C:\EdenMods\mods\photo-mode` while the game is closed. Nothing is stored in your saves.

## Build
You need JDK 17+, a local copy of the game jar (not included, do not add it to this repository) and `EdenModLoader.jar` 0.9.6+. See `build.sh`.

## Good to know
- While photo mode is on, your character does not move and mouse clicks do nothing. Menus (Esc, inventory, chat)
  still open normally; the HUD comes back while a menu is open.
- The camera stays within 250 m of your character (`maxDistance`), because the game only loads the world around you.

---
Made by Jacob Rasmussen. Code and sounds are original work for this mod. The on-screen font is made from DejaVu Sans Bold (free licence, see CREDITS-LICENSE.txt). All rights reserved unless stated otherwise.
This unofficial community mod only works with a copy of the game that you already own and includes no game files.

Unofficial community project for Eden Crafters. Not affiliated with, endorsed by or supported by Osaris Games.
