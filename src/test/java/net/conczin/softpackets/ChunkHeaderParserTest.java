package net.conczin.softpackets;

import com.hypixel.hytale.protocol.CachedPacket;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.protocol.Vector3i;
import com.hypixel.hytale.protocol.packets.world.*;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChunkHeaderParserTest {
    // Non-zero so a parser that mistakes the leading grid id for a coordinate fails.
    private static final int GRID = 7;

    @Test
    void preservesSectionCoordinatesInCachedAndUncachedPackets() {
        int[][] positions = {{3, 7, 11}, {-2, -1, -9}, {0, 0, 0}, {2, 25, -13}};
        for (int[] position : positions) {
            int x = position[0];
            int y = position[1];
            int z = position[2];

            assertPacketPosition(new SetChunk(GRID, x, y, z, null, new byte[]{1}, new byte[]{2}), x, y, z);
            assertPacketPosition(new SetFluids(GRID, x, y, z, new byte[]{3}), x, y, z);
            assertPacketPosition(new SetChunkEnvironments(GRID, x, y, z, new byte[]{4}), x, y, z);
        }
    }

    @Test
    void treatsHeightmapsTintmapsAndColumnsAsWholeColumns() {
        int[][] positions = {{3, 11}, {-2, -9}, {0, 0}};
        for (int[] position : positions) {
            int x = position[0];
            int z = position[1];

            assertPacketPosition(new SetChunkHeightmap(GRID, x, z, new int[1024]), x, ChunkHeaderParser.COLUMN_Y, z);
            assertPacketPosition(new SetChunkTintmap(GRID, x, z, new byte[1024]), x, ChunkHeaderParser.COLUMN_Y, z);
            assertPacketPosition(new SetColumn(GRID, x, z, new int[1024], new byte[1024]), x, ChunkHeaderParser.COLUMN_Y, z);
        }
    }

    @Test
    void decodesUnloadCoordinatesWithoutAdvancingTheCachedBuffer() {
        UnloadChunk packet = new UnloadChunk(GRID, -7, 11);
        assertPosition(-7, ChunkHeaderParser.COLUMN_Y, 11, ChunkHeaderParser.fromUnloadPacket(packet));
        assertNull(ChunkHeaderParser.fromPacket(packet));

        try (CachedPacket<UnloadChunk> cached = CachedPacket.cache(packet)) {
            assertPosition(-7, ChunkHeaderParser.COLUMN_Y, 11, ChunkHeaderParser.fromUnloadPacket(cached));
            assertPosition(-7, ChunkHeaderParser.COLUMN_Y, 11, ChunkHeaderParser.fromUnloadPacket(cached));
            assertNull(ChunkHeaderParser.fromPacket(cached));
        }
    }

    @Test
    void measuresNegativeSectionHeightsButIgnoresColumnHeight() {
        Vector3d player = new Vector3d(16, 16, 16);
        assertEquals(1024.0, ChunkHeaderParser.distanceTo3dSquared(new Vector3i(0, -1, 0), player));
        assertEquals(0.0, ChunkHeaderParser.distanceTo3dSquared(new Vector3i(0, ChunkHeaderParser.COLUMN_Y, 0), player));
        assertEquals(0.0, ChunkHeaderParser.distanceTo3dSquared(new Vector3i(0, -1, 0), new Vector3d(16, -16, 16)));
    }

    @Test
    void measuresDistantChunksWithoutIntegerOverflow() {
        double center = 100_000_000 * 32.0 + 16;
        assertEquals(center * center, ChunkHeaderParser.distanceTo3dSquared(
                new Vector3i(100_000_000, ChunkHeaderParser.COLUMN_Y, 0), new Vector3d(0, 0, 16)));
    }

    private static void assertPacketPosition(ToClientPacket packet, int x, int y, int z) {
        assertPosition(x, y, z, ChunkHeaderParser.fromPacket(packet));
        assertNull(ChunkHeaderParser.fromUnloadPacket(packet));

        try (CachedPacket<?> cached = CachedPacket.cache(packet)) {
            assertPosition(x, y, z, ChunkHeaderParser.fromPacket(cached));
            assertPosition(x, y, z, ChunkHeaderParser.fromPacket(cached));
            assertNull(ChunkHeaderParser.fromUnloadPacket(cached));
        }
    }

    private static void assertPosition(int x, int y, int z, Vector3i actual) {
        assertNotNull(actual);
        assertEquals(x, actual.x, "chunk X");
        assertEquals(y, actual.y, "section Y");
        assertEquals(z, actual.z, "chunk Z");
    }
}
