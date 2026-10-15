# Hytale Soft Packets

Soft Packets queues chunk, map, and optionally asset traffic to help servers cope with limited bandwidth. Nearby chunks take priority, and queued chunk data is dropped when the client unloads its column.

The scheduler accounts for bandwidth limits, player ping, and network buffer capacity. Hytale 0.7.2 section coordinates are preserved for chunk, fluid, and environment packets, including sections below ground.

## Installation

Requires Hytale 0.7.2 or newer and Java 25. Put the mod JAR in your server's `mods` directory, then restart the server.

## Configuration

On first start, the mod creates `mods/Conczin_SoftPackets/config.json`. Bandwidth values are in bytes per second. Defaults are:

```json
{
  "MinBandwidth": 65536,
  "MaxBandwidth": 16777216,
  "MinDistance": 64,
  "ThrottleWhenPingDegrades": true,
  "ThrottleLocalConnections": false,
  "ThrottleAssetDownloading": false
}
```

Set the bandwidth limits to suit your connection and restart the server after editing. `MinDistance` is measured in blocks; raising it sends more nearby chunk data immediately. Asset throttling is disabled by default because it can conflict with other mods.

Use `/softpackets` to inspect bandwidth, queue delays, and packet statistics.

## Building

With Java 25 and a Hytale installation available, run `./gradlew build`. This also runs regression tests for cached packet coordinates, column heights, and chunk distances. The JAR is written to `build/libs`. Set `HYTALE_PATH` in `.env` if your installation is outside the default launcher directory.
