# CubeMaster firmware lab — HOST ONLY

Independent behavior-based implementation. A momentary octave shift, B momentary tremolo, C assignable wah; A+B works concurrently. Continuous sample processing with independent debounce and short crossfades. No preset loading. Toggle and disabled modes also available. Place before existing delay/reverb in a future verified board port. This is not a complete firmware or flash image.

## Reverse engineering references
- https://github.com/pferreir/cuvave-midi (documented Cube Baby SysEx memory selectors; presets and IR data, not CPU executable memory map)
- https://github.com/MrGariZack/cubecontrol/tree/5dc17c7e4edb48a027c1bbfbeb994cb0e4564d97 (USB protocol and data)
- https://github.com/28spawn/Pocket-Onyx/tree/d9dc07590eacd2bd66a66b56670598f3f62e2eda (reference for continuous effect graphs; GPL-3.0, targets AC791N Pocket Amp, not established compatible with Cube Baby). No Onyx code copied. The independent pitch prototype uses two interpolated delay taps, not Onyx vibrato.

## Required before any hardware firmware
1. Identify PCB revision, main DSP/MCU, flash and audio codec; obtain official image for that exact revision.
2. Analyze update container, ISA, boot/recovery mechanism, memory ranges, button input and audio callback using original public documentation and own hardware. Validate full backup and recovery before changing anything.
3. Port to verified target, measure per-block CPU and memory, then confirm GPIO press/release timing, dry/wet behavior and delay/reverb continuity. Do not flash Onyx or this host code.
4. Define editor commands for custom firmware only; no unsupported messages sent to stock firmware.

Prototype is not a commercial-grade octave shifter. Expect algorithmic delay, artifacts and CPU cost. Test actual audio and target DSP budget. No Cloud implementation, hardware integration, firmware extraction or flashing yet.

Host test: cc -std=c11 -Wall -Wextra -Werror firmware/momentary.c firmware/test_momentary.c -lm -o /tmp/cmtest && /tmp/cmtest
