package io.github.magiccheese1.damageindicator.packetManager;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Collection;
import java.util.List;

/**
 * Minecraft 26.x uses Mojang names and an unversioned CraftBukkit package.
 */
public final class PacketManager26_R1 implements PacketManager {

    @NotNull
    @Override
    public Object buildEntitySpawnPacket(@NotNull Object entity) {
        final Entity handle = (Entity) entity;
        return new ClientboundAddEntityPacket(
            handle.getId(), handle.getUUID(), handle.getX(), handle.getY(), handle.getZ(),
            handle.getXRot(), handle.getYRot(), handle.getType(), 0, Vec3.ZERO, handle.getYHeadRot()
        );
    }

    @NotNull
    @Override
    public Object buildEntityMetadataPacket(@NotNull Object entity, boolean forceUpdateAll) {
        final Entity handle = (Entity) entity;
        return metadataPacket(handle.getId(), handle.getEntityData(), forceUpdateAll);
    }

    static ClientboundSetEntityDataPacket metadataPacket(int entityId, SynchedEntityData data, boolean forceUpdateAll) {
        if (forceUpdateAll) {
            FullMetadata.markAllDirty(data);
        }
        final var items = data.packDirty();
        return new ClientboundSetEntityDataPacket(entityId, items == null ? List.of() : items);
    }

    // Spigot has no packAll(). A forced refresh must also send values reset to their defaults.
    private static final class FullMetadata {
        private static final VarHandle ITEMS_BY_ID;

        static {
            try {
                ITEMS_BY_ID = MethodHandles.privateLookupIn(SynchedEntityData.class, MethodHandles.lookup())
                    .findVarHandle(SynchedEntityData.class, "itemsById", SynchedEntityData.DataItem[].class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        static void markAllDirty(SynchedEntityData data) {
            for (var item : (SynchedEntityData.DataItem<?>[]) ITEMS_BY_ID.get(data)) {
                data.markDirty(item.getAccessor());
            }
        }
    }

    @NotNull
    @Override
    public Object buildEntityDestroyPacket(@NotNull Object entity) {
        final int entityId = ((Entity) entity).getId();
        return new ClientboundRemoveEntitiesPacket(entityId);
    }

    @NotNull
    @Override
    public Object buildEntityArmorStand(@NotNull Location location, @NotNull String name) {
        final World world = location.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("The indicator location must have a world");
        }
        final ServerLevel worldServer = ((CraftWorld) world).getHandle();

        final var entityArmorStand = new net.minecraft.world.entity.decoration.ArmorStand(
            worldServer,
            location.getX(), location.getY(), location.getZ()
        );
        final ArmorStand armorStand = (ArmorStand) entityArmorStand.getBukkitEntity();
        armorStand.setMarker(true);
        armorStand.setInvisible(true);
        armorStand.setCustomNameVisible(true);
        armorStand.setCustomName(name);

        return entityArmorStand;
    }

    @Override
    public void sendPacket(@NotNull Object packet, Collection<Player> players) {
        for (Player player : players) {
            final ServerPlayer handle = ((CraftPlayer) player).getHandle();
            final ServerGamePacketListenerImpl playerConnection = handle.connection;
            playerConnection.send((Packet<?>) packet);
        }
    }
}
