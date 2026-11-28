package dev.dummy.nms.paper.compat;

import dev.dummy.DummyPlugin;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;

public interface PaperNmsCompatibility {
    static PaperNmsCompatibility detect(DummyPlugin plugin) {
        String minecraftVersion = Bukkit.getMinecraftVersion();
        PaperNmsCompatibility compatibility = select(minecraftVersion);
        plugin.getLogger().info("Using " + compatibility.name() + " NMS compatibility for Minecraft " + minecraftVersion);
        return compatibility;
    }

    private static PaperNmsCompatibility select(String minecraftVersion) {
        if (Paper263NmsCompatibility.isSupported()) {
            return new Paper263NmsCompatibility();
        }
        if (minecraftVersion.startsWith("26.") || Paper2612NmsCompatibility.isSupported()) {
            return new Paper2612NmsCompatibility();
        }
        return new Paper12111NmsCompatibility();
    }

    String name();

    Integer motionPacketEntityId(ClientboundSetEntityMotionPacket packet);

    Vec3 motionPacketMovement(ClientboundSetEntityMotionPacket packet);

    ServerboundAcceptTeleportationPacket createAcceptTeleportationPacket(
            ClientboundPlayerPositionPacket packet,
            ServerPlayer player
    );
}
