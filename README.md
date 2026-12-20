# Sega Game Gear core for the Game Bub

This is the Sega Game Gear core for the [Game Bub](https://github.com/elipsitz/gamebub), loaded from the SD card. It
is the MiSTer core ([SMS_MiSTer](https://github.com/MiSTer-devel/SMS_MiSTer)) glued to Eli's Game Bub framework
(1.1.0-beta4). It is not an official Game Bub core, I just ported it.

The repo is my fork of the Game Bub code, cut down to what the Game Gear needs: the FPGA framework, the core, the
firmware and the scripts to build it. The same sources also build the Master System / SG-1000 version of the core
(`HandheldSms`), which has its own repos: [gamebub-sms](https://github.com/florin-byte/gamebub-sms) and
[gamebub-sg1000](https://github.com/florin-byte/gamebub-sg1000).

If you only want to play, take the zip from the [releases](../../releases), you don't need to build anything.

## Update v0.5.6 (20 Dec 2026)

- Battery saves on the official firmware: if you loaded a game that had a save and the game did not write to its
  cartridge memory in that session, the core said at exit that there was nothing to save, and the official firmware
  cut the `.sav` to 0 bytes. Now a save that was loaded is always given back. My firmware skips a file of 0 bytes, so
  it was not affected. I found this in the code and checked it in simulation, not on the official firmware.
- New bitstreams for rev2 and rev4.
- The Master System and the SG-1000 have their own cores now:
  [gamebub-sms](https://github.com/florin-byte/gamebub-sms) and
  [gamebub-sg1000](https://github.com/florin-byte/gamebub-sg1000).

## Update v0.5.5 (12 Dec 2026)

- HDMI (dock): the picture on an external monitor now shows the same window as the LCD, centered, at the
  largest whole scale (3x, or 2x with Extended Resolution on). Since v0.4.0 the HDMI output showed the whole
  256x192 frame, so the Game Gear picture sat in the top left corner with leftover memory next to it and below
  it ([issue #1](../../issues/1)). I have no dock: this is checked by a unit test of the window, not on a monitor.
- New bitstreams for rev2 and rev4. Nothing changed on the LCD path and in the JSON files, except the version.

## Update v0.5.4 (25 Nov 2026)

- `core.json` has a short description and the release date, which the Game Bub core directory shows next to
  the core. Nothing else changed.

## Update v0.5.3 (25 Nov 2026)

- The release zip now has the core folder at its root, `cores/Retro-Bub.GG/`, which is what the Game Bub core
  directory ([cores.gamebub.net](https://cores.gamebub.net)) reads: copy `cores/Retro-Bub.GG` to the `cores`
  folder of your SD card. The files for my firmware (on-demand save states) are in the same zip under
  `retrobub-firmware/cores/Retro-Bub.GG/`. Thanks to Eli for the report.
- `core.json` says the real version (`0.5.3`); it had stayed at `0.1.0`.
- `min_firmware` (`1.0.3`) is in `core.json` since v0.5.2: newer stock firmware refuses a core without it.

The bitstreams are the same as before, only the packaging changed.

## Update v0.5.1 (19 Nov 2026)

- Integer scaling now scales only the game window, centered, by the largest whole number that fits: 160x144 at 2x on
  rev2 and 3x on rev4, Extended Resolution (256x192) at 1x on rev2 and 2x on rev4. Before, Integer showed the whole
  256x192 framebuffer at 1x (2x on rev4): the game sat in its top-left corner and the rest of the framebuffer, which
  the core does not write without Extended Resolution, showed an old picture that flickered. Thanks to Dane for the
  report.

I tested this on my rev2 (Integer with Extended Resolution off and on). The rev4 build meets timing but has not been
tested on a rev4 console.

## Update of 19 Nov 2026

- The core is now built on Eli's beta4 framework (1.1.0-beta4), so gamepads through the dock work with beta4.
  Use it with firmware 1.1.0-beta4 or my firmware v0.5.0; copy the JSON files together with the bitstream.
- The "Swap A/B" entry is no longer in `settings.json`: beta4 refuses settings at framework addresses. My firmware
  adds Swap A/B by itself before Reset (`hardware.button_remap` in `core.json`).

I tested this on my rev2. The rev4 build meets timing but has not been tested on a rev4 console.

## Update prepared on 12 Nov 2026

- Cheats, with my firmware (v0.4.0): a Cheats page in the game menu. Put the `.cht` file next to the rom or in
  `/cheats/Sega - Game Gear/` on the card (the folder name of the libretro database). Game Genie and Pro Action Replay.
- Z80 Turbo: a faster CPU, for games that slow down.
- Extended Resolution: shows the 256x192 picture that Master System mode games draw, not only the 160x144 window.
- SMS_MiSTer updated to `8443a0d` (Mode 4 sprites at X=0, port $3E).

The new rev4 build meets timing, but has not been tested on a rev4 console. The stock firmware gets the two new
settings; cheats need my firmware. Use the archive for your board and copy the JSON files together with the bitstream.

## Update prepared on 23 Oct 2026

- Eli's beta3 framework and button remapping. Copy the new JSON files together with the bitstream.
- One bitstream for both save-state methods: my firmware writes individual slots immediately; stock beta3
  uses a four-slot file written when the game exits normally.
- Nearest scaling, the Game Gear / Master System Colors setting, and per-core Swap A/B are kept.

I tested the new remap, setting persistence and on-demand save/load on my rev2 on 23 Oct.
Nearest and Colors were tested on rev2 on 22 Oct (Colors with Out Run Europa).
The new rev4 build meets timing, but has not been tested on a rev4 console yet.
Stock save states are ready for other users to test; I have not tested that path on stock firmware.
Use the archive for your board and copy the JSON files together with the bitstream.

## Install

1. Copy the files in `metadata/` to a `cores/Retro-Bub.GG/` folder on your SD card and put the bitstream next to the json
   files (`gg-gamebub_rev4.bit` for rev4, `gg-gamebub_rev2.bit` for rev2).
2. Games are `.gg`. The battery save goes next to the rom as `<rom>.sav`, it works with the stock firmware too.

## Settings

- Region: Auto (from the rom header) / US-Europe / Japan.
- No Sprite Limit: no limit of sprites per line (less flicker, but not like the real console).
- Scaling: Sharp Bilinear / Bilinear / Nearest / Integer. The picture is 160x144, scaled to the full height of the
  screen. Nearest is the same size as the bilinear ones, but without blending, every screen pixel is one Game Gear
  pixel. The scale is not a whole number (10/3 on rev4), so some pixels are one line wider than the others. If you
  don't like that, use Sharp Bilinear, or Integer for a smaller picture with even pixels: the largest whole scale that
  fits, centered (2x on rev2, 3x on rev4; with Extended Resolution 1x on rev2, 2x on rev4).
- Colors: Auto / Game Gear / Master System. Some Game Gear games run in the console's Master System mode (Castle of
  Illusion, Out Run Europa, Prince of Persia, Olympic Gold and a lot of Japanese and Taiwanese ones) and need the
  Master System palette, with the Game Gear one the colors are wrong. Auto finds them by the CRC-32 of the rom (the
  list is from Genesis Plus GX) and switches to the Master System colors, the screen stays 160x144. In that mode
  Start is the Master System Pause button, like on the real console. Game Gear and Master System force one palette,
  for a hack or a dump that is not in the list. Reset the game after you change it.
- Z80 Turbo: runs the Z80 faster. Off by default.
- Extended Resolution: 256x192 instead of the 160x144 window. Off by default.
- Swap A/B (right before Reset, with my firmware only): swaps A and B for this core only, at once, without a restart.
  It's off by default and every core keeps its own value. The menus are not swapped. The list applies to the
  handheld buttons; docked gamepads keep their separate Dock setting.
  I tested the handheld mapping on rev2 on 23 Oct; docked gamepads were not tested.
- Reset.

## Save states

The unified RTL and both sets of JSON files are in this branch. Use the matching new bitstream; older
bitstreams do not support the new register map or the stock container. I tested the on-demand path on rev2.
The stock firmware path is not hardware-tested by me and is left for other users to test.

- Stock firmware (1.1.0-beta4): use `metadata/` with the matching new bitstream. State Slot, Save State
  and Load State use four slots in `<rom>.ggstates` (384 KiB), loaded when the game starts and written when you
  exit the game normally. **States saved during the session are lost if you power off or the game crashes
  before a normal exit.** An empty slot is refused without restoring it.
- My firmware with on-demand files: use `sdcard/savestate-firmware/cores/Retro-Bub.GG`. States are still
  written immediately and atomically to `<rom>.ss0` through `.ss3`. The payload format of these individual
  files is unchanged. The new stock container and the individual files are separate; there is no automatic
  conversion between them.

Both folders use the same new bitstream. Existing ROM, BIOS and ordinary save definitions are unchanged.
The hardware results above apply to the on-demand method, not the new stock path.

## How the save states work in my firmware

Eli's firmware only moves files between the card and the core at the start (the rom, the `.sav`) and at the exit
(the `.sav` back). A save state has to move while the game runs, so I added "on demand" files to the firmware
(`firmware/handheld/src/core/on_demand.rs`). It is generic, any core on the SD card can use it, only with json.

This is what happens when you press Save State in the menu:

1. The firmware sends the core the normal file command `FILE_READ_START` for the State file (file 2 for the Game
   Gear).
2. The game is already paused, because the menu is open. The core runs its save state engine (the MiSTer one),
   which writes the whole machine into SDRAM, and it answers with the size of the state. If it answers 0, the core
   has no save states and you get "Not supported by the core".
3. The firmware reads the state from the core over SPI and writes it next to the rom as `<rom>.ss0` to `.ss3`,
   depending on the slot. It first writes a temporary file and renames it only at the end, so a cut in the middle
   does not break the old state.
4. `FILE_READ_END`, and the game goes on.

Load State is the same the other way: the firmware writes the `.ssN` file into the core's SDRAM between
`FILE_WRITE_START` and `FILE_WRITE_END`, and at `FILE_WRITE_END` the core restores the machine from it. The firmware
waits at most 3.5 seconds for the core at every step, and shows a message if something fails.

In the json files it looks like this (see `sdcard/savestate-firmware/`):

- `files.json`: a file with `"on_demand": true` and the core's address for it. The firmware does not load or save
  it at start and exit, only when you ask.
- `settings.json`: a list with `"file_slots": 2` (the State Slot, the slot is the number in `.ssN`, and the firmware
  puts a `*` next to the slots that already have a file), and two actions with `"file": 2`, one of them with
  `"load": true` (Save State and Load State).

## How Swap A/B works

The register is the framework's list at `0xF1001208`: Off writes `0x0B0A0908`, On writes `0x0A0B0908`, setting ID
`0x7FF1`. Since beta4 the firmware refuses a `settings.json` entry at a framework address (`0xF0000000` and up), so the
entry is no longer in the JSON. `"hardware": { "button_remap": true }` in `core.json` tells my firmware to add the list
right before Reset. In framework v2, `0xF1001018` is video darken; do not put an older Swap A/B checkbox there.

I tested physical A/B mapping on rev2 on 23 Oct. The new remap applies to the
handheld buttons; docked gamepads keep their separate Dock > Swap A/B and X/Y setting. Menus are unchanged.


## How the colors work

While the firmware loads the rom, the core already copies every byte into the MiSTer code. `RomCrc32`
(`GgSmsColors.scala`) takes the same bytes and computes the CRC-32 (the No-Intro one, without the 512 byte copier
header if the file has one). At the end it compares it with the 44 games of the list. If it is there and Colors is
Auto, the core runs the MiSTer code with `gg` off (Master System palette and Pause) and `ggres` on (the Game Gear
screen). The setting is bits 9-8 of the core's register `0x0`. The list has the `SYSTEM_GGMS` games with the Sega
mapper from Genesis Plus GX's `sms_cart.c`, it has 9 more with other mappers (Codemasters, Korean) that are not
in mine.

Nearest is filter 3 of the scaler (`VideoScalerV0.FilterNearest`, value `0xC0` in `settings.json`): the scaler
takes the source pixel nearest to the sample position, a tie goes right or down.

If you want save states in your own firmware, these are the parts to take: `core/on_demand.rs`, the `on_demand`
flag and the `file` / `file_slots` keys in `core/info.rs`, and the few lines in `core/settings.rs` that send these
actions to `on_demand.rs` instead of writing them to the core.

## Building the bitstream

What you need: Java 17, Python 3 with `edalize==0.6.7` (see `fpga/framework/requirements.txt`) and Vivado (I use
2025.2). On an Apple Silicon Mac the `firtool` that Chisel downloads needs Rosetta 2. On Windows the scripts use
`fpga/mill.bat` by themselves.

1. Generate the Vivado project, from the root of the repo:

   ```bash
   python3 scripts/rev2/make_vivado_bundle.py --core-class net.gamebub.core.sms.HandheldGg --name gg --target gamebub_rev4
   ```

   You get `dist/vivado/gg-gamebub_rev4.zip` (and the same folder unpacked next to it). The script is in
   `scripts/rev2/` only because it started there, `--target` is the board (`gamebub_rev1` to `gamebub_rev4`).

2. Run Vivado in that folder: `make` on Linux, `build.bat` on Windows (set `VIVADO` to your `vivado.bat` if you have
   more than one). At the end you have `gg-gamebub_rev4.bit`.

Build from a git clone, the firmware build needs the commit hash.

I use `make_vivado_bundle.py` and not Eli's `fpga/scripts/build_core.py` because it tells Vivado the right language
for every file: `VM2413` has to be read as VHDL-93 (it uses `Release`, which is a keyword in VHDL-2008), and so does
`xilinx_ram.vhd` (a shared variable for the dual port RAM).

## Where things are

- `fpga/src/main/scala/net/gamebub/core/sms/`: my glue for the core. `HandheldGg` is `HandheldSmsBase` with
  `gameGear = true`. `GgSmsColors.scala` is the CRC-32 and the list of games for Colors.
- `fpga/vendor/sms_mister/`: the MiSTer code. Its `README.md` says what I changed and why.
- `fpga/src/main/vhdl/sms/xilinx_ram.vhd`: the RAMs the MiSTer code expects, for Xilinx.
- `fpga/src/main/scala/platform/handheld/LcdAspectScaler.scala`, `lib/video/PolyphaseScaler.scala`,
  `net/gamebub/framework/interface/VideoScalerV0.scala`: the scaler.
- `sdcard/`: the files for the SD card.
- `scripts/rev2/`: my scripts. `make_vivado_bundle.py` makes the Vivado project for a core and a board,
  `pack_vivado_bundles.py` packs several of them to build at the same time on Windows, `finish_bitstream.py` adds the
  git revision to a bitstream and makes the compressed `.bit.hs`, `sms_test_sim.sh` is a simulation of the core,
  `make_logo.py` makes the logo. The other scripts in `scripts/` are Eli's.

## License and credits

- My code here (the Game Gear glue, the scaler, the scripts, what I added in the firmware; the list is in
  `THIRD-PARTY.md`) is GPL-2.0-or-later (`LICENSE-GPL-V2`, `LICENSE-GPL-V3`). The firmware as a whole stays
  GPL-3.0-only, because it is Eli's GPL-3.0-only program.
- Eli's framework and firmware, also with my changes in his files, keep his licenses: CERN-OHL-S-2.0 for `fpga/`
  (`LICENSE-CERN-OHL-S`), GPL-3.0-only for the firmware and the scripts (`LICENSE-GPL-V3`).
- The MiSTer core: SMS_MiSTer has no license file and most of its files have no license header. Some parts have
  their own licenses, two of them with a non-commercial clause (the FM sound chip VM2413 and the 93C46 EEPROM from
  Genesis Plus GX). Everything is listed in `THIRD-PARTY.md`.

Thanks to Ben for the original Master System core, to the SMS_MiSTer people, to Eli for the Game Bub, to
minuitfranck and Jeremy O'Brien for the parts I took from their ports, to Toady M for Nearest scaling and rev4 testing, to Dane for asking for Swap A/B, and to Eke-Eke
for Genesis Plus GX, where the list of Game Gear games in Master System mode comes from (non-commercial license, see
`THIRD-PARTY.md`).

"Game Bub" is Eli's project and trademark, this is a community port. "Sega" and "Game Gear" belong to their owners.
No bios and no games in here.
