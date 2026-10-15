package net.conczin.softpackets;

import com.hypixel.hytale.protocol.CachedPacket;
import com.hypixel.hytale.protocol.Packet;
import com.hypixel.hytale.protocol.Vector3i;
import com.hypixel.hytale.protocol.packets.world.*;
import io.netty.buffer.ByteBuf;
import org.joml.Vector3d;

import java.lang.foreign.MemorySegment;
import java.lang.reflect.Field;

public class ChunkHeaderParser {
    // A column has no section height; -1 is a valid section below ground.
    public static final int COLUMN_Y = Integer.MIN_VALUE;
    private static final Field CACHED_BYTES = findCachedBytesField();

    private static Field findCachedBytesField() {
        try {
            Field field = CachedPacket.class.getDeclaredField("cachedBytes");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static MemorySegment getCachedBytes(CachedPacket<?> packet) {
        try {
            ByteBuf buffer = (ByteBuf) CACHED_BYTES.get(packet);
            return MemorySegment.ofBuffer(buffer.nioBuffer());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Vector3i fromPacket(Packet packet) {
        if (packet instanceof CachedPacket<?> cachedPacket) {
            // Generated accessors follow each packet's current wire layout without copying its payload.
            return switch (packet.getId()) {
                case SetChunk.PACKET_ID -> {
                    MemorySegment bytes = getCachedBytes(cachedPacket);
                    yield new Vector3i(SetChunk.getX(bytes), SetChunk.getY(bytes), SetChunk.getZ(bytes));
                }
                case SetFluids.PACKET_ID -> {
                    MemorySegment bytes = getCachedBytes(cachedPacket);
                    yield new Vector3i(SetFluids.getX(bytes), SetFluids.getY(bytes), SetFluids.getZ(bytes));
                }
                case SetChunkEnvironments.PACKET_ID -> {
                    MemorySegment bytes = getCachedBytes(cachedPacket);
                    yield new Vector3i(SetChunkEnvironments.getX(bytes), SetChunkEnvironments.getY(bytes), SetChunkEnvironments.getZ(bytes));
                }
                case SetChunkHeightmap.PACKET_ID -> {
                    MemorySegment bytes = getCachedBytes(cachedPacket);
                    yield new Vector3i(SetChunkHeightmap.getX(bytes), COLUMN_Y, SetChunkHeightmap.getZ(bytes));
                }
                case SetChunkTintmap.PACKET_ID -> {
                    MemorySegment bytes = getCachedBytes(cachedPacket);
                    yield new Vector3i(SetChunkTintmap.getX(bytes), COLUMN_Y, SetChunkTintmap.getZ(bytes));
                }
                case SetColumn.PACKET_ID -> {
                    MemorySegment bytes = getCachedBytes(cachedPacket);
                    yield new Vector3i(SetColumn.getX(bytes), COLUMN_Y, SetColumn.getZ(bytes));
                }
                default -> null;
            };
        } else if (packet instanceof SetChunk setChunk) {
            return new Vector3i(setChunk.x, setChunk.y, setChunk.z);
        } else if (packet instanceof SetFluids setFluids) {
            return new Vector3i(setFluids.x, setFluids.y, setFluids.z);
        } else if (packet instanceof SetChunkHeightmap setChunkHeightmap) {
            return new Vector3i(setChunkHeightmap.x, COLUMN_Y, setChunkHeightmap.z);
        } else if (packet instanceof SetChunkTintmap setChunkTintmap) {
            return new Vector3i(setChunkTintmap.x, COLUMN_Y, setChunkTintmap.z);
        } else if (packet instanceof SetChunkEnvironments setChunkEnvironments) {
            return new Vector3i(setChunkEnvironments.x, setChunkEnvironments.y, setChunkEnvironments.z);
        } else if (packet instanceof SetColumn setColumn) {
            return new Vector3i(setColumn.x, COLUMN_Y, setColumn.z);
        }
        return null;
    }

    public static Vector3i fromUnloadPacket(Packet packet) {
        if (packet instanceof CachedPacket<?> cachedPacket && packet.getId() == UnloadChunk.PACKET_ID) {
            MemorySegment bytes = getCachedBytes(cachedPacket);
            return new Vector3i(UnloadChunk.getChunkX(bytes), COLUMN_Y, UnloadChunk.getChunkZ(bytes));
        } else if (packet instanceof UnloadChunk unloadChunk) {
            return new Vector3i(unloadChunk.chunkX, COLUMN_Y, unloadChunk.chunkZ);
        }
        return null;
    }

    public static double distanceTo3dSquared(Vector3i chunkPos, Vector3d point) {
        return (
                Math.pow(point.x - (chunkPos.x * 32.0 + 16), 2) +
                (chunkPos.y == COLUMN_Y ? 0 : Math.pow(point.y - (chunkPos.y * 32.0 + 16), 2)) +
                Math.pow(point.z - (chunkPos.z * 32.0 + 16), 2)
        );
    }
}
