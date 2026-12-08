# CubeMaster 0.2 — experimental
Android USB-MIDI editor for M-VAVE Cube Baby guitar. Do not use with a loose connector or intermittent power. No automatic writes.

## Features
- USB MIDI identification, exact known identity fixture allowlist (other revisions and Bass/AC remain diagnostic-only).
- A/B/C 48-byte bank read/edit, explicit live RAM apply and save/readback verification.
- Raw preset snapshots, first snapshot preserved per user-named pedal profile, restoration of that snapshot.
- IR bank read/backup; mono/stereo PCM16 WAV conversion to 48 kHz, 512 samples, upload and restore restricted to slot 8. Slot 8 operation erases and rewrites a sector and is experimental, with prior backup and readback verification.
- Export local backups using Android document picker (including Drive if installed/available). Not automatic cloud sync.
- SysEx log and USB descriptor diagnostic; archive a firmware file supplied by user. Not a firmware extraction or flashing tool.
- Links to official M-VAVE firmware and UltraRig (Tank-G only).

## Known limits
No tested physical hardware yet. Strict identity fixture may exclude legitimate revisions. Never use a guitar memory map on Bass/AC. No complete firmware dump, factory reset, new DSP effects, or hardware footswitch remap. First snapshot is not necessarily factory original. Backups are per manually named pedal, not serial-number bound; keep distinct names. Export backups off-phone before hardware writes. No guarantee of recovery after power loss. No automatic firmware flash.

## Protocol sources
Independent Java implementation based on the documented MIT-licensed CubeControl protocol and API:
https://github.com/MrGariZack/cubecontrol/tree/5dc17c7e4edb48a027c1bbfbeb994cb0e4564d97
See original MIT license and attribution in upstream LICENSE.
Captured identity fixture from packages/cube-baby-api/src/testing/fake-cube-baby.ts.
Related projects reviewed for scope: https://github.com/wkonda/CubeSuite (GPL-3.0; no source copied); https://github.com/walbertfreitas/cubebaby-editor (AC, separate memory map); https://github.com/MrGariZack/cubecontrol-app (MIT).
This is not affiliated with M-VAVE or the upstream developers.

## Build
GitHub Actions runs the codec fixture check and Android debug build. Download artifact from Actions. Debug signing may change across runners; do not uninstall an old version without exporting your backups.
