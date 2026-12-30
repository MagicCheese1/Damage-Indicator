package io.github.magiccheese1.damageindicator.packetManager;

import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.Bootstrap;
import org.bukkit.Location;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PacketManager26_R1Test implements SyncedDataHolder {
    private static EntityDataAccessor<Boolean> visible;
    private static EntityDataAccessor<Boolean> marker;

    @BeforeClass
    public static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        visible = SynchedEntityData.defineId(PacketManager26_R1Test.class, EntityDataSerializers.BOOLEAN);
        marker = SynchedEntityData.defineId(PacketManager26_R1Test.class, EntityDataSerializers.BOOLEAN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsLocationsWithoutAWorld() {
        new PacketManager26_R1().buildEntityArmorStand(new Location(null, 0, 0, 0), "1");
    }

    @Test
    public void incrementalUpdatesOnlySendChangesAndEncodeEmptyPackets() {
        var data = new SynchedEntityData.Builder(this).define(visible, false).define(marker, false).build();
        data.set(visible, true);

        assertEquals(List.of(SynchedEntityData.DataValue.create(visible, true)), roundTrip(data, false));
        assertTrue(roundTrip(data, false).isEmpty());
    }

    @Test
    public void forcedUpdatesResendUnchangedValuesAndDefaults() {
        var data = new SynchedEntityData.Builder(this).define(visible, false).define(marker, false).build();
        data.set(visible, true);
        data.set(marker, true);
        roundTrip(data, false);
        data.set(marker, false);

        var expected = List.of(SynchedEntityData.DataValue.create(visible, true),
            SynchedEntityData.DataValue.create(marker, false));
        assertEquals(expected, roundTrip(data, true));
        assertTrue(roundTrip(data, false).isEmpty());
        assertEquals(expected, roundTrip(data, true));
    }

    private static List<SynchedEntityData.DataValue<?>> roundTrip(SynchedEntityData data, boolean forceUpdateAll) {
        var packet = PacketManager26_R1.metadataPacket(42, data, forceUpdateAll);
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            ClientboundSetEntityDataPacket.STREAM_CODEC.encode(buffer, packet);
            var decoded = ClientboundSetEntityDataPacket.STREAM_CODEC.decode(buffer);
            assertEquals(42, decoded.id());
            return decoded.packedItems();
        } finally {
            buffer.release();
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {}

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {}
}
