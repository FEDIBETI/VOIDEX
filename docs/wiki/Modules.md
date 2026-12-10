# Module guide

This page describes the modules included in the first VOIDEX build.

## HUD

| Module | What it shows |
| --- | --- |
| FPS | Current frames per second. |
| Ping | Server latency in milliseconds, when available. |
| Coordinates | Current block X, Y and Z position. |
| Armor Status | Equipped armor and remaining durability. |
| Food Stats | Hunger level and saturation. |
| Speed | Estimated horizontal movement speed, displayed as m/s. |
| Facing | Cardinal direction the player is facing. |
| Clock | Your computer's local time in 24-hour format. |

### A note about Speed

Speed is calculated from the player's horizontal velocity. It is an estimate and can fluctuate with movement and game conditions; it is not a server-side measurement.

### A note about Ping

Ping is read from the current player connection. If that information is unavailable, the HUD displays a placeholder.

## Visuals

### Fullbright

Fullbright increases brightness while enabled. When disabled, it restores the brightness value that was active before the module was enabled.

## Coming later

Draggable HUD elements, saved settings and additional module options are ideas for future versions. They are not included in this first build.
